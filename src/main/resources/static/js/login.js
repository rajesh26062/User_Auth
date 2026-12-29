const form=document.getElementById('login-form');
const status=document.getElementById('status');
const button=form.querySelector('button');
form.addEventListener('submit',async event=>{
  event.preventDefault();status.textContent='';button.disabled=true;
  try{
    const csrfResponse=await fetch('/api/csrf',{credentials:'same-origin'});
    if(!csrfResponse.ok)throw new Error('Could not start sign in. Try again.');
    const csrf=await csrfResponse.json();
    const response=await fetch('/api/auth/login',{method:'POST',credentials:'same-origin',
      headers:{'Content-Type':'application/json',[csrf.headerName]:csrf.token},
      body:JSON.stringify(Object.fromEntries(new FormData(form)))});
    if(!response.ok){status.textContent='Invalid email or password.';return;}
    location.assign('/dashboard.html');
  }catch(error){status.textContent='Unable to connect. Try again.';}
  finally{button.disabled=false;}
});
