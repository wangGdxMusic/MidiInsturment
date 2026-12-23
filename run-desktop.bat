@echo off
setlocal
cd /d "%~dp0"
for /d %%J in ("%USERPROFILE%\.jdks\*-11.0.*") do if exist "%%~fJ\bin\javac.exe" set "JAVA_HOME=%%~fJ"
call gradlew.bat :desktop:run
if errorlevel 1 pause
