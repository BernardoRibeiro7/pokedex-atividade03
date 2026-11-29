import {useState} from 'react';
import {labels} from '../utils.js';

export default function PokemonForm({pokemon,types,onSave,onClose,busy,error}){
  const [form,setForm]=useState(()=>pokemon?{id:pokemon.id,name:pokemon.name,...pokemon.stats,types:pokemon.types.map(t=>t.name)}:{id:'',name:'',hp:1,attack:1,defense:1,specialAttack:1,specialDefense:1,speed:1,types:[]});
  const change=(key,value)=>setForm(old=>({...old,[key]:value}));
  const submit=e=>{
    e.preventDefault();
    const body={...form,id:Number(form.id),name:form.name.trim()};
    Object.keys(labels).forEach(key=>body[key]=Number(form[key]));
    onSave(body,Boolean(pokemon));
  };
  return <div className="overlay"><section className="modal editor-modal" role="dialog" aria-modal="true" aria-label={pokemon?'Editar Pokémon':'Cadastrar Pokémon'}>
    <button className="close" type="button" disabled={busy} onClick={onClose} aria-label="Fechar">✕</button>
    <h2>{pokemon?'Editar Pokémon':'Cadastrar Pokémon'}</h2>
    <form className="editor-form" onSubmit={submit}>
      <label>Número<input required type="number" min="1" max="2147483647" disabled={Boolean(pokemon)||busy} value={form.id} onChange={e=>change('id',e.target.value)}/></label>
      <label>Nome<input required maxLength="80" disabled={busy} value={form.name} onChange={e=>change('name',e.target.value)}/></label>
      <div className="editor-stats">{Object.entries(labels).map(([key,label])=><label key={key}>{label}<input required type="number" min="1" max="255" disabled={busy} value={form[key]} onChange={e=>change(key,e.target.value)}/></label>)}</div>
      <fieldset><legend>Tipos (até dois)</legend><div className="editor-types">{types.map(t=><label key={t.id}><input type="checkbox" checked={form.types.includes(t.name)} disabled={busy||(!form.types.includes(t.name)&&form.types.length>=2)} onChange={e=>change('types',e.target.checked?[...form.types,t.name]:form.types.filter(n=>n!==t.name))}/>{t.name}</label>)}</div></fieldset>
      {error&&<p className="api-error" role="alert">{error}</p>}
      <button className="primary" type="submit" disabled={busy||!form.types.length||!form.name.trim()}>{busy?'Salvando...':'Salvar Pokémon'}</button>
    </form>
  </section></div>;
}
