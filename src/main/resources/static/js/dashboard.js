let accessToken=null;
const status=document.getElementById('status');
const profile=document.getElementById('profile');
async function csrf(){
  const response=await fetch('/api/csrf',{credentials:'same-origin'});
  if(!response.ok)throw new Error('Session unavailable');
  return response.json();
}
async function refresh(){
  const token=await csrf();
  const response=await fetch('/api/auth/refresh',{method:'POST',credentials:'same-origin',headers:{[token.headerName]:token.token}});
  if(!response.ok)throw new Error('Session expired');
  accessToken=(await response.json()).accessToken;
}
async function loadProfile(){
  let response=await fetch('/api/users/me',{headers:{Authorization:`Bearer ${accessToken}`}});
  if(response.status===401){await refresh();response=await fetch('/api/users/me',{headers:{Authorization:`Bearer ${accessToken}`}});}
  if(!response.ok)throw new Error('Session expired');
  const user=await response.json();
  document.getElementById('profile-name').textContent=user.fullName;
  document.getElementById('profile-email').textContent=user.email;
  status.textContent='';profile.hidden=false;
}
async function start(){
  try{await refresh();await loadProfile();}
  catch(error){accessToken=null;location.replace('/login.html');}
}
document.getElementById('logout').addEventListener('click',async()=>{
  try{
    const token=await csrf();
    const response=await fetch('/api/auth/logout',{method:'POST',credentials:'same-origin',headers:{[token.headerName]:token.token}});
    if(!response.ok)throw new Error('Logout failed');
    accessToken=null;profile.hidden=true;location.replace('/login.html');
  }catch(error){status.textContent='Could not log out. Please try again.';}
});
start();
