const form = document.querySelector('#delete-form');
const result = document.querySelector('#result');
const button = form.querySelector('button');
form.addEventListener('submit', async event => {
  event.preventDefault();
  if (!form.reportValidity()) return;
  const email = form.elements.email.value.trim();
  const confirmationEmail = form.elements.confirmationEmail.value.trim();
  if (email.toLowerCase() !== confirmationEmail.toLowerCase()) { result.textContent = 'E-posta adresleri aynı olmalı.'; return; }
  if (!window.confirm('Hesabın ve siparişlerin kalıcı olarak silinecek. Devam edilsin mi?')) return;
  button.disabled = true;
  result.textContent = 'Kimliğin doğrulanıyor… İlk bağlantı sunucu uyanırken biraz sürebilir.';
  try {
    const configResponse = await fetch('/firebase-config.json', { cache: 'no-store' });
    if (!configResponse.ok) throw Error('Giriş yapılandırması alınamadı. Destek adresini kullanabilirsin.');
    const config = await configResponse.json();
    const authResponse = await fetch(`https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${encodeURIComponent(config.apiKey)}`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password: form.elements.password.value, returnSecureToken: true }), signal: AbortSignal.timeout(30000)
    });
    form.elements.password.value = '';
    const auth = await authResponse.json();
    if (!authResponse.ok || !auth.idToken) throw Error('Giriş doğrulanamadı. E-posta ve şifreni kontrol et. Pasif hesaplar için destek adresini kullan.');
    result.textContent = 'Hesap silme isteğin işleniyor…';
    const response = await fetch('/v1/me/delete', { method: 'POST', headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${auth.idToken}` }, body: JSON.stringify({ confirm: true, confirmationEmail }), signal: AbortSignal.timeout(90000) });
    const data = await response.json();
    if (!response.ok) throw Error(data.message || 'Silme tamamlanamadı. Yeniden deneyebilir veya destek adresini kullanabilirsin.');
    form.reset(); result.textContent = data.message;
  } catch (error) {
    result.textContent = error.name === 'TimeoutError' ? 'Bağlantı zaman aşımına uğradı. Silme başlamış olabilir; tekrar girişle kontrol edebilir veya destek adresine yazabilirsin.' : error.message || 'İşlem tamamlanamadı.';
  } finally { form.elements.password.value = ''; button.disabled = false; }
});
