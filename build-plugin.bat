@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.11"
set "PATH=%JAVA_HOME%\bin;%PATH%"
if exist "%~dp0.gradle-local\gradle-9.5.1\bin\gradle.bat" (
  call "%~dp0.gradle-local\gradle-9.5.1\bin\gradle.bat" build
) else (
  call "%~dp0gradlew.bat" build
)
