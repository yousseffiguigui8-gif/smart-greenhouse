@echo off
rem Lance toute la demonstration : serveur, interface, puis les 3 serres.
cd /d "%~dp0"

echo Compilation...
javac -encoding UTF-8 -sourcepath src -d bin src/server/network/ServeurCentral.java src/agent/AgentSerre.java src/client/ClientMain.java
if errorlevel 1 (
    echo Erreur de compilation.
    pause
    exit /b 1
)

echo 1. Demarrage du serveur
start "Serveur" cmd /k java -cp bin server.network.ServeurCentral
timeout /t 4 /nobreak >nul

echo 2. Demarrage de l'interface
start "Interface" cmd /k java -cp bin client.ClientMain

echo.
echo Connecte-toi dans l'interface, puis reviens ici.
echo Appuie sur une touche pour lancer les 3 serres.
pause >nul

echo 3. Demarrage des serres
start "Serre 1" cmd /k java -cp bin agent.AgentSerre config/serre1.properties
start "Serre 2" cmd /k java -cp bin agent.AgentSerre config/serre2.properties
start "Serre 3" cmd /k java -cp bin agent.AgentSerre config/serre3.properties
