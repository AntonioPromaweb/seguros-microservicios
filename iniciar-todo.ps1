# Arranca toda la arquitectura en el orden correcto, cada componente en su ventana.
# Uso:  .\iniciar-todo.ps1                 (perfil dev)
#       .\iniciar-todo.ps1 -Perfil test
# Si PowerShell lo bloquea:  Set-ExecutionPolicy -Scope Process Bypass
param([string]$Perfil = "dev")

$raiz = Split-Path -Parent $MyInvocation.MyCommand.Path

function Esperar-Puerto($puerto, $nombre) {
    Write-Host "Esperando a $nombre (puerto $puerto)..." -ForegroundColor Yellow
    for ($i = 0; $i -lt 90; $i++) {
        if (Test-NetConnection -ComputerName localhost -Port $puerto -InformationLevel Quiet -WarningAction SilentlyContinue) {
            Write-Host "$nombre listo." -ForegroundColor Green; return
        }
        Start-Sleep -Seconds 2
    }
    Write-Host "$nombre no respondio a tiempo. Revise su ventana." -ForegroundColor Red
}

function Iniciar($carpeta, $conPerfil = $true) {
    # El perfil dev/test/prod solo aplica a los servicios y al gateway, no a Eureka ni al Config Server
    $pre = ""
    if ($conPerfil) { $pre = "`$env:SPRING_PROFILES_ACTIVE='$Perfil'; " }
    $cmd = $pre + "cd '$raiz\$carpeta'; mvn spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd
}

Iniciar "eureka-server" $false;  Esperar-Puerto 8761 "Eureka Server"
Iniciar "config-server" $false;  Esperar-Puerto 8888 "Config Server"
Iniciar "cliente-service";       Esperar-Puerto 8081 "cliente-service"
Iniciar "poliza-service";        Esperar-Puerto 8082 "poliza-service"
Iniciar "siniestro-service";     Esperar-Puerto 8083 "siniestro-service"
Iniciar "api-gateway";           Esperar-Puerto 8080 "API Gateway"
Write-Host "Todo en ejecucion con perfil '$Perfil'. Eureka: http://localhost:8761  |  Gateway: http://localhost:8080" -ForegroundColor Cyan
