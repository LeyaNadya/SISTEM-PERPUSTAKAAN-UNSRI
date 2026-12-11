package ui;

import model.Pengguna;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Jendela Admin dengan enam menu. */
public class AdminFrame extends FrameSidebar {

    public AdminFrame(Pengguna admin) {
        super("Admin", menu(admin));
        bukaAwal();
    }

    private static Map<String, Supplier<PanelHalaman>> menu(Pengguna admin) {
        Map<String, Supplier<PanelHalaman>> m = new LinkedHashMap<>();
        m.put("Dashboard", PanelDashboard::new);
        m.put("Kelola Akun & Parameter", () -> new PanelAkunParameter(admin));
        m.put("Data Anggota", PanelAnggota::new);
        m.put("Data Buku", PanelBuku::new);
        m.put("Katalog & Pencarian", PanelKatalog::new);
        m.put("Cetak / Ekspor Laporan", PanelLaporan::new);
        return m;
    }
}
