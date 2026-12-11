@echo off
rem Kompilasi proyek. Membutuhkan JDK 17 atau lebih baru.
if not exist out mkdir out
if not exist out\covers mkdir out\covers
dir /s /b src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
del sources.txt
copy /y resources\logo.png out\logo.png >nul
copy /y resources\covers\* out\covers\ >nul
echo Build selesai.
