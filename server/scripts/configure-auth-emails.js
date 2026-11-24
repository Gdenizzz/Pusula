import {applicationDefault} from 'firebase-admin/app';
import {readFile,writeFile,mkdir} from 'node:fs/promises';

// Local administrator tool. Uses the existing service-account environment; never sends mail.
const apply=process.argv.includes('--apply');
const token=await applicationDefault().getAccessToken();
const endpoint='https://identitytoolkit.googleapis.com/admin/v2/projects/pusula-7d675/config';
async function request(method='GET',body,fields=[]) {
  const response=await fetch(endpoint+(fields.length?'?updateMask='+encodeURIComponent(fields.join(',')):''),{
    method,headers:{Authorization:`Bearer ${token.access_token}`,'Content-Type':'application/json'},
    ...(body?{body:JSON.stringify(body)}:{}),signal:AbortSignal.timeout(30000)});
  const json=await response.json();
  if(!response.ok)throw Error(`${response.status}: ${json.error?.message || 'Firebase configuration request failed'}`);
  return json;
}
const before=await request();
const templates=JSON.parse(await readFile(new URL('../mail/templates.json',import.meta.url),'utf8'));
if(apply){
  const folder=new URL('../.local/mail/',import.meta.url);await mkdir(folder,{recursive:true});
  await writeFile(new URL(`config-${Date.now()}-before.json`,folder),JSON.stringify(before,null,2),{mode:0o600});
  // Do not alter sender domain, SMTP, action-handler URLs, API keys or sign-in settings.
  await request('PATCH',{notification:{defaultLocale:'tr'}},['notification.defaultLocale']);
  const results={};
  for(const [key,template] of Object.entries(templates)){
    const basic={senderDisplayName:template.senderDisplayName,subject:template.subject,replyTo:template.replyTo};
    const restrictedFields=[];
    for(const [field,value] of Object.entries(basic)){
      try { await request('PATCH',{notification:{sendEmail:{[key]:{[field]:value}}}},[`notification.sendEmail.${key}.${field}`]); }
      catch(error){
        if(!/EMAIL_TEMPLATE_UPDATE_NOT_ALLOWED|CANNOT_CUSTOMIZE|not.*customiz|immutable/i.test(error.message))throw error;
        restrictedFields.push(field);
      }
    }
    if(restrictedFields.length)console.log(JSON.stringify({template:key,providerRestrictedFields:restrictedFields}));
    const body=await readFile(new URL('../mail/'+template.file,import.meta.url),'utf8');
    if(!body.includes('%LINK%')||!body.includes('%EMAIL%'))throw Error('Required Firebase template placeholders missing');
    try{
      await request('PATCH',{notification:{sendEmail:{[key]:{body,bodyFormat:'HTML'}}}},[`notification.sendEmail.${key}.body`,`notification.sendEmail.${key}.bodyFormat`]);
      results[key]='request-accepted-readback-required';
    }catch(error){
      if(!/EMAIL_TEMPLATE_UPDATE_NOT_ALLOWED|CANNOT_CUSTOMIZE|not.*customiz|immutable/i.test(error.message))throw error;
      // Firebase restricts selected bodies on its free built-in sender. Keep the working Google template.
      results[key]='provider-restricted-body';
    }
  }
  console.log(JSON.stringify({applied:true,bodyResults:results}));
}
const after=apply?await request():before;
console.log(JSON.stringify({locale:after.notification?.defaultLocale,method:after.notification?.sendEmail?.method,
  templates:Object.fromEntries(Object.keys(templates).map(key=>{const t=after.notification?.sendEmail?.[key];return [key,{subject:t?.subject,sender:t?.senderDisplayName,brandedBody:t?.body?.includes('/assets/pusula-logo.png')||false}];}))}));
