# Prend les captures du TP2 (services lances) et ajoute le nom de l'etudiant sur chacune.
param([string]$Telegram = "")
$edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
$dossier = Join-Path $PSScriptRoot "captures"
New-Item -ItemType Directory -Force $dossier | Out-Null
Add-Type -AssemblyName System.Drawing

function Add-Nom($source, $cible, $recadrage) {
    $image = [System.Drawing.Image]::FromFile($source)
    $zone = New-Object System.Drawing.Rectangle 0, 0, $image.Width, $image.Height
    if ($recadrage) { $zone = New-Object System.Drawing.Rectangle $recadrage }
    $bmp = New-Object System.Drawing.Bitmap $zone.Width, ($zone.Height + $(if ($recadrage) { 56 } else { 0 }))
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.DrawImage($image, (New-Object System.Drawing.Rectangle 0, 0, $zone.Width, $zone.Height), $zone, [System.Drawing.GraphicsUnit]::Pixel)
    $police = New-Object System.Drawing.Font "Segoe UI", 16, ([System.Drawing.FontStyle]::Bold)
    $texte = "Elmehdi TACHTOUKT"
    $t = $g.MeasureString($texte, $police)
    $x = $zone.Width - $t.Width - 30
    $y = $bmp.Height - $t.Height - 12
    $g.FillRectangle([System.Drawing.Brushes]::Gold, $x - 8, $y - 4, $t.Width + 16, $t.Height + 8)
    $g.DrawString($texte, $police, [System.Drawing.Brushes]::Black, $x, $y)
    $bmp.Save($cible, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose(); $image.Dispose()
}

$question = [uri]::EscapeDataString("Quel est le total de la facture du client Amine ?")
$pages = [ordered]@{
    "1-clients"         = "http://localhost:8081/api/customers"
    "2-produits"        = "http://localhost:8082/api/products"
    "3-gateway-statique"  = "http://localhost:8889/api/customers"
    "5-eureka"          = "http://localhost:8761/"
    "6-gateway-dynamique" = "http://localhost:8888/customer-service/api/customers"
    "7-facture"         = "http://localhost:8888/billing-service/api/bills/1"
    "8-configuration"   = "http://localhost:9999/billing-service/default"
    "9-agent"           = "http://localhost:8087/chat?message=$question&conversation=capture"
}
$profil = Join-Path $env:TEMP "edge-captures-tp2"
foreach ($nom in $pages.Keys) {
    $brut = Join-Path $env:TEMP "$nom-brut.png"
    Remove-Item $brut -ErrorAction SilentlyContinue
    $hauteur = if ($nom -eq "5-eureka") { 900 } else { 720 }
    Start-Process $edge -Wait -ArgumentList "--headless", "--disable-gpu", "--user-data-dir=$profil", "--window-size=1280,$hauteur", "--timeout=90000", "--screenshot=$brut", "`"$($pages[$nom])`""
    Start-Sleep 1
    if (Test-Path $brut) { Add-Nom $brut (Join-Path $dossier "$nom.png"); "$nom ok" } else { "$nom ECHEC" }
}
if ($Telegram) {
    # On garde seulement la conversation avec le bot (pas la liste des autres discussions)
    Add-Nom $Telegram (Join-Path $dossier "10-telegram.png") @(440, 390, 750, 126)
    "10-telegram ok"
}
