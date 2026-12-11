package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.Callable;

/**
 * Menyediakan koneksi JDBC ke MySQL dan pengendali transaksi (setAutoCommit, commit, rollback)
 * yang dipakai kelas service. Pengaturan dibaca dari berkas koneksi.properties.
 */
public final class KoneksiDatabase {
    private static final Properties PENGATURAN = muatPengaturan();
    private static Connection koneksi;
    private static int kedalaman;

    private KoneksiDatabase() {
    }

    private static Properties muatPengaturan() {
        Properties p = new Properties();
        p.setProperty("url", "jdbc:mysql://localhost:3306/perpustakaan_unsri"
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8");
        p.setProperty("user", "root");
        p.setProperty("password", "");
        String berkas = System.getProperty("app.koneksi", "koneksi.properties");
        try (InputStream in = new FileInputStream(berkas)) {
            p.load(in);
        } catch (IOException e) {
            // berkas tidak ada: pakai nilai bawaan
        }
        return p;
    }

    public static synchronized Connection getKoneksi() {
        try {
            if (koneksi == null || koneksi.isClosed() || !koneksi.isValid(2)) {
                koneksi = DriverManager.getConnection(PENGATURAN.getProperty("url"),
                        PENGATURAN.getProperty("user"), PENGATURAN.getProperty("password"));
                koneksi.setAutoCommit(true);
                kedalaman = 0;
            }
            return koneksi;
        } catch (SQLException e) {
            String sebab = e.getMessage() == null ? "" : e.getMessage();
            if (sebab.contains("No suitable driver")) {
                sebab = "Driver MySQL Connector/J tidak ditemukan. Letakkan berkas jar di folder lib.";
            }
            throw new DataException("Tidak dapat terhubung ke basis data. " + sebab, e);
        }
    }

    public static synchronized void setAutoCommit(boolean nilai) {
        try {
            getKoneksi().setAutoCommit(nilai);
        } catch (SQLException e) {
            throw new DataException("Gagal mengatur mode transaksi.", e);
        }
    }

    public static synchronized void commit() {
        try {
            getKoneksi().commit();
        } catch (SQLException e) {
            throw new DataException("Gagal menyimpan transaksi.", e);
        }
    }

    public static synchronized void rollback() {
        try {
            getKoneksi().rollback();
        } catch (SQLException e) {
            throw new DataException("Gagal membatalkan transaksi.", e);
        }
    }

    /**
     * Menjalankan seluruh langkah dalam satu transaksi JDBC. Pemanggilan bersarang bergabung ke
     * transaksi terluar sehingga semua langkah berhasil bersama atau dibatalkan bersama.
     */
    public static synchronized <T> T dalamTransaksi(Callable<T> kerja) {
        boolean terluar = kedalaman == 0;
        if (terluar) {
            setAutoCommit(false);
        }
        kedalaman++;
        try {
            T hasil = kerja.call();
            if (terluar) {
                commit();
            }
            return hasil;
        } catch (RuntimeException e) {
            if (terluar) {
                rollbackAman();
            }
            throw e;
        } catch (Exception e) {
            if (terluar) {
                rollbackAman();
            }
            throw new DataException(e.getMessage(), e);
        } finally {
            kedalaman--;
            if (terluar) {
                try {
                    setAutoCommit(true);
                } catch (DataException ignored) {
                    // koneksi akan dibuka ulang pada pemanggilan berikutnya
                }
            }
        }
    }

    private static void rollbackAman() {
        try {
            rollback();
        } catch (DataException ignored) {
            // koneksi sudah terputus
        }
    }

    public static synchronized void tutup() {
        try {
            if (koneksi != null) {
                koneksi.close();
            }
        } catch (SQLException ignored) {
            // diabaikan saat keluar
        }
        koneksi = null;
    }
}
