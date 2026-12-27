# Enregistre une cle d'IA dans les variables d'environnement de l'utilisateur.
# La saisie est masquee et rien n'est ecrit dans le projet.
# Usage : .\enregistrer-cle.ps1 gemini   ou   .\enregistrer-cle.ps1 openai
param([ValidateSet("gemini", "openai")][string]$Fournisseur = "gemini")
$secret = Read-Host "Collez la cle $Fournisseur puis Entree" -AsSecureString
$valeur = (New-Object System.Net.NetworkCredential("", $secret)).Password.Trim()
# Les cles OpenAI commencent par sk-, pas celles de Gemini
$estOpenai = $valeur.StartsWith("sk-")
if ($valeur.Length -lt 30 -or $valeur -match "\s" -or $estOpenai -ne ($Fournisseur -eq "openai")) {
    Write-Host "Cle non valide : rien n'est enregistre. Relancez le script." -ForegroundColor Red
    exit 1
}
[Environment]::SetEnvironmentVariable("EBANK_$($Fournisseur.ToUpper())_KEY", $valeur, "User")
Write-Host "Cle enregistree." -ForegroundColor Green
