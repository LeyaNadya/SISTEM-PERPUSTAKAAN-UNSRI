package config;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Format tampilan tanggal, rupiah, dan kode transaksi. */
public final class Format {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat RUPIAH;

    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.ROOT);
        s.setGroupingSeparator('.');
        RUPIAH = new DecimalFormat("#,##0", s);
    }

    private Format() {
    }

    public static String tanggal(LocalDate t, String kosong) {
        return t == null ? kosong : TANGGAL.format(t);
    }

    public static String tanggal(LocalDate t) {
        return tanggal(t, "");
    }

    /** Mengurai dd/mm/yyyy. Mengembalikan null bila teks kosong dan melempar AturanException bila salah format. */
    public static LocalDate urai(String teks, String namaIsian) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(teks.trim(), TANGGAL);
        } catch (DateTimeParseException e) {
            throw new model.AturanException(namaIsian + " harus berformat dd/mm/yyyy.");
        }
    }

    public static synchronized String rupiah(double nilai) {
        return "Rp" + RUPIAH.format(Math.round(nilai));
    }

    public static String kodePinjam(int id) {
        return String.format("P%04d", id);
    }

    public static String kodeDenda(int id) {
        return String.format("D%03d", id);
    }

    /** Mengambil angka dari kode seperti P0101 atau 101. Mengembalikan -1 bila tidak ada angka. */
    public static int angkaDari(String teks) {
        if (teks == null) {
            return -1;
        }
        String d = teks.replaceAll("\\D", "");
        if (d.isEmpty() || d.length() > 9) {
            return -1;
        }
        return Integer.parseInt(d);
    }
}
