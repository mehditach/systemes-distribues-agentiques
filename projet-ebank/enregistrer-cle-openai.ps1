# Enregistre la cle OpenAI dans les variables d'environnement de l'utilisateur.
# La saisie est masquee et rien n'est ecrit dans le projet.
$secret = Read-Host "Collez la cle OpenAI puis Entree" -AsSecureString
$valeur = (New-Object System.Net.NetworkCredential("", $secret)).Password.Trim()
if (-not $valeur.StartsWith("sk-") -or $valeur.Length -lt 30) {
    Write-Host "Cle non valide : rien n'est enregistre. Relancez le script." -ForegroundColor Red
    exit 1
}
[Environment]::SetEnvironmentVariable("EBANK_OPENAI_KEY", $valeur, "User")
Write-Host "Cle enregistree." -ForegroundColor Green
