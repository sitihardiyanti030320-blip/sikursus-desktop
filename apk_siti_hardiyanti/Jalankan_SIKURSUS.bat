@echo off
cd /d "%~dp0"
java -jar sikursus-desktop-1.0-SNAPSHOT-jar-with-dependencies.jar
if errorlevel 1 pause
