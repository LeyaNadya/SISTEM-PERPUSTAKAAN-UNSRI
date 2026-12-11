package model;

import java.time.LocalDate;

/** Catatan satu kali perpanjangan masa pinjam. */
public class Perpanjangan {
    private int idPerpanjangan;
    private int idPinjam;
    private int idPetugas;
    private LocalDate tanggalPerpanjangan;
    private LocalDate jatuhTempoBaru;
    private String namaPetugas;

    public int getIdPerpanjangan() {
        return idPerpanjangan;
    }

    public void setIdPerpanjangan(int idPerpanjangan) {
        this.idPerpanjangan = idPerpanjangan;
    }

    public int getIdPinjam() {
        return idPinjam;
    }

    public void setIdPinjam(int idPinjam) {
        this.idPinjam = idPinjam;
    }

    public int getIdPetugas() {
        return idPetugas;
    }

    public void setIdPetugas(int idPetugas) {
        this.idPetugas = idPetugas;
    }

    public LocalDate getTanggalPerpanjangan() {
        return tanggalPerpanjangan;
    }

    public void setTanggalPerpanjangan(LocalDate tanggalPerpanjangan) {
        this.tanggalPerpanjangan = tanggalPerpanjangan;
    }

    public LocalDate getJatuhTempoBaru() {
        return jatuhTempoBaru;
    }

    public void setJatuhTempoBaru(LocalDate jatuhTempoBaru) {
        this.jatuhTempoBaru = jatuhTempoBaru;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    public void setNamaPetugas(String namaPetugas) {
        this.namaPetugas = namaPetugas;
    }
}
