$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$backendDir = Join-Path $projectRoot 'tlias-web-management'
$settings = Join-Path $projectRoot '.env.local.ps1'
if (Test-Path -LiteralPath $settings) { . $settings }
if ([string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
    throw '请先在项目根目录的 .env.local.ps1 中设置 DB_PASSWORD。'
}

$tempDir = Join-Path $projectRoot '.dev-temp'
New-Item -ItemType Directory -Path $tempDir -Force | Out-Null
$env:TEMP = $tempDir
$env:TMP = $tempDir

$maven = Get-Command mvn.cmd -ErrorAction SilentlyContinue
if ($maven) {
    $mavenPath = $maven.Source
} else {
    $mavenPath = 'E:\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd'
    if (-not (Test-Path -LiteralPath $mavenPath)) {
        throw '找不到 Maven，请安装 Maven 并加入 PATH。'
    }
}

Push-Location $backendDir
try {
    & $mavenPath "-Dmaven.repo.local=$projectRoot\.m2\repository" spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw "后端退出，Maven 返回 $LASTEXITCODE。" }
} finally { Pop-Location }
