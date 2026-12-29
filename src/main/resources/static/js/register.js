const form=document.getElementById('register-form');
const status=document.getElementById('status');
const button=form.querySelector('button');
function show(message,kind='error'){status.textContent=message;status.className='status '+kind;}
form.addEventListener('submit',async event=>{
  event.preventDefault();show('');
  const data=Object.fromEntries(new FormData(form));
  data.fullName=data.fullName.trim();data.email=data.email.trim();
  if(!data.fullName||!data.email||!data.password||!data.confirmPassword){show('Complete every field.');return;}
  if(data.password.length<12){show('Password must be at least 12 characters.');return;}
  if(new TextEncoder().encode(data.password).length>72){show('Password must be at most 72 UTF-8 bytes.');return;}
  if(data.password!==data.confirmPassword){show('Passwords do not match.');return;}
  button.disabled=true;
  try{
    const csrfResponse=await fetch('/api/csrf',{credentials:'same-origin'});
    if(!csrfResponse.ok)throw new Error('Could not start a secure registration. Try again.');
    const csrf=await csrfResponse.json();
    const response=await fetch('/api/auth/register',{method:'POST',credentials:'same-origin',headers:{'Content-Type':'application/json',[csrf.headerName]:csrf.token},body:JSON.stringify(data)});
    const body=await response.json().catch(()=>({}));
    if(!response.ok)throw new Error(body.error||'Registration failed. Try again.');
    form.reset();show('Account created. You can now sign in.','success');
  }catch(error){show(error.message||'Unable to connect. Try again.');}
  finally{button.disabled=false;}
});
