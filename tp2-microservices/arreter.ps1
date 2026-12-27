# Arrete les services du TP2 (uniquement ceux-ci)
Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
    Where-Object { $_.CommandLine -match '(discovery|config|customer|inventory|gateway|billing|ai-agent)-service-0\.0\.1-SNAPSHOT\.jar' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force }
