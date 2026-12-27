# Lance les services du projet dans le bon ordre. Arret : .\arreter.ps1
# Prerequis : .\mvnw.cmd clean package
param([string]$Java = "java", [ValidateSet("auto", "gemini", "openai", "ollama")][string]$Modele = "auto", [switch]$Attendre)
Set-Location $PSScriptRoot
# Tokens et cle : lus dans les variables d'environnement de l'utilisateur, jamais dans le code
foreach ($n in "TELEGRAM_BOT_TOKEN", "DISCORD_BOT_TOKEN", "EBANK_GEMINI_KEY", "EBANK_OPENAI_KEY") {
    $v = [Environment]::GetEnvironmentVariable($n, "User")
    if ($v) { Set-Item "env:$n" $v }
}
# auto : Gemini si sa cle est enregistree, sinon OpenAI, sinon Ollama
if ($Modele -eq "auto") { $Modele = if ($env:EBANK_GEMINI_KEY) { "gemini" } elseif ($env:EBANK_OPENAI_KEY) { "openai" } else { "ollama" } }
$env:MODELE_IA = if ($Modele -eq "gemini") { "google-genai" } else { $Modele }
Write-Host "Modele IA : $Modele"
New-Item -ItemType Directory -Force logs | Out-Null

function Start-Module2($nom) {
    Start-Process $Java -ArgumentList "-Xmx256m", "-jar", "$nom/target/$nom-0.0.1-SNAPSHOT.jar" `
        -WindowStyle Hidden -PassThru -RedirectStandardOutput "logs/$nom.log" -RedirectStandardError "logs/$nom.err"
}
function Wait-Port($port) {
    foreach ($i in 1..90) {
        if (Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue) { return }
        Start-Sleep 2
    }
    throw "Le port $port ne repond pas"
}

$p = @()
$p += Start-Module2 "discovery-service"; Wait-Port 8761
$p += Start-Module2 "config-service";    Wait-Port 8888
$p += Start-Module2 "customer-service"
$p += Start-Module2 "ebank-service"
$p += Start-Module2 "gateway-service"
Wait-Port 8056; Wait-Port 8057; Wait-Port 9999
# Le chatbot demarre en dernier : les serveurs MCP doivent etre prets (avec le modele ollama, Ollama doit tourner)
if (Test-Path "ebank-chatbot-service/target/ebank-chatbot-service-0.0.1-SNAPSHOT.jar") {
    $p += Start-Module2 "ebank-chatbot-service"; Wait-Port 8058
}
Write-Host "Projet lance : http://localhost:8761 (Eureka), http://localhost:9999 (Gateway)"
if ($Attendre) { Wait-Process -Id $p.Id }
