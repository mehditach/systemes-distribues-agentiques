# Enregistre les tokens des bots dans les variables d'environnement de l'utilisateur.
# La saisie est masquee et rien n'est ecrit dans le projet.
foreach ($nom in "TELEGRAM_BOT_TOKEN", "DISCORD_BOT_TOKEN") {
    $secret = Read-Host "Collez $nom puis Entree" -AsSecureString
    $valeur = (New-Object System.Net.NetworkCredential("", $secret)).Password.Trim()
    if ($valeur.Length -lt 30) {
        Write-Host "Trop court : $nom non enregistre. Relancez le script." -ForegroundColor Red
        continue
    }
    [Environment]::SetEnvironmentVariable($nom, $valeur, "User")
    Write-Host "$nom enregistre." -ForegroundColor Green
}
