@echo off
rem Menjalankan aplikasi. Letakkan mysql-connector-j-*.jar di folder lib terlebih dahulu.
rem Argumen opsional: --data-contoh
java -cp "out;lib/*" ui.Main %*
