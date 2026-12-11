package ui;

import config.KoneksiDatabase;
import service.DataAwalService;

import javax.swing.SwingUtilities;

/**
 * Titik masuk aplikasi.
 * Otomatis mengisi akun & buku contoh jika database masih kosong,
 * lalu menampilkan layar animasi pembuka (SplashFrame) sebelum Login UNSRI.
 */
public class Main {

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(KoneksiDatabase::tutup));
        SwingUtilities.invokeLater(() -> {
            Tema.pasang();
            try {
                DataAwalService awal = new DataAwalService();
                awal.isiDataContoh();
            } catch (RuntimeException e) {
                Pesan.tangani(null, e);
                System.exit(1);
            }
            new SplashFrame().setVisible(true);
        });
    }
}
