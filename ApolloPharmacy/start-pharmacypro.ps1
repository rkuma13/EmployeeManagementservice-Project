$ErrorActionPreference = 'Stop'
$ProjectRoot = $PSScriptRoot
Set-Location $ProjectRoot

Write-Host 'Starting PharmacyPro...' -ForegroundColor Cyan

$dockerDesktop = 'C:\Program Files\Docker\Docker\Docker Desktop.exe'
if (Test-Path $dockerDesktop) {
    Start-Process -FilePath $dockerDesktop | Out-Null
}

$dockerReady = $false
for ($i = 0; $i -lt 60; $i++) {
    docker info *> $null
    if ($LASTEXITCODE -eq 0) {
        $dockerReady = $true
        break
    }
    Start-Sleep -Seconds 2
}
if (-not $dockerReady) {
    throw 'Docker Desktop did not become ready. Start Docker Desktop manually and run this script again.'
}

docker compose up -d
if ($LASTEXITCODE -ne 0) { throw 'Failed to start MySQL with Docker Compose.' }

function Stop-PortProcess([int]$Port) {
    $listeners = Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue
    foreach ($listener in $listeners) {
        $process = Get-Process -Id $listener.OwningProcess -ErrorAction SilentlyContinue
        if ($process) {
            Write-Host "Stopping $($process.ProcessName) on port $Port (PID $($process.Id))" -ForegroundColor Yellow
            Stop-Process -Id $process.Id -Force -ErrorAction SilentlyContinue
        }
    }
}

Stop-PortProcess 8080
Stop-PortProcess 5173

Start-Process powershell -ArgumentList '-NoExit', '-Command', "Set-Location '$ProjectRoot'; mvn spring-boot:run"
Start-Process powershell -ArgumentList '-NoExit', '-Command', "Set-Location '$ProjectRoot\frontend'; npx vite --host 127.0.0.1 --port 5173 --strictPort"

Write-Host ''
Write-Host 'PharmacyPro services are starting.' -ForegroundColor Green
Write-Host 'Backend:  http://localhost:8080/swagger-ui.html'
Write-Host 'Frontend: http://127.0.0.1:5173'

