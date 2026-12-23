@echo off
rem Baut das Geheimschrift-Labor: kompilieren, Tests ausfuehren und JAR erstellen.
rem Benoetigt ein JDK ab Version 21. Wenn JAVA_HOME nicht gesetzt ist,
rem nehme ich das JDK, das IntelliJ unter %USERPROFILE%\.jdks installiert hat.

setlocal
cd /d "%~dp0"

if "%JAVA_HOME%"=="" set "JAVA_HOME=%USERPROFILE%\.jdks\ms-21.0.12"
set "JBIN=%JAVA_HOME%\bin"
set "JUNIT=lib\junit-platform-console-standalone-1.11.4.jar"

if not exist "%JBIN%\javac.exe" (
    echo Kein JDK gefunden. Bitte JAVA_HOME auf ein JDK 21 setzen.
    exit /b 1
)

echo [1/4] Alte Dateien loeschen
if exist build rmdir /s /q build
mkdir build\classes build\test-classes

echo [2/4] Quellcode kompilieren
dir /s /b src\*.java > build\sources.txt
"%JBIN%\javac" -encoding UTF-8 --release 21 -d build\classes @build\sources.txt || exit /b 1

echo [3/4] Tests ausfuehren
dir /s /b test\*.java > build\tests.txt
"%JBIN%\javac" -encoding UTF-8 --release 21 -cp "build\classes;%JUNIT%" -d build\test-classes @build\tests.txt || exit /b 1
"%JBIN%\java" -jar "%JUNIT%" execute -cp "build\classes;build\test-classes" --scan-classpath --disable-banner --details=tree || exit /b 1

echo [4/4] JAR erstellen
"%JBIN%\jar" --create --file GeheimschriftLabor.jar --main-class geheimschrift.Main -C build\classes . || exit /b 1

echo Fertig: GeheimschriftLabor.jar
endlocal
