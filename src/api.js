const base=(import.meta.env.VITE_API_URL||'').replace(/\/$/,'')+'/api';
export async function request(path, options={}){
  const response=await fetch(base+path,{...options,headers:{...(options.body?{'Content-Type':'application/json'}:{}),...options.headers}});
  if(!response.ok){
    const error=await response.json().catch(()=>({}));
    throw new Error(error.message||'Erro na API ('+response.status+')');
  }
  return response.status===204?null:response.json();
}
export const fromApi=(p,types)=>({
  id:p.id,name:p.name,types:p.types.map(name=>types.find(t=>t.name===name)||{id:name,name}),
  stats:Object.fromEntries(['hp','attack','defense','specialAttack','specialDefense','speed'].map(key=>[key,p[key]]))
});
export const pokemonApi={
  list:()=>request('/pokemons'),
  find:id=>request('/pokemons/'+id),
  types:()=>request('/types'),
  trainers:()=>request('/trainers'),
  save:(pokemon,editing)=>request('/pokemons'+(editing?'/'+pokemon.id:''),{method:editing?'PUT':'POST',body:JSON.stringify(pokemon)}),
  remove:id=>request('/pokemons/'+id,{method:'DELETE'})
};
