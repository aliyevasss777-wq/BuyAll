#!/bin/sh
set -eu
cd "$(dirname "$0")"
sh build.sh
mkdir -p target/test-classes
find src/test/java -name '*.java' > target/tests.txt
javac --release 17 -encoding UTF-8 -cp target/classes:lib/h2-2.3.232.jar -d target/test-classes @target/tests.txt
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp target/classes:target/test-classes:lib/h2-2.3.232.jar com.example.app.IntegrationTest
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp target/classes:target/test-classes:lib/h2-2.3.232.jar com.example.app.GuiSmoke
