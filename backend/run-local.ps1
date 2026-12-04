# Roda o backend no seu computador, usando o banco do Neon.
# Uso (dentro da pasta backend):  .\run-local.ps1
# Se o Windows bloquear o script:  powershell -ExecutionPolicy Bypass -File .\run-local.ps1

$envFile = Join-Path $PSScriptRoot ".env.local"
if (-not (Test-Path $envFile)) {
    Write-Host "Arquivo .env.local nao encontrado." -ForegroundColor Red
    exit 1
}

# Le as linhas NOME=valor do .env.local
$values = @{}
foreach ($line in Get-Content $envFile) {
    if ($line -match '^\s*([A-Z_]+)\s*=\s*(.*)$') {
        $values[$Matches[1]] = $Matches[2].Trim().Trim('"').Trim("'")
    }
}

$databaseUrl = $values["DATABASE_URL"]
if (-not $databaseUrl) {
    Write-Host "Cole a connection string do Neon no .env.local (DATABASE_URL=...)." -ForegroundColor Red
    exit 1
}

# O Neon entrega:  postgresql://usuario:senha@host/banco?sslmode=require
# O Java precisa:  jdbc:postgresql://host/banco?sslmode=require  + usuario e senha separados
if ($databaseUrl -notmatch '^postgres(?:ql)?://([^:]+):([^@]+)@(.+)$') {
    Write-Host "A DATABASE_URL nao esta no formato postgresql://usuario:senha@host/banco" -ForegroundColor Red
    exit 1
}
$env:DB_USERNAME = [Uri]::UnescapeDataString($Matches[1])
$env:DB_PASSWORD = [Uri]::UnescapeDataString($Matches[2])
# channel_binding nao e suportado pelo driver Java; o resto dos parametros fica.
$parts = $Matches[3] -split '\?', 2
$hostAndDb = $parts[0]
if ($parts.Count -eq 2) {
    $params = $parts[1] -split '&' | Where-Object { $_ -and $_ -notmatch '^channel_binding=' }
    if ($params) { $hostAndDb = $hostAndDb + "?" + ($params -join '&') }
}
$env:DB_URL = "jdbc:postgresql://$hostAndDb"

# Segredo do JWT: usa o do .env.local ou cria um so para esta execucao.
if ($values["JWT_SECRET"]) {
    $env:JWT_SECRET = $values["JWT_SECRET"]
} else {
    $env:JWT_SECRET = [Guid]::NewGuid().ToString() + [Guid]::NewGuid().ToString()
}

Write-Host "Iniciando a API em http://localhost:8080 ..." -ForegroundColor Green
Set-Location $PSScriptRoot
.\mvnw.cmd spring-boot:run
