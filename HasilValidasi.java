package service;

import model.AturanException;

import java.util.ArrayList;
import java.util.List;

/** Kumpulan hasil pemeriksaan aturan bisnis untuk satu transaksi. */
public class HasilValidasi {

    public static class Cek {
        private final String teks;
        private final boolean lolos;
        private final String pesanGagal;

        Cek(String teks, boolean lolos, String pesanGagal) {
            this.teks = teks;
            this.lolos = lolos;
            this.pesanGagal = pesanGagal;
        }

        public String getTeks() {
            return teks;
        }

        public boolean isLolos() {
            return lolos;
        }

        public String getPesanGagal() {
            return pesanGagal;
        }
    }

    private final List<Cek> daftar = new ArrayList<>();

    public HasilValidasi tambah(String teks, boolean lolos, String pesanGagal) {
        daftar.add(new Cek(teks, lolos, pesanGagal));
        return this;
    }

    public List<Cek> getDaftar() {
        return daftar;
    }

    public boolean semuaLolos() {
        return daftar.stream().allMatch(Cek::isLolos);
    }

    /** Melempar AturanException yang menyebutkan seluruh syarat yang gagal. */
    public void pastikanLolos(String awalan) {
        StringBuilder sb = new StringBuilder();
        for (Cek c : daftar) {
            if (!c.isLolos() && c.getPesanGagal() != null) {
                sb.append("\n- ").append(c.getPesanGagal());
            }
        }
        if (sb.length() > 0) {
            throw new AturanException(awalan + sb);
        }
    }
}
