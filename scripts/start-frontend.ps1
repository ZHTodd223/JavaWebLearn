$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$frontend = Join-Path $projectRoot 'frontend'
$runtime = Join-Path $projectRoot 'nginx\runtime'
$nginx = Join-Path $runtime 'nginx.exe'
$html = Join-Path $runtime 'html'
if (-not (Test-Path -LiteralPath $nginx)) {
    throw '找不到 nginx/runtime/nginx.exe，请先安装或准备本机 Nginx。'
}
if (-not (Test-Path -LiteralPath (Join-Path $frontend 'index.html'))) {
    throw '找不到 frontend/index.html，请检查前端构建文件。'
}

New-Item -ItemType Directory -Path (Join-Path $html 'assets') -Force | Out-Null
Copy-Item -Path (Join-Path $frontend 'assets\*') -Destination (Join-Path $html 'assets') -Recurse -Force
Copy-Item -LiteralPath (Join-Path $frontend 'favicon.ico'), (Join-Path $frontend 'index.html') -Destination $html -Force

Push-Location $runtime
try {
    & $nginx -t
    if ($LASTEXITCODE -ne 0) { throw 'Nginx 配置检查失败。' }
    $pidFile = Join-Path $runtime 'logs\nginx.pid'
    $running = $false
    if (Test-Path -LiteralPath $pidFile) {
        $nginxPid = 0
        if ([int]::TryParse((Get-Content -LiteralPath $pidFile -Raw).Trim(), [ref]$nginxPid)) {
            $process = Get-Process -Id $nginxPid -ErrorAction SilentlyContinue
            $running = $null -ne $process -and $process.Path -eq $nginx
        }
    }
    if (-not $running) {
        if (Get-NetTCPConnection -LocalPort 90 -State Listen -ErrorAction SilentlyContinue) {
            throw '90 端口已被其他程序占用，请先检查该端口。'
        }
        Start-Process -FilePath $nginx -WorkingDirectory $runtime -WindowStyle Hidden
    }
    Write-Output '前端已部署，请访问 http://localhost:90/。'
} finally { Pop-Location }
