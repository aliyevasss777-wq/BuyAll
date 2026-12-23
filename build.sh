#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p target/classes
find src/main/java -name '*.java' > target/sources.txt
javac --release 17 -encoding UTF-8 -d target/classes @target/sources.txt
cp src/main/resources/* target/classes/
printf 'Main-Class: com.example.app.Main\nClass-Path: lib/h2-2.3.232.jar\n\n' > target/MANIFEST.MF
jar cfm BuyAll.jar target/MANIFEST.MF -C target/classes .
