package model;

/** Pengguna yang mencatat transaksi sirkulasi. */
public class PetugasSirkulasi extends Pengguna {
    public PetugasSirkulasi() {
        setRole("Petugas");
        setBagianLayanan("Sirkulasi");
    }

    @Override
    public String getPeran() {
        return "Petugas";
    }
}
