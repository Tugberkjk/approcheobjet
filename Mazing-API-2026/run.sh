#!/bin/sh
# Compile puis lance le jeu (macOS / Linux). Nécessite un JDK 21 ou plus.
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac -encoding UTF-8 -cp lib/mazing.jar -d out $(find src -name '*.java')
java -cp "out:resources:lib/mazing.jar" fr.ubordeaux.ao.dungeon.Main
