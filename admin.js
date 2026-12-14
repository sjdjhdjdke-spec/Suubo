import {initializeApp} from 'https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js';
import {getAuth,signInWithEmailAndPassword,onAuthStateChanged} from 'https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js';
import {getFunctions,httpsCallable} from 'https://www.gstatic.com/firebasejs/11.1.0/firebase-functions.js';
import {firebaseConfig} from './firebase-config.js';
const app=initializeApp(firebaseConfig),auth=getAuth(app),fn=getFunctions(app,'asia-south1');
const call=(name,data={})=>httpsCallable(fn,name)(data);
const $=id=>document.getElementById(id);
$('loginBtn').onclick=async()=>{try{await signInWithEmailAndPassword(auth,$('email').value,$('password').value);$('msg').textContent='Signed in';}catch(e){$('msg').textContent=e.message;}};
onAuthStateChanged(auth,async u=>{if(!u)return;try{const r=await u.getIdTokenResult(true);if(r.claims.admin!==true)throw Error('This account is not an admin.');$('login').hidden=true;$('panel').hidden=false;load();}catch(e){$('msg').textContent=e.message;}});
async function load(){try{const r=await call('listLicenses');$('list').innerHTML='';for(const x of r.data.licenses){const d=document.createElement('div');d.className='item';d.textContent=`${x.key} • ${x.status} • Devices: ${x.deviceCount}`;const b=document.createElement('button');b.textContent=x.status==='ACTIVE'?'DISABLE':'ACTIVATE';b.onclick=async()=>{await call('setLicenseStatus',{key:x.key,status:x.status==='ACTIVE'?'DISABLED':'ACTIVE'});load();};d.appendChild(b);$('list').appendChild(d);}}catch(e){$('msg').textContent=e.message;}}
$('create').onclick=async()=>{try{const r=await call('createLicense',{days:Number($('days').value)});$('created').textContent='New key: '+r.data.key;load();}catch(e){$('created').textContent=e.message;}};
$('refresh').onclick=load;
