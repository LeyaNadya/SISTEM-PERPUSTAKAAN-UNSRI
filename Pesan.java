package ui;

import config.DataException;
import model.AturanException;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Dialog pesan polos tanpa ikon. */
public final class Pesan {
    private Pesan() {
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.PLAIN_MESSAGE);
    }

    public static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Tidak dapat diproses", JOptionPane.PLAIN_MESSAGE);
    }

    public static void galat(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Kesalahan", JOptionPane.PLAIN_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pesan, String ya) {
        Object[] pilihan = {ya, "Batal"};
        return JOptionPane.showOptionDialog(induk, pesan, "Konfirmasi", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, pilihan, pilihan[1]) == 0;
    }

    /** Menampilkan penolakan aturan sebagai peringatan dan kegagalan teknis sebagai kesalahan. */
    public static void tangani(Component induk, RuntimeException e) {
        if (e instanceof AturanException) {
            peringatan(induk, e.getMessage());
        } else if (e instanceof DataException) {
            galat(induk, e.getMessage());
        } else {
            galat(induk, "Terjadi kesalahan: " + e);
        }
    }
}
