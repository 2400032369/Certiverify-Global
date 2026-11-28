import axios from 'axios';
const api=axios.create({baseURL:import.meta.env.VITE_API_BASE_URL||'http://localhost:8080',headers:{'Content-Type':'application/json'}});
api.interceptors.request.use(c=>{const t=sessionStorage.getItem('cv_token');if(t)c.headers.Authorization=`Bearer ${t}`;return c});
export const auth={login:b=>api.post('/auth/login',b),register:b=>api.post('/auth/register',b)};
export const applications={all:()=>api.get('/applications'),create:b=>api.post('/applications',b),remove:id=>api.delete(`/applications/${id}`)};
export const certificates={all:()=>api.get('/certificates'),create:b=>api.post('/certificates',b),remove:id=>api.delete(`/certificates/${id}`)};
export const verifications={all:()=>api.get('/verifications'),create:b=>api.post('/verifications',b),remove:id=>api.delete(`/verifications/${id}`)};
