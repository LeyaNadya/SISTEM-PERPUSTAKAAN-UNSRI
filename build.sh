#!/bin/sh
# Kompilasi proyek. Membutuhkan JDK 17 atau lebih baru.
set -e
mkdir -p out/covers
javac --release 17 -encoding UTF-8 -d out $(find src -name "*.java")
cp resources/logo.png out/logo.png
cp resources/covers/* out/covers/
echo "Build selesai."
