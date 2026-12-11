package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Transaksi peminjaman satu buku oleh satu anggota. */
public class Peminjaman {
    private int idPinjam;
    private int idAnggota;
    private int idBuku;
    private int idPetugas;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalJatuhTempo;
    private LocalDate tanggalKembali;
    private boolean susulan;
    private String catatanSusulan;
    private String kondisiBuku;
    private String statusPinjam;
    private String namaAnggota;
    private String nomorIdentitas;
    private String judulBuku;
    private String isbnBuku;
    private String namaPetugas;
    private Denda denda;

    public static final String DIPINJAM = "Dipinjam";
    public static final String TERLAMBAT = "Terlambat";
    public static final String DIKEMBALIKAN = "Dikembalikan";
    public static final String BAIK = "Baik";
    public static final String RUSAK = "Rusak";

    public Peminjaman() {
        statusPinjam = DIPINJAM;
    }

    /** Tanggal pinjam ditambah durasi pinjam. */
    public LocalDate hitungJatuhTempo(ParameterSistem p) {
        return tanggalPinjam.plusDays(p.getDurasiPinjamHari());
    }

    /** Jatuh tempo saat ini ditambah durasi perpanjangan. */
    public LocalDate hitungJatuhTempoBaru(ParameterSistem p) {
        return tanggalJatuhTempo.plusDays(p.getDurasiPerpanjanganHari());
    }

    public boolean isAktif() {
        return tanggalKembali == null;
    }

    public boolean isTerlambat(LocalDate hariIni) {
        return tanggalKembali == null && hariIni.isAfter(tanggalJatuhTempo);
    }

    /** Status yang ditampilkan, dihitung dari tanggal hari itu. */
    public String statusTampil(LocalDate hariIni) {
        if (tanggalKembali != null) {
            return DIKEMBALIKAN;
        }
        return isTerlambat(hariIni) ? TERLAMBAT : DIPINJAM;
    }

    /** Selisih hari antara tanggal kembali dan jatuh tempo, atau nol bila tidak terlambat. */
    public long hitungHariTerlambat() {
        return tanggalKembali == null ? 0 : hitungHariTerlambat(tanggalKembali);
    }

    public long hitungHariTerlambat(LocalDate tanggalAcuan) {
        return Math.max(0, ChronoUnit.DAYS.between(tanggalJatuhTempo, tanggalAcuan));
    }

    /** Jarak hari dari tanggal pinjam ke tanggal tertentu. */
    public long hitungTotalHari(LocalDate sampai) {
        return ChronoUnit.DAYS.between(tanggalPinjam, sampai);
    }

    /**
     * Benar bila tanggal kembali masih kosong, peminjaman belum terlambat, dan jarak tanggal pinjam ke
     * jatuh tempo baru tidak melebihi batas total hari. Antrean aktif diperiksa oleh PerpanjanganService.
     */
    public boolean validasiPerpanjangan(ParameterSistem p, LocalDate hariIni) {
        return tanggalKembali == null && !isTerlambat(hariIni)
                && hitungTotalHari(hitungJatuhTempoBaru(p)) <= p.getBatasTotalHari();
    }

    public void tandaiDikembalikan(LocalDate tanggal, String kondisi) {
        if (tanggal == null) {
            throw new AturanException("Tanggal kembali wajib diisi.");
        }
        if (tanggal.isBefore(tanggalPinjam)) {
            throw new AturanException("Tanggal kembali tidak boleh lebih awal daripada tanggal pinjam.");
        }
        if (!BAIK.equals(kondisi) && !RUSAK.equals(kondisi)) {
            throw new AturanException("Kondisi buku harus Baik atau Rusak.");
        }
        tanggalKembali = tanggal;
        kondisiBuku = kondisi;
        statusPinjam = DIKEMBALIKAN;
    }

    public void perbaruiJatuhTempo(LocalDate baru) {
        tanggalJatuhTempo = baru;
    }

    public int getIdPinjam() {
        return idPinjam;
    }

    public void setIdPinjam(int idPinjam) {
        this.idPinjam = idPinjam;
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

    public int getIdPetugas() {
        return idPetugas;
    }

    public void setIdPetugas(int idPetugas) {
        this.idPetugas = idPetugas;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(LocalDate tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(LocalDate tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public boolean isSusulan() {
        return susulan;
    }

    public void setSusulan(boolean susulan) {
        this.susulan = susulan;
    }

    public String getCatatanSusulan() {
        return catatanSusulan;
    }

    public void setCatatanSusulan(String catatanSusulan) {
        this.catatanSusulan = catatanSusulan;
    }

    public String getKondisiBuku() {
        return kondisiBuku;
    }

    public void setKondisiBuku(String kondisiBuku) {
        this.kondisiBuku = kondisiBuku;
    }

    public String getStatusPinjam() {
        return statusPinjam;
    }

    public void setStatusPinjam(String statusPinjam) {
        this.statusPinjam = statusPinjam;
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

    public String getIsbnBuku() {
        return isbnBuku;
    }

    public void setIsbnBuku(String isbnBuku) {
        this.isbnBuku = isbnBuku;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    public void setNamaPetugas(String namaPetugas) {
        this.namaPetugas = namaPetugas;
    }

    public Denda getDenda() {
        return denda;
    }

    public void setDenda(Denda denda) {
        this.denda = denda;
    }
}
