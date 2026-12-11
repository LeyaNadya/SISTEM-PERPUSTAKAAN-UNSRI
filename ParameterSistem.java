package model;

import java.time.LocalDateTime;

/** Satu versi parameter aturan peminjaman dan tarif denda. */
public class ParameterSistem {
    private int idParameter;
    private int idUser;
    private int durasiPinjamHari;
    private int durasiPerpanjanganHari;
    private int batasTotalHari;
    private double tarifDendaHarian;
    private int batasMaksBuku;
    private int batasAmbilAntreanHari;
    private LocalDateTime tanggalBerlaku;
    private boolean statusAktif;

    /** Nilai bawaan sesuai Tabel 4.2. */
    public static ParameterSistem bawaan() {
        ParameterSistem p = new ParameterSistem();
        p.durasiPinjamHari = 14;
        p.durasiPerpanjanganHari = 14;
        p.batasTotalHari = 30;
        p.tarifDendaHarian = 500;
        p.batasMaksBuku = 3;
        p.batasAmbilAntreanHari = 2;
        p.statusAktif = true;
        return p;
    }

    public void validasi() {
        if (durasiPinjamHari < 1) {
            throw new AturanException("Durasi pinjam minimal 1 hari.");
        }
        if (durasiPerpanjanganHari < 1) {
            throw new AturanException("Durasi perpanjangan minimal 1 hari.");
        }
        if (batasTotalHari < durasiPinjamHari) {
            throw new AturanException("Batas total masa pinjam tidak boleh lebih kecil daripada durasi pinjam.");
        }
        if (tarifDendaHarian < 0) {
            throw new AturanException("Tarif denda per hari tidak boleh negatif.");
        }
        if (batasMaksBuku < 1) {
            throw new AturanException("Batas maksimal buku dipinjam minimal 1.");
        }
        if (batasAmbilAntreanHari < 1) {
            throw new AturanException("Batas ambil buku antrean minimal 1 hari.");
        }
    }

    public int getIdParameter() {
        return idParameter;
    }

    public void setIdParameter(int idParameter) {
        this.idParameter = idParameter;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public int getDurasiPinjamHari() {
        return durasiPinjamHari;
    }

    public void setDurasiPinjamHari(int durasiPinjamHari) {
        this.durasiPinjamHari = durasiPinjamHari;
    }

    public int getDurasiPerpanjanganHari() {
        return durasiPerpanjanganHari;
    }

    public void setDurasiPerpanjanganHari(int durasiPerpanjanganHari) {
        this.durasiPerpanjanganHari = durasiPerpanjanganHari;
    }

    public int getBatasTotalHari() {
        return batasTotalHari;
    }

    public void setBatasTotalHari(int batasTotalHari) {
        this.batasTotalHari = batasTotalHari;
    }

    public double getTarifDendaHarian() {
        return tarifDendaHarian;
    }

    public void setTarifDendaHarian(double tarifDendaHarian) {
        this.tarifDendaHarian = tarifDendaHarian;
    }

    public int getBatasMaksBuku() {
        return batasMaksBuku;
    }

    public void setBatasMaksBuku(int batasMaksBuku) {
        this.batasMaksBuku = batasMaksBuku;
    }

    public int getBatasAmbilAntreanHari() {
        return batasAmbilAntreanHari;
    }

    public void setBatasAmbilAntreanHari(int batasAmbilAntreanHari) {
        this.batasAmbilAntreanHari = batasAmbilAntreanHari;
    }

    public LocalDateTime getTanggalBerlaku() {
        return tanggalBerlaku;
    }

    public void setTanggalBerlaku(LocalDateTime tanggalBerlaku) {
        this.tanggalBerlaku = tanggalBerlaku;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(boolean statusAktif) {
        this.statusAktif = statusAktif;
    }
}
