$ErrorActionPreference='Stop'
$repo=Split-Path -Parent $PSScriptRoot
$private=Join-Path $repo 'secrets'
$key=Join-Path $private 'pusula-release.p12'
$config=Join-Path $private 'release-signing.properties'
if((Test-Path -LiteralPath $key) -and (Test-Path -LiteralPath $config)){Write-Output 'Existing Pusula signing identity retained.';exit 0}
if((Test-Path -LiteralPath $key) -or (Test-Path -LiteralPath $config)){throw 'An existing signing file is incomplete. Restore its matching key/config; no key was replaced.'}
New-Item -ItemType Directory -Path $private -Force | Out-Null
$bytes=New-Object byte[] 32
$rng=[Security.Cryptography.RandomNumberGenerator]::Create()
try{$rng.GetBytes($bytes)}finally{$rng.Dispose()}
$password=[BitConverter]::ToString($bytes).Replace('-','')
$env:PUSULA_SIGNING_PASSWORD=$password
try {
 $keytool=if($env:JAVA_HOME){Join-Path $env:JAVA_HOME 'bin\keytool.exe'}else{(Get-Command keytool.exe -ErrorAction Stop).Source}
 & $keytool -genkeypair -keystore $key -storetype PKCS12 -alias pusula-release -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity 10000 -dname 'CN=Gizemnur Arslan, OU=Student Project, O=Pusula, C=TR' -storepass:env PUSULA_SIGNING_PASSWORD -keypass:env PUSULA_SIGNING_PASSWORD
 if($LASTEXITCODE -ne 0){throw 'Signing key creation failed.'}
 $text="storeFile=secrets/pusula-release.p12`nstorePassword=$password`nkeyAlias=pusula-release`nkeyPassword=$password`n"
 [IO.File]::WriteAllText($config,$text,[Text.UTF8Encoding]::new($false))
 [IO.File]::WriteAllText((Join-Path $private 'IMZALAMA-ANAHTARINI-KORU.txt'),'Bu klasor Git ve teslim paketinin disindadir. pusula-release.p12 ve release-signing.properties dosyalarini birlikte guvenli ve ozel bir konuma yedekleyin. Gelecek surumler ayni anahtarla imzalanmalidir. Sifreyi sohbete veya GitHub''a eklemeyin.',[Text.UTF8Encoding]::new($false))
 Write-Output 'Release signing key generated under ignored secrets/. No password was printed.'
} finally {$env:PUSULA_SIGNING_PASSWORD=$null;$password=$null}
