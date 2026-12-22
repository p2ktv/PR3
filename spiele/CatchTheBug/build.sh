#!/bin/bash
set -e
cd "$(dirname "$0")"

JAVAC="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"
JAR="${JAVA_HOME:+$JAVA_HOME/bin/}jar"
JUNIT=lib/junit-platform-console-standalone-1.11.4.jar

rm -rf out
mkdir -p out/classes out/test

"$JAVAC" --release 21 -encoding UTF-8 -d out/classes $(find src/main/java -name "*.java")
cp -r src/main/resources/. out/classes/

"$JAVAC" --release 21 -encoding UTF-8 -cp out/classes:$JUNIT -d out/test $(find src/test/java -name "*.java")
"$JAVA" -jar $JUNIT execute -cp out/classes:out/test --select-package catchthebug --details=tree

"$JAR" --create --file out/CatchTheBug.jar --main-class catchthebug.gui.CatchTheBugStart -C out/classes .
echo "Fertig: out/CatchTheBug.jar"
