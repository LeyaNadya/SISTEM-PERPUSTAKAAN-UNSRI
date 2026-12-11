package model;

/**
 * Materi 7 (Abstract Class) & Materi 8 (Interface):
 * Kelas abstrak untuk seluruh pengguna sistem (Admin, PetugasSirkulasi, Anggota).
 */
public abstract class Pengguna implements DapatDivalidasi {
    private int idUser;
    private String username;
    private String namaLengkap;
    private String role;
    private String bagianLayanan;
    private boolean statusAktif;
    private String passwordHash;

    /** Method abstrak yang wajib dioverride oleh subkelas (Materi 6 & 7). */
    public abstract String getPeran();

    /** Pemeriksaan dasar yang dipakai subkelas: username dan nama lengkap tidak boleh kosong. */
    protected void validasiDasar() {
        if (username == null || username.isBlank()) {
            throw new AturanException("Username wajib diisi.");
        }
        if (namaLengkap == null || namaLengkap.isBlank()) {
            throw new AturanException("Nama lengkap wajib diisi.");
        }
    }

    @Override
    public void validasi() {
        validasiDasar();
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getBagianLayanan() {
        return bagianLayanan;
    }

    public void setBagianLayanan(String bagianLayanan) {
        this.bagianLayanan = bagianLayanan;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(boolean statusAktif) {
        this.statusAktif = statusAktif;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
