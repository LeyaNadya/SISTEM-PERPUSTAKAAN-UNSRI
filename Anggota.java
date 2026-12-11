package model;

/** Anggota perpustakaan (mahasiswa, dosen, atau pegawai) beserta akun loginnya. */
public class Anggota extends Pengguna {
    private int idAnggota;
    private String nomorIdentitas;
    private String jenisAnggota;
    private String nomorKpm;
    private String alamat;
    private String telepon;

    public static final String MAHASISWA = "Mahasiswa";
    public static final String DOSEN = "Dosen";
    public static final String PEGAWAI = "Pegawai";

    public Anggota() {
        setRole("Anggota");
    }

    @Override
    public String getPeran() {
        return "Anggota";
    }

    @Override
    public void validasi() {
        validasiDasar();
        if (nomorIdentitas == null || nomorIdentitas.isBlank()) {
            throw new AturanException("Nomor identitas wajib diisi.");
        }
        if (!MAHASISWA.equals(jenisAnggota) && !DOSEN.equals(jenisAnggota) && !PEGAWAI.equals(jenisAnggota)) {
            throw new AturanException("Jenis anggota harus Mahasiswa, Dosen, atau Pegawai.");
        }
        boolean kpmKosong = nomorKpm == null || nomorKpm.isBlank();
        if (MAHASISWA.equals(jenisAnggota) && kpmKosong) {
            throw new AturanException("Nomor KPM wajib diisi untuk Mahasiswa.");
        }
        if (!MAHASISWA.equals(jenisAnggota)) {
            nomorKpm = null;
        }
    }

    public String statusKpm() {
        return nomorKpm == null || nomorKpm.isBlank() ? "Tidak berlaku" : "KPM terverifikasi";
    }

    public int getIdAnggota() {
        return idAnggota;
    }

    public void setIdAnggota(int idAnggota) {
        this.idAnggota = idAnggota;
    }

    public String getNomorIdentitas() {
        return nomorIdentitas;
    }

    public void setNomorIdentitas(String nomorIdentitas) {
        this.nomorIdentitas = nomorIdentitas;
    }

    public String getJenisAnggota() {
        return jenisAnggota;
    }

    public void setJenisAnggota(String jenisAnggota) {
        this.jenisAnggota = jenisAnggota;
    }

    public String getNomorKpm() {
        return nomorKpm;
    }

    public void setNomorKpm(String nomorKpm) {
        this.nomorKpm = nomorKpm;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getTelepon() {
        return telepon;
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }
}
