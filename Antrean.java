package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Satu pendaftar pada daftar tunggu sebuah buku. */
public class Antrean {
    private int idAntrean;
    private int idAnggota;
    private int idBuku;
    private LocalDateTime waktuDaftar;
    private int nomorUrut;
    private String statusAntrean;
    private LocalDate batasAmbil;
    private String namaAnggota;
    private String nomorIdentitas;
    private String judulBuku;

    public static final String MENUNGGU = "Menunggu";
    public static final String SIAP_DIAMBIL = "Siap Diambil";
    public static final String SELESAI = "Selesai";
    public static final String DIBATALKAN = "Dibatalkan";
    public static final String KEDALUWARSA = "Kedaluwarsa";

    public Antrean() {
        statusAntrean = MENUNGGU;
    }

    /** Aktif berarti masih Menunggu atau Siap Diambil. */
    public boolean isAktif() {
        return MENUNGGU.equals(statusAntrean) || SIAP_DIAMBIL.equals(statusAntrean);
    }

    public void tandaiSiapDiambil(LocalDate batas) {
        if (!MENUNGGU.equals(statusAntrean)) {
            throw new AturanException("Hanya antrean berstatus Menunggu yang dapat menjadi Siap Diambil.");
        }
        statusAntrean = SIAP_DIAMBIL;
        batasAmbil = batas;
    }

    public void tandaiSelesai() {
        if (!isAktif()) {
            throw new AturanException("Antrean sudah tidak aktif.");
        }
        statusAntrean = SELESAI;
    }

    public void batalkan() {
        if (!isAktif()) {
            throw new AturanException("Antrean sudah tidak aktif.");
        }
        statusAntrean = DIBATALKAN;
    }

    public void tandaiKedaluwarsa() {
        if (!SIAP_DIAMBIL.equals(statusAntrean)) {
            throw new AturanException("Hanya antrean Siap Diambil yang dapat kedaluwarsa.");
        }
        statusAntrean = KEDALUWARSA;
    }

    public int getIdAntrean() {
        return idAntrean;
    }

    public void setIdAntrean(int idAntrean) {
        this.idAntrean = idAntrean;
    }

    public int getIdAnggota() {
        return idAnggota;
    }

    public void setIdAnggota(int idAnggota) {
        this.idAnggota = idAnggota;
    }

    public int getIdBuku() {
        return idBuku;
    }

    public void setIdBuku(int idBuku) {
        this.idBuku = idBuku;
    }

    public LocalDateTime getWaktuDaftar() {
        return waktuDaftar;
    }

    public void setWaktuDaftar(LocalDateTime waktuDaftar) {
        this.waktuDaftar = waktuDaftar;
    }

    public int getNomorUrut() {
        return nomorUrut;
    }

    public void setNomorUrut(int nomorUrut) {
        this.nomorUrut = nomorUrut;
    }

    public String getStatusAntrean() {
        return statusAntrean;
    }

    public void setStatusAntrean(String statusAntrean) {
        this.statusAntrean = statusAntrean;
    }

    public LocalDate getBatasAmbil() {
        return batasAmbil;
    }

    public void setBatasAmbil(LocalDate batasAmbil) {
        this.batasAmbil = batasAmbil;
    }

    public String getNamaAnggota() {
        return namaAnggota;
    }

    public void setNamaAnggota(String namaAnggota) {
        this.namaAnggota = namaAnggota;
    }

    public String getNomorIdentitas() {
        return nomorIdentitas;
    }

    public void setNomorIdentitas(String nomorIdentitas) {
        this.nomorIdentitas = nomorIdentitas;
    }

    public String getJudulBuku() {
        return judulBuku;
    }

    public void setJudulBuku(String judulBuku) {
        this.judulBuku = judulBuku;
    }
}
