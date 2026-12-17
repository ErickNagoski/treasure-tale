@echo off
rem Gera o jar do jogo e, se achar o jpackage do JDK, uma versao para Windows com Java embutido.
cd /d "%~dp0"

call gradlew.bat desktop:dist
if errorlevel 1 (
    echo.
    echo O build deu erro. Copie a mensagem acima e mande para quem esta te ajudando.
    pause
    exit /b 1
)

if exist dist rmdir /s /q dist
mkdir dist

set JAR=
for %%f in (desktop\build\libs\*.jar) do set JAR=%%~nxf
copy "desktop\build\libs\%JAR%" "dist\TreasureTale.jar" >nul
echo Jar criado em dist\TreasureTale.jar

rem procura o jpackage: no PATH, no JAVA_HOME e nas pastas comuns de instalacao do JDK
set JPACKAGE=
where jpackage >nul 2>nul && set JPACKAGE=jpackage
if not defined JPACKAGE if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jpackage.exe" set JPACKAGE="%JAVA_HOME%\bin\jpackage.exe"
if not defined JPACKAGE for /d %%d in ("%ProgramFiles%\Java\jdk*" "%ProgramFiles%\Eclipse Adoptium\jdk*" "%ProgramFiles%\Microsoft\jdk*" "%ProgramFiles%\Zulu\zulu*" "%ProgramFiles%\Amazon Corretto\jdk*" "%ProgramFiles%\BellSoft\LibericaJDK*") do if exist "%%d\bin\jpackage.exe" set JPACKAGE="%%d\bin\jpackage.exe"

if not defined JPACKAGE (
    echo.
    echo jpackage nao encontrado neste computador: so o jar foi gerado.
    echo Para gerar o zip com Java embutido, instale um JDK 17 ou mais novo e rode este script de novo.
    pause
    exit /b 0
)

echo Usando o jpackage: %JPACKAGE%
%JPACKAGE% --type app-image --name TreasureTale --input desktop\build\libs --main-jar %JAR% --main-class com.game.desktop.DesktopLauncher --dest dist\exe
if errorlevel 1 (
    echo.
    echo O jpackage deu erro (mensagem acima). O jar em dist\TreasureTale.jar continua valendo.
    pause
    exit /b 0
)
powershell -Command "Compress-Archive -Path 'dist\exe\TreasureTale' -DestinationPath 'dist\TreasureTale-Windows.zip' -Force"
echo.
echo Pronto: dist\TreasureTale-Windows.zip (nao precisa de Java instalado)
pause
