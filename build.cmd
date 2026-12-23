@echo off
cd /d "%~dp0"
if not exist target mkdir target
if not exist target\classes mkdir target\classes
(for /r src\main\java %%f in (*.java) do @echo "%%f") > target\sources.txt
javac --release 17 -encoding UTF-8 -d target\classes @target\sources.txt || exit /b 1
xcopy /Y src\main\resources\* target\classes\ >nul
(echo Main-Class: com.example.app.Main&echo Class-Path: lib/h2-2.3.232.jar&echo.) > target\MANIFEST.MF
jar cfm BuyAll.jar target\MANIFEST.MF -C target\classes .
