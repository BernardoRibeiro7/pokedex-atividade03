import {useCallback,useEffect,useMemo,useState} from 'react';
import PokemonCard from './components/PokemonCard.jsx';
import PokemonDetails from './components/PokemonDetails.jsx';
import Trainers from './components/Trainers.jsx';
import Filters from './components/Filters.jsx';
import PokemonForm from './components/PokemonForm.jsx';
import {pokemonApi,fromApi} from './api.js';

export default function App(){
  const [data,setData]=useState({pokemon:[],types:[],trainers:[]});
  const [loading,setLoading]=useState(true),[error,setError]=useState(''),[notice,setNotice]=useState('');
  const [tab,setTab]=useState('pokemon'),[query,setQuery]=useState(''),[type,setType]=useState(''),[sort,setSort]=useState('id'),[selected,setSelected]=useState(null);
  const [editor,setEditor]=useState(null),[busy,setBusy]=useState(false),[formError,setFormError]=useState('');
  const [dark,setDark]=useState(()=>localStorage.getItem('pokedex-theme')!=='light'),[onlyFavorites,setOnlyFavorites]=useState(false);
  const [favorites,setFavorites]=useState(()=>{try{return JSON.parse(localStorage.getItem('pokedex-favorites')||'[]')}catch{return []}});
  const load=useCallback(async()=>{
    setLoading(true);setError('');
    try{
      const [pokemon,types,trainers]=await Promise.all([pokemonApi.list(),pokemonApi.types(),pokemonApi.trainers()]);
      setData({pokemon:pokemon.map(p=>fromApi(p,types)),types,trainers});
    }catch(e){setError(e.message+' — verifique se o backend e o MongoDB estão ativos.');}
    finally{setLoading(false);}
  },[]);
  useEffect(()=>{load()},[load]);
  const toggleFavorite=id=>setFavorites(old=>{const next=old.includes(id)?old.filter(n=>n!==id):[...old,id];localStorage.setItem('pokedex-favorites',JSON.stringify(next));return next});
  const toggleTheme=()=>setDark(old=>{localStorage.setItem('pokedex-theme',old?'light':'dark');return !old});
  const open=async p=>{
    if(!p)return;
    setError('');
    try{setSelected(fromApi(await pokemonApi.find(p.id),data.types));}
    catch(e){setError(e.message);}
  };
  const startEditor=p=>{setSelected(null);setFormError('');setEditor({pokemon:p});};
  const save=async (p,editing)=>{
    setBusy(true);setFormError('');
    try{
      await pokemonApi.save(p,editing);
      setEditor(null);setNotice(editing?'Pokémon atualizado.':'Pokémon cadastrado.');
      await load();
    }catch(e){setFormError(e.message);}
    finally{setBusy(false);}
  };
  const remove=async p=>{
    if(!window.confirm('Excluir '+p.name+' da Pokédex?'))return;
    setSelected(null);setBusy(true);setError('');
    try{
      await pokemonApi.remove(p.id);
      setFavorites(old=>{const next=old.filter(id=>id!==p.id);localStorage.setItem('pokedex-favorites',JSON.stringify(next));return next});
      setNotice('Pokémon excluído.');await load();
    }catch(e){setError(e.message);}
    finally{setBusy(false);}
  };
  const filtered=useMemo(()=>data.pokemon.filter(p=>(p.name.toLowerCase().includes(query.trim().toLowerCase())||String(p.id).includes(query.trim()))&&(!type||p.types.some(t=>t.name===type))&&(!onlyFavorites||favorites.includes(p.id))).sort((a,b)=>sort==='name'?a.name.localeCompare(b.name):sort==='id'?a.id-b.id:b.stats[sort]-a.stats[sort]),[data.pokemon,query,type,sort,onlyFavorites,favorites]);
  return <div className={dark?'app dark':'app'}>
    <header><div className="top"><div><span className="eyebrow">PUC MINAS · DIAW</span><h1>Pokédex<span className="dot">.</span></h1><p>Pokémon, atributos e equipes de treinadores conectados ao MongoDB.</p></div><button className="theme" onClick={toggleTheme}>{dark?'☀️ Modo claro':'🌙 Modo escuro'}</button></div></header>
    <main>
      <nav className="tabs" aria-label="Seções"><button className={tab==='pokemon'?'active':''} onClick={()=>setTab('pokemon')}>⚡ Pokémon <span>{data.pokemon.length}</span></button><button className={tab==='trainers'?'active':''} onClick={()=>setTab('trainers')}>🏅 Treinadores <span>{data.trainers.length}</span></button></nav>
      {notice&&<div className="api-notice" role="status">{notice}<button onClick={()=>setNotice('')} aria-label="Dispensar mensagem">✕</button></div>}
      {error&&<div className="api-error" role="alert">{error} <button onClick={load} disabled={loading}>Tentar novamente</button></div>}
      {loading?<p role="status">Carregando dados da API...</p>:tab==='pokemon'?<>
        <div className="section-heading"><div><h2>Todos os Pokémon</h2><p>Busque pelo nome, número ou tipo.</p></div><div className="heading-actions"><span className="counter">{filtered.length} encontrados</span><button className="primary" disabled={busy||!data.types.length} onClick={()=>startEditor(null)}>+ Cadastrar Pokémon</button></div></div>
        <Filters {...{query,setQuery,type,setType,types:data.types,sort,setSort,onlyFavorites,setOnlyFavorites}} onRandom={()=>open(data.pokemon[Math.floor(Math.random()*data.pokemon.length)])}/>
        {filtered.length?<section className="grid">{filtered.map(p=><PokemonCard key={p.id} pokemon={p} onOpen={open} favorite={favorites.includes(p.id)} onFavorite={toggleFavorite}/>)}</section>:!error&&<div className="empty"><h3>Nenhum Pokémon encontrado</h3><p>Tente outro nome ou mude os filtros.</p><button onClick={()=>{setQuery('');setType('');setOnlyFavorites(false)}}>Limpar filtros</button></div>}
      </>:<Trainers trainers={data.trainers} pokemon={data.pokemon} onOpen={open}/>}
    </main>
    <footer>Atividade 04 — DIAW · Bernardo Machado Ribeiro</footer>
    <PokemonDetails pokemon={selected} onClose={()=>setSelected(null)} favorite={selected?favorites.includes(selected.id):false} onFavorite={toggleFavorite} onEdit={startEditor} onDelete={remove} busy={busy}/>
    {editor&&<PokemonForm pokemon={editor.pokemon} types={data.types} onSave={save} onClose={()=>setEditor(null)} busy={busy} error={formError}/>}
  </div>;
}
