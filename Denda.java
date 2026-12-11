package model;

import java.time.LocalDate;

/** Denda keterlambatan yang melekat pada satu peminjaman. */
public class Denda {
    private int idDenda;
    private int idPinjam;
    private int jumlahHariTerlambat;
    private double tarifHarian;
    private double totalDenda;
    private String statusBayar;
    private LocalDate tanggalBayar;
    private int idPetugasBayar;
    private String namaAnggota;
    private String nomorIdentitas;

    public static final String BELUM_LUNAS = "Belum Lunas";
    public static final String LUNAS = "Lunas";

    public Denda() {
        statusBayar = BELUM_LUNAS;
    }

    /** Jumlah hari terlambat dikalikan tarif harian yang berlaku saat denda dibuat. */
    public double hitungTotal() {
        totalDenda = jumlahHariTerlambat * tarifHarian;
        return totalDenda;
    }

    public boolean isLunas() {
        return LUNAS.equals(statusBayar);
    }

    public void tandaiLunas(LocalDate tanggal, int idPetugas) {
        if (isLunas()) {
            throw new AturanException("Denda ini sudah lunas.");
        }
        statusBayar = LUNAS;
        tanggalBayar = tanggal;
        idPetugasBayar = idPetugas;
    }

    public int getIdDenda() {
        return idDenda;
    }

    public void setIdDenda(int idDenda) {
        this.idDenda = idDenda;
    }

    public int getIdPinjam() {
        return idPinjam;
    }

    public void setIdPinjam(int idPinjam) {
        this.idPinjam = idPinjam;
    }

    public int getJumlahHariTerlambat() {
        return jumlahHariTerlambat;
    }

    public void setJumlahHariTerlambat(int jumlahHariTerlambat) {
        this.jumlahHariTerlambat = jumlahHariTerlambat;
    }

    public double getTarifHarian() {
        return tarifHarian;
    }

    public void setTarifHarian(double tarifHarian) {
        this.tarifHarian = tarifHarian;
    }

    public double getTotalDenda() {
        return totalDenda;
    }

    public void setTotalDenda(double totalDenda) {
        this.totalDenda = totalDenda;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public void setStatusBayar(String statusBayar) {
        this.statusBayar = statusBayar;
    }

    public LocalDate getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(LocalDate tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public int getIdPetugasBayar() {
        return idPetugasBayar;
    }

    public void setIdPetugasBayar(int idPetugasBayar) {
        this.idPetugasBayar = idPetugasBayar;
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
}
