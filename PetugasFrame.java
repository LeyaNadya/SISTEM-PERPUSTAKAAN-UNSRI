package ui;

import model.Pengguna;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Jendela Petugas Sirkulasi (tanpa menu Transaksi Susulan). */
public class PetugasFrame extends FrameSidebar {

    public PetugasFrame(Pengguna petugas) {
        super("Petugas Sirkulasi", menu(petugas));
        bukaAwal();
    }

    private static Map<String, Supplier<PanelHalaman>> menu(Pengguna petugas) {
        Map<String, Supplier<PanelHalaman>> m = new LinkedHashMap<>();
        m.put("Dashboard", PanelDashboard::new);
        m.put("Data Anggota", PanelAnggota::new);
        m.put("Data Buku", PanelBuku::new);
        m.put("Antrean Buku", PanelAntrean::new);
        m.put("Katalog & Pencarian", PanelKatalog::new);
        m.put("Catat Peminjaman", () -> new PanelPeminjaman(petugas));
        m.put("Catat Pengembalian", () -> new PanelPengembalian(petugas));
        m.put("Pembayaran Denda", () -> new PanelDenda(petugas));
        m.put("Proses Perpanjangan", () -> new PanelPerpanjangan(petugas));
        m.put("Cetak / Ekspor Laporan", PanelLaporan::new);
        return m;
    }
}
