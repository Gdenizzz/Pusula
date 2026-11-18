[CmdletBinding(SupportsShouldProcess=$true)]
param()
$ErrorActionPreference='Stop'
$projectRoot=[System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$backupRoot=[System.IO.Path]::GetFullPath((Join-Path $projectRoot 'server\.local\backups'))
if (-not (Test-Path -LiteralPath $backupRoot)) { return }
$resolvedRoot=(Resolve-Path -LiteralPath $backupRoot).Path
if($resolvedRoot -ne $backupRoot) {throw 'Unexpected backup root'}
$cutoff=(Get-Date).Date.AddDays(-30)
foreach($folder in Get-ChildItem -LiteralPath $resolvedRoot -Directory) {
    if($folder.Name -notmatch '^\d{4}-\d{2}-\d{2}$') {continue}
    $date=[datetime]::MinValue
    if(-not [datetime]::TryParseExact($folder.Name,'yyyy-MM-dd',[System.Globalization.CultureInfo]::InvariantCulture,[System.Globalization.DateTimeStyles]::None,[ref]$date)) {continue}
    if($date -gt $cutoff) {continue}
    $target=(Resolve-Path -LiteralPath $folder.FullName).Path
    if([System.IO.Path]::GetDirectoryName($target) -ne $resolvedRoot -or -not $target.StartsWith($resolvedRoot+'\',[System.StringComparison]::OrdinalIgnoreCase)) {throw 'Unsafe backup cleanup target'}
    if($folder.Attributes -band [System.IO.FileAttributes]::ReparsePoint) {throw 'Refusing linked backup folder'}
    if($PSCmdlet.ShouldProcess($target,'Remove private development backup older than 30 days')) {Remove-Item -LiteralPath $target -Recurse -Force}
}
