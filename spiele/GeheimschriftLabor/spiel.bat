@echo off
rem Startet das Geheimschrift-Labor unter Windows. Benoetigt Java ab Version 21.
cd /d "%~dp0"
if not "%JAVA_HOME%"=="" (
    "%JAVA_HOME%\bin\javaw" -jar GeheimschriftLabor.jar
) else if exist "%USERPROFILE%\.jdks\ms-21.0.12\bin\javaw.exe" (
    "%USERPROFILE%\.jdks\ms-21.0.12\bin\javaw" -jar GeheimschriftLabor.jar
) else (
    javaw -jar GeheimschriftLabor.jar
)
