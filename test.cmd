@echo off
cd /d "%~dp0"
call build.cmd || exit /b 1
if not exist target\test-classes mkdir target\test-classes
(for /r src\test\java %%f in (*.java) do @echo "%%f") > target\tests.txt
javac --release 17 -encoding UTF-8 -cp "target/classes;lib/h2-2.3.232.jar" -d target\test-classes @target\tests.txt || exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "target/classes;target/test-classes;lib/h2-2.3.232.jar" com.example.app.IntegrationTest || exit /b 1
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "target/classes;target/test-classes;lib/h2-2.3.232.jar" com.example.app.GuiSmoke
