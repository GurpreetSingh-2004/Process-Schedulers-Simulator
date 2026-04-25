$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $repoRoot

$venvPython = Join-Path $repoRoot ".venv\Scripts\python.exe"
$mvnw = Join-Path $repoRoot "mvnw.cmd"

if (-not (Get-Command python -ErrorAction SilentlyContinue)) {
    throw "Python is not installed or not available in PATH."
}

if (-not (Test-Path $venvPython)) {
    Write-Host "Creating virtual environment..."
    python -m venv .venv
}

Write-Host "Installing Python dependencies..."
& $venvPython -m pip install -r requirements.txt

Write-Host "Starting Flask backend..."
$backend = Start-Process -FilePath $venvPython -ArgumentList "app.py" -WorkingDirectory $repoRoot -PassThru

Start-Sleep -Seconds 2
if ($backend.HasExited) {
    throw "Backend failed to start. Check app.py and dependencies."
}

try {
    Write-Host "Compiling Java UI..."
    & $mvnw -q -DskipTests compile

    Write-Host "Launching Java UI..."
    & $mvnw exec:java
}
finally {
    if ($backend -and -not $backend.HasExited) {
        Write-Host "Stopping Flask backend..."
        Stop-Process -Id $backend.Id -Force
    }
}
