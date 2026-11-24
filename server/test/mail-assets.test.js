import test from 'node:test';
import assert from 'node:assert/strict';
import {readFile} from 'node:fs/promises';
import {once} from 'node:events';
import {createHttpServer} from '../src/http.js';

test('mail logo is an anonymous PNG asset with correct MIME and supports HEAD',async t=>{
 const server=createHttpServer({});server.listen(0,'127.0.0.1');await once(server,'listening');
 t.after(()=>new Promise(resolve=>server.close(resolve)));
 const url=`http://127.0.0.1:${server.address().port}/assets/pusula-logo.png`;
 const response=await fetch(url);assert.equal(response.status,200);assert.equal(response.headers.get('content-type'),'image/png');
 const bytes=Buffer.from(await response.arrayBuffer());assert.equal(bytes.subarray(0,8).toString('hex'),'89504e470d0a1a0a');
 const head=await fetch(url,{method:'HEAD'});assert.equal(head.status,200);assert.equal((await head.arrayBuffer()).byteLength,0);
});

test('prepared mail designs retain Firebase action placeholders and distinguish verify/reset actions',async()=>{
 const templates=JSON.parse(await readFile(new URL('../mail/templates.json',import.meta.url),'utf8'));
 for(const [key,template] of Object.entries(templates)){
  assert.equal(template.senderDisplayName,'Pusula');
  const body=await readFile(new URL('../mail/'+template.file,import.meta.url),'utf8');
  assert.ok(body.includes('href="%LINK%"'));assert.ok(body.includes('%EMAIL%'));
  assert.ok(body.includes('https://pusula-hesap-servisi.onrender.com/assets/pusula-logo.png'));
  assert.doesNotMatch(body,/<script|javascript:|onerror=/iu);
  if(key==='verifyEmailTemplate')assert.ok(body.includes('E-posta adresimi doğrula'));
  if(key==='resetPasswordTemplate'){assert.ok(body.includes('Yeni şifre oluştur'));assert.ok(!body.includes('E-postamı doğruladım'));}
 }
});
