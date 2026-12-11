#!/bin/sh
# Menjalankan aplikasi. Letakkan mysql-connector-j-*.jar di folder lib terlebih dahulu.
# Argumen opsional: --data-contoh (mengisi buku dan anggota contoh pada basis data kosong).
java -cp "out:lib/*" ui.Main "$@"
