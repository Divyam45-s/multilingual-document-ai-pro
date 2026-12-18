const BASE=import.meta.env.VITE_API_BASE_URL||'http://localhost:8081/api';
export function token(){return localStorage.getItem('docai_token')}
export async function api(path,options={}){const headers={...(options.headers||{})};if(token())headers.Authorization=`Bearer ${token()}`;if(!(options.body instanceof FormData)&&options.body)headers['Content-Type']='application/json';const r=await fetch(`${BASE}${path}`,{...options,headers});let data={};try{data=await r.json()}catch{}if(!r.ok)throw new Error(data.message||`Request failed (${r.status})`);return data}
export function saveSession(data){localStorage.setItem('docai_token',data.token);localStorage.setItem('docai_user',JSON.stringify(data.user))}
export function user(){try{return JSON.parse(localStorage.getItem('docai_user')||'null')}catch{return null}}
export function logout(){localStorage.removeItem('docai_token');localStorage.removeItem('docai_user')}
