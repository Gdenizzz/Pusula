# Render Free deployment

The account service can run independently of the development PC. Firebase Auth and Firestore remain the persistent stores. This setup deploys only the Node service, not the Android app.

## Connect and configure

1. Render Dashboard: New > Web Service > Git Provider > GitHub. Authorize access only to Gdenizzz/Pusula.
2. Select main. Use name `pusula-hesap-servisi`, region Frankfurt, runtime Node, root directory `server`, build `npm ci --omit=dev`, start `npm start`, instance type **Free**. Do not select a paid instance.
3. Set these environment variables:

| Key | Value |
| --- | --- |
| NODE_VERSION | 24.21.0 |
| NODE_ENV | production |
| HOST | 0.0.0.0 |
| GCLOUD_PROJECT | pusula-7d675 |
| GOOGLE_APPLICATION_CREDENTIALS | /etc/secrets/firebase-admin.json |

4. Under Environment > Secret Files, create `firebase-admin.json` with the downloaded Firebase service-account JSON contents. Enter it directly in Render, never in Git, Android files or chat. This file grants server-side Firebase privileges; restrict Render project access accordingly. It is separate from Android google-services.json.
5. Set the health-check path to `/health`. Enable auto-deploy on commits to main. Render supplies PORT; do not hard-code it.
6. Deploy. Check the logs for successful startup and open the actual assigned HTTPS URL with `/health`. It must return `ok: true`. Unauthenticated requests to `/v1/admin/users` must return 401.

The root `render.yaml` records equivalent configuration for optional Blueprint setup. The secret file must still be added separately; startup will fail until valid credentials exist. Do not create a second service if you have already used the manual setup.

## Android

After the actual service URL is known, set `PUSULA_ACCOUNT_API_URL=https://YOUR-ACTUAL-SERVICE.onrender.com` as a Gradle property and rebuild/install the APK. Do not include `/health` in the base URL. Until this is done, debug builds still target the local emulator service.

## Free-plan behavior and updates

Free services sleep after 15 minutes without incoming traffic. The next request may take about a minute; the Android client allows a 90-second read timeout without blocking its UI. Account changes are not retried automatically: after a network failure refresh the user list before repeating a change.

Keep one instance: per-account locks are process-local. Pushes affecting `server/` on main trigger deployment; Android-only changes require a new APK. Firebase rules must be published separately with the existing rules command. No automatic live-rule publication runs during deployment.

Free quotas apply (including 750 instance hours per workspace per month). Without a payment method, quota exhaustion can suspend service instead of charging it. This is a homework deployment, with no promise of continuous availability. Secret files must be available after each restart; local .local files are neither deployed nor used as persistent storage.

References: https://render.com/docs/web-services, https://render.com/docs/free, https://render.com/docs/configure-environment-variables#secret-files, https://render.com/docs/blueprint-spec


## Kamp verisi aynı serviste

`GET /v1/camps` kamp verisini aynı Render servisi üzerinden sunar. İlave hesap, API anahtarı, ortam değişkeni veya ikinci Render servisi gerekmez. OpenStreetMap/Overpass tek kamp kaynağıdır. Güncel sorgu başarısızsa aynı kaynaktan 12 Kasım 2026 tarihinde alınan başlangıç önbelleği veya süreçteki son başarılı veri korunur; `pusula.fetchedAt`, `pusula.stale` ve `pusula.refreshing` durumu yanıtta bulunur. `/health` ve yönetici yetkilendirmesi değişmez. Otomatik dağıtım açıksa bu değişikliklerin main dalına gönderilmesi yeterlidir. Android'e yeni APK yüklenmelidir.
