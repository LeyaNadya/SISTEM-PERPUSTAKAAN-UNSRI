package config;

import java.time.LocalDate;

/** Sumber tanggal hari itu. Properti -Dapp.hari_ini=yyyy-MM-dd hanya dipakai untuk uji coba. */
public final class Waktu {
    private Waktu() {
    }

    public static LocalDate hariIni() {
        String paksa = System.getProperty("app.hari_ini");
        return paksa == null || paksa.isBlank() ? LocalDate.now() : LocalDate.parse(paksa.trim());
    }
}
