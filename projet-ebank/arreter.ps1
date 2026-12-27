# Arrete les services du projet (uniquement ceux-ci)
Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
    Where-Object { $_.CommandLine -match '(discovery-service|config-service|customer-service|ebank-service|gateway-service|ebank-chatbot-service)/target/' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force }
