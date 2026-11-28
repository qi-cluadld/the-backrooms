# Packages a distributable source archive: dist/thebackrooms-<version>-src.zip
# Strips machine-local build accommodations (Gradle distribution path, proxy settings)
# so the archive builds on a clean machine.
param(
    [string]$Version = "1.0.0"
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$stage = Join-Path $root '.src-pkg'
$inner = Join-Path $stage "thebackrooms-$Version-src"
$zip = Join-Path $root "dist\thebackrooms-$Version-src.zip"

if (Test-Path $stage) { Remove-Item $stage -Recurse -Force }
New-Item -ItemType Directory -Force -Path $inner | Out-Null

$include = @('src', 'tools', 'docs', 'gradle', 'gradlew', 'gradlew.bat', 'build.gradle',
             'settings.gradle', 'gradle.properties', 'LICENSE', 'README.md', 'CHANGELOG.md',
             '.gitignore', '.gitattributes')
foreach ($item in $include) {
    $path = Join-Path $root $item
    if (Test-Path $path) { Copy-Item $path -Destination $inner -Recurse -Force }
}
Get-ChildItem $inner -Recurse -Directory -Filter '__pycache__' |
    Remove-Item -Recurse -Force -ErrorAction SilentlyContinue

# portable Gradle wrapper
$wrapper = @'
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.7-bin.zip
networkTimeout=30000
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
'@
Set-Content -Path (Join-Path $inner 'gradle\wrapper\gradle-wrapper.properties') -Value $wrapper -Encoding utf8

# strip machine-local proxy settings
$propsPath = Join-Path $inner 'gradle.properties'
$props = Get-Content $propsPath -Raw
$props = $props -replace '(?m)^# Proxy:.*\r?\n', ''
$props = $props -replace '(?m)^systemProp\.https?\.proxy(Host|Port)=.*\r?\n', ''
Set-Content -Path $propsPath -Value $props -Encoding utf8

if (Test-Path $zip) { Remove-Item $zip -Force }
Compress-Archive -Path $inner -DestinationPath $zip -CompressionLevel Optimal
Remove-Item $stage -Recurse -Force

$size = [math]::Round((Get-Item $zip).Length / 1KB)
Write-Host "wrote $zip ($size KB)"
