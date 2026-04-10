@echo off
cd /d "%~dp0"
echo Starting Snake Game...
set MAVEN_HOME=%~dp0apache-maven-3.9.6
set PATH=%MAVEN_HOME%\bin;%PATH%
call mvn clean compile javafx:run
