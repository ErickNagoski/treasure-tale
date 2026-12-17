@echo off
rem Gera o jar do jogo e, se o JDK tiver o jpackage, uma versao para Windows com Java embutido.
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

where jpackage >nul 2>nul
if errorlevel 1 (
    echo jpackage nao encontrado: so o jar foi gerado.
    pause
    exit /b 0
)

jpackage --type app-image --name TreasureTale --input desktop\build\libs --main-jar %JAR% --main-class com.game.desktop.DesktopLauncher --dest dist\exe
if errorlevel 1 (
    echo jpackage deu erro: use o jar em dist\TreasureTale.jar
    pause
    exit /b 0
)
powershell -Command "Compress-Archive -Path 'dist\exe\TreasureTale' -DestinationPath 'dist\TreasureTale-Windows.zip' -Force"
echo.
echo Pronto: dist\TreasureTale-Windows.zip (nao precisa de Java instalado)
pause
