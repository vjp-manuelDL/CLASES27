@echo off
rem aqui arranco NexFlow Core con el jar que ya lleva todas las librerias dentro
rem solo hace falta tener Java 17 o superior instalado
cd /d "%~dp0"
if exist dist\NexFlowCore.jar (
    java -jar dist\NexFlowCore.jar
) else (
    rem aqui uso el jar que genera mvn package si no esta el de dist
    java -jar target\NexFlowCore.jar
)
if errorlevel 1 pause
