# Ejecuta el Sistema de Ventas POO en Windows (PowerShell).
#   .\ejecutar.ps1 -Clave "tu_clave"              ejecuta el sistema
#   .\ejecutar.ps1 -Clave "tu_clave" -CrearBD     crea (o reinicia) la base de datos y ejecuta
#   .\ejecutar.ps1 -Clave "tu_clave" -Pruebas     corre las pruebas unitarias
#   .\ejecutar.ps1 -Clave "tu_clave" -Evidencia   guarda un recorrido real en docs\evidencias
param(
    [Parameter(Mandatory = $true)][string]$Clave,
    [string]$Servidor = "localhost",
    [switch]$CrearBD,
    [switch]$Pruebas,
    [switch]$Evidencia
)

Set-Location $PSScriptRoot
$env:DB_PASS = $Clave
$env:DB_URL = "jdbc:sqlserver://${Servidor}:1433;databaseName=VentasISIL;encrypt=true;trustServerCertificate=true"

if (-not $env:JAVA_HOME -and -not (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Host "No se encontro el JDK. Instalalo con: winget install Microsoft.OpenJDK.21" -ForegroundColor Red
    Write-Host "Luego cierra y vuelve a abrir PowerShell." -ForegroundColor Red
    exit 1
}

if ($CrearBD) {
    if (-not (Get-Command sqlcmd -ErrorAction SilentlyContinue)) {
        Write-Host "No se encontro sqlcmd. Ejecuta sql\script_bd.sql en SSMS con F5." -ForegroundColor Red
        exit 1
    }
    sqlcmd -S $Servidor -U sa -P $Clave -C -b -isql\script_bd.sql
    if ($LASTEXITCODE -ne 0) { Write-Host "No se pudo crear la base de datos." -ForegroundColor Red; exit 1 }
}

if ($Pruebas) {
    .\mvnw.cmd -q test
    if ($LASTEXITCODE -eq 0) { Write-Host "Pruebas correctas." -ForegroundColor Green }
    exit $LASTEXITCODE
}

if ($Evidencia) {
    $env:DEMO_ARCHIVO = "docs\demo\entradas.txt"
    $env:MAVEN_OPTS = "-Dfile.encoding=UTF-8"
    [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
    $salida = .\mvnw.cmd -q compile exec:java
    $codigo = $LASTEXITCODE
    Remove-Item Env:DEMO_ARCHIVO, Env:MAVEN_OPTS
    $salida | Set-Content -Encoding UTF8 docs\evidencias\ejecucion.txt
    $salida
    Write-Host "Evidencia guardada en docs\evidencias\ejecucion.txt" -ForegroundColor Green
    exit $codigo
}

.\mvnw.cmd -q compile exec:java
