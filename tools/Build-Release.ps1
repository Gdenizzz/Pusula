param([switch]$Offline)
$ErrorActionPreference='Stop'
$repo=Split-Path -Parent $PSScriptRoot
Push-Location $repo
try {
 & (Join-Path $PSScriptRoot 'Setup-ReleaseSigning.ps1')
 if($LASTEXITCODE -ne 0){throw 'Signing setup failed'}
 $arguments=@('assembleRelease','bundleRelease','testDebugUnitTest','lintRelease','--console=plain')
 if($Offline){$arguments+='--offline'}
 & (Join-Path $repo 'gradlew.bat') @arguments
 if($LASTEXITCODE -ne 0){throw 'Release verification failed'}
 Write-Output 'Signed APK: app/build/outputs/apk/release/app-release.apk'
 Write-Output 'Signed AAB: app/build/outputs/bundle/release/app-release.aab'
}finally{Pop-Location}
