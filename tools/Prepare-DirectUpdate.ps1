param([switch]$Offline,[string[]]$ReleaseNotes=@('Uygulama içinden güncelleme kontrolü eklendi.','Profilde güncel sürüm ve indirme seçeneği gösteriliyor.'))
$ErrorActionPreference='Stop'
if($ReleaseNotes.Count -gt 6 -or ($ReleaseNotes | Where-Object {$_.Length -gt 240})) {throw 'Use up to six release notes, at most 240 characters each.'}
$projectRoot=Split-Path -Parent $PSScriptRoot
if(-not $env:JAVA_HOME) {
    $javaSetting=Get-Content -LiteralPath (Join-Path $projectRoot 'gradle.properties') | Where-Object {$_ -match '^org.gradle.java.home='} | Select-Object -First 1
    if($javaSetting) {$env:JAVA_HOME=$javaSetting.Substring('org.gradle.java.home='.Length).Replace('/','\')}
}
$sdkPath=if($env:ANDROID_SDK_ROOT){$env:ANDROID_SDK_ROOT}elseif($env:ANDROID_HOME){$env:ANDROID_HOME}else{Join-Path $env:LOCALAPPDATA 'Android\Sdk'}
$buildTools=Get-ChildItem -LiteralPath (Join-Path $sdkPath 'build-tools') -Directory | Where-Object {$_.Name -match '^\d+\.\d+\.\d+$'} | Sort-Object {[version]$_.Name} -Descending | Select-Object -First 1
if(-not $buildTools){throw 'Android SDK build-tools not found.'}
Push-Location $projectRoot
try {
    $buildArguments=@('assembleDirect','--console=plain','-Pkotlin.incremental=false')
    if($Offline){$buildArguments+='--offline'}
    & (Join-Path $projectRoot 'gradlew.bat') @buildArguments
    if($LASTEXITCODE -ne 0){throw 'Direct build failed.'}
    $apkPath=Join-Path $projectRoot 'app\build\outputs\apk\direct\app-direct.apk'
    $certificateOutput=(& (Join-Path $buildTools.FullName 'apksigner.bat') verify --print-certs $apkPath) -join "`n"
    if($LASTEXITCODE -ne 0){throw 'APK signature verification failed.'}
    $certMatch=[regex]::Match($certificateOutput,'certificate SHA-256 digest: ([a-f0-9]{64})')
    if(-not $certMatch.Success){throw 'Signing certificate not found.'}
    $badging=(& (Join-Path $buildTools.FullName 'aapt.exe') dump badging $apkPath) -join "`n"
    if($LASTEXITCODE -ne 0){throw 'APK package metadata failed.'}
    $package=[regex]::Match($badging,"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'")
    $minimum=[regex]::Match($badging,"sdkVersion:'(\d+)'")
    if(-not $package.Success -or $package.Groups[1].Value -ne 'com.pusula.app' -or -not $minimum.Success){throw 'Unexpected APK identity.'}
    if($badging -match 'application-debuggable'){throw 'A debuggable APK cannot be distributed.'}
    $versionCode=[long]$package.Groups[2].Value
    $versionName=$package.Groups[3].Value
    $sha256=(Get-FileHash -LiteralPath $apkPath -Algorithm SHA256).Hash.ToLowerInvariant()
    $releaseDirectory=Join-Path $projectRoot 'server\releases'
    New-Item -ItemType Directory -Path $releaseDirectory -Force | Out-Null
    $manifestPath=Join-Path $releaseDirectory 'latest.json'
    if(Test-Path -LiteralPath $manifestPath) {
        $before=Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
        if($before.versionCode -gt $versionCode){throw 'Refusing a downgrade.'}
        if($before.versionCode -eq $versionCode -and $before.sha256 -ne $sha256){throw 'APK changed without a versionCode increase.'}
        if($before.signingCertificateSha256 -ne $certMatch.Groups[1].Value){throw 'Do not replace the existing signing identity.'}
    }
    $sourceRoots=@('app\src\main','app\src\debug','app\src\release')
    $sourceFiles=@(foreach($sourceRoot in $sourceRoots){Get-ChildItem -LiteralPath (Join-Path $projectRoot $sourceRoot) -File -Recurse})
    $sourceFiles+=Get-Item -LiteralPath (Join-Path $projectRoot 'app\build.gradle.kts')
    $fingerprintText=($sourceFiles | Sort-Object FullName | ForEach-Object {
        $_.FullName.Substring($projectRoot.Length).Replace('\','/')+'='+(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
    }) -join "`n"
    $algorithm=[System.Security.Cryptography.SHA256]::Create()
    try {$sourceHash=[BitConverter]::ToString($algorithm.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($fingerprintText))).Replace('-','').ToLowerInvariant()}finally{$algorithm.Dispose()}
    $manifest=[ordered]@{
        schemaVersion=1;packageName='com.pusula.app';versionCode=$versionCode;versionName=$versionName
        minSdk=[int]$minimum.Groups[1].Value;downloadUrl='https://pusula-hesap-servisi.onrender.com/downloads/pusula.apk'
        sha256=$sha256;signingCertificateSha256=$certMatch.Groups[1].Value;sizeBytes=(Get-Item -LiteralPath $apkPath).Length
        releaseNotes=@($ReleaseNotes);publishedAt=[DateTime]::UtcNow.ToString('o');androidSourceTreeSha256=$sourceHash
    }
    Copy-Item -LiteralPath $apkPath -Destination (Join-Path $releaseDirectory 'pusula.apk') -Force
    [System.IO.File]::WriteAllText($manifestPath,($manifest | ConvertTo-Json -Depth 5),[System.Text.UTF8Encoding]::new($false))
    Write-Output "Prepared Pusula $versionName ($versionCode). Commit server/releases/pusula.apk and latest.json, then push to publish the update."
}finally{Pop-Location}
