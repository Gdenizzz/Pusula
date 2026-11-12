param([string]$ServiceAccountPath, [switch]$PublishRules)
$ErrorActionPreference = 'Stop'
$serverDirectory = $PSScriptRoot
$entryPath = Join-Path $serverDirectory 'src/index.js'
$localDirectory = Join-Path $serverDirectory '.local'
New-Item -ItemType Directory -Path $localDirectory -Force | Out-Null
$configPath = Join-Path $localDirectory 'config.json'
if (-not $ServiceAccountPath -and (Test-Path -LiteralPath $configPath)) {
    $ServiceAccountPath = (Get-Content -LiteralPath $configPath -Raw | ConvertFrom-Json).credentialPath
}
if (-not $ServiceAccountPath) { throw 'Firebase hizmet hesabı anahtarının yolunu -ServiceAccountPath ile belirt.' }
$credentialFile = (Resolve-Path -LiteralPath $ServiceAccountPath).Path
$credential = Get-Content -LiteralPath $credentialFile -Raw | ConvertFrom-Json
if ($credential.type -ne 'service_account' -or $credential.project_id -ne 'pusula-7d675') {
    throw 'Bu dosya Pusula hizmet hesabı anahtarı değil. google-services.json bu işlem için kullanılamaz.'
}
$env:GOOGLE_APPLICATION_CREDENTIALS = $credentialFile
$env:GCLOUD_PROJECT = 'pusula-7d675'
@{ credentialPath = $credentialFile } | ConvertTo-Json | Set-Content -LiteralPath $configPath -Encoding utf8
Push-Location -LiteralPath $serverDirectory
try {
    if (-not (Test-Path -LiteralPath (Join-Path $serverDirectory 'node_modules/firebase-admin'))) {
        & npm.cmd ci --omit=dev
        if ($LASTEXITCODE -ne 0) { throw 'Sunucu bağımlılıkları kurulamadı.' }
    }
    if ($PublishRules) {
        & node (Join-Path $serverDirectory 'scripts/publish-rules.js')
        if ($LASTEXITCODE -ne 0) { throw 'Kurallar yayımlanamadı. Firebase konsolundan firebase/firestore.rules dosyasını yayımla.' }
    }
    $pidPath = Join-Path $localDirectory 'server.pid'
    if (Test-Path -LiteralPath $pidPath) {
        $serverProcessId = [int](Get-Content -LiteralPath $pidPath -Raw)
        $existing = Get-CimInstance Win32_Process -Filter "ProcessId=$serverProcessId" -ErrorAction SilentlyContinue
        if ($existing -and $existing.CommandLine.IndexOf($entryPath, [System.StringComparison]::OrdinalIgnoreCase) -ge 0) {
            Write-Output 'Pusula hesap servisi zaten çalışıyor.'
            exit 0
        }
    }
    $nodeExecutable = (Get-Command node.exe).Source
    $process = Start-Process -FilePath $nodeExecutable -ArgumentList @("`"$entryPath`"") -WorkingDirectory $serverDirectory -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $localDirectory 'stdout.log') -RedirectStandardError (Join-Path $localDirectory 'stderr.log')
    $process.Id | Set-Content -LiteralPath $pidPath
    $ready = $false
    for ($attempt = 0; $attempt -lt 20; $attempt++) {
        Start-Sleep -Milliseconds 500
        if ($process.HasExited) { throw 'Sunucu başlatılamadı. server/.local/stderr.log dosyasını kontrol et.' }
        try {
            $health = Invoke-RestMethod -Uri 'http://127.0.0.1:8787/health' -TimeoutSec 1
            if ($health.service -eq 'pusula-account-service') { $ready = $true; break }
        } catch { }
    }
    if (-not $ready) { throw 'Sunucu henüz hazır değil. server/.local loglarını kontrol et.' }
    Write-Output 'Pusula hesap servisi arka planda başlatıldı. Android emülatörü 10.0.2.2:8787 üzerinden bağlanır.'
    Write-Output 'Başlatma hataları server/.local/stderr.log dosyasına yazılır.'
} finally { Pop-Location }
