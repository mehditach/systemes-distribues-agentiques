# Lance les services du TP2 dans le bon ordre. Arret : .\arreter.ps1
# Prerequis : .\mvnw.cmd clean package
param([string]$Java = "java", [string]$ProfilGateway = "", [switch]$Attendre)
Set-Location $PSScriptRoot
# Tokens des bots : lus dans les variables d'environnement de l'utilisateur, jamais dans le code
foreach ($n in "TELEGRAM_BOT_TOKEN", "DISCORD_BOT_TOKEN") {
    $v = [Environment]::GetEnvironmentVariable($n, "User")
    if ($v) { Set-Item "env:$n" $v }
}
New-Item -ItemType Directory -Force logs | Out-Null

function Start-Service2($nom, $options = @()) {
    $arguments = @("-Xmx256m", "-jar", "$nom/target/$nom-0.0.1-SNAPSHOT.jar") + $options
    Start-Process $Java -ArgumentList $arguments -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput "logs/$nom.log" -RedirectStandardError "logs/$nom.err"
}
function Wait-Port($port) {
    foreach ($i in 1..60) {
        if (Test-NetConnection localhost -Port $port -InformationLevel Quiet -WarningAction SilentlyContinue) { return }
        Start-Sleep 2
    }
    throw "Le port $port ne repond pas"
}

$p = @()
$p += Start-Service2 "discovery-service"; Wait-Port 8761
$p += Start-Service2 "config-service";    Wait-Port 9999
$p += Start-Service2 "customer-service"
$p += Start-Service2 "inventory-service"
$p += Start-Service2 "billing-service"
$options = @(); if ($ProfilGateway) { $options = @("--spring.profiles.active=$ProfilGateway") }
$p += Start-Service2 "gateway-service" $options
Wait-Port 8888
# L'agent IA démarre en dernier : les serveurs MCP doivent être prêts (Ollama doit tourner)
Wait-Port 8081; Wait-Port 8082; Wait-Port 8083
$p += Start-Service2 "ai-agent-service"; Wait-Port 8087
Write-Host "Architecture lancee : http://localhost:8761 (Eureka), http://localhost:8888 (Gateway)"
if ($Attendre) { Wait-Process -Id $p.Id }
