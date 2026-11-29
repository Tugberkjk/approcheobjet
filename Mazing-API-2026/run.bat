@echo off
rem Compile puis lance le jeu (Windows). Necessite un JDK 21 ou plus.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp lib\mazing.jar -d out @sources.txt
del sources.txt
java -cp "out;resources;lib\mazing.jar" fr.ubordeaux.ao.dungeon.Main
