@echo off
rem Compila e abre o MedalTracker. Basta dar duplo clique neste arquivo.
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK nao encontrado. Instale o JDK 11 ou superior e tente novamente.
    pause
    exit /b 1
)

echo Compilando o MedalTracker...
javac -encoding UTF-8 -d out -sourcepath src src\br\com\medaltracker\Main.java
if errorlevel 1 (
    echo.
    echo Erro ao compilar. Veja as mensagens acima.
    pause
    exit /b 1
)

start "" javaw -cp out br.com.medaltracker.Main
