package model;

/**
 * Materi 2 (Object & Class), Materi 8 (Interface), & Materi 9 (Static & Final):
 * Satu eksemplar fisik buku dengan satu ID buku.
 */
public class Buku implements DapatDivalidasi {
    private int idBuku;
    private String judul;
    private String penulis;
    private String penerbit;
    private Integer tahunTerbit;
    private String isbn;
    private String kategori;
    private String statusBuku;
    private int jumlahAntrean;

    public static final String TERSEDIA = "Tersedia";
    public static final String DIPINJAM = "Dipinjam";
    public static final String DICADANGKAN = "Dicadangkan";
    public static final String RUSAK = "Rusak";

    public Buku() {
        statusBuku = TERSEDIA;
    }

    public boolean isTersedia() {
        return TERSEDIA.equals(statusBuku);
    }

    public boolean isDipinjam() {
        return DIPINJAM.equals(statusBuku);
    }

    public boolean isDicadangkan() {
        return DICADANGKAN.equals(statusBuku);
    }

    public boolean isRusak() {
        return RUSAK.equals(statusBuku);
    }

    /** Status yang boleh diubah manual hanya Tersedia dan Rusak. */
    public boolean statusBolehDiubahManual() {
        return isTersedia() || isRusak();
    }

    @Override
    public void validasi() {
        if (judul == null || judul.isBlank()) {
            throw new AturanException("Judul wajib diisi.");
        }
        if (penulis == null || penulis.isBlank()) {
            throw new AturanException("Penulis wajib diisi.");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new AturanException("ISBN wajib diisi.");
        }
        if (kategori == null || kategori.isBlank()) {
            throw new AturanException("Kategori wajib diisi.");
        }
        if (tahunTerbit != null && (tahunTerbit < 1000 || tahunTerbit > 9999)) {
            throw new AturanException("Tahun terbit harus empat digit.");
        }
    }

    public int getIdBuku() {
        return idBuku;
    }

    public void setIdBuku(int idBuku) {
        this.idBuku = idBuku;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    public Integer getTahunTerbit() {
        return tahunTerbit;
    }

    public void setTahunTerbit(Integer tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getStatusBuku() {
        return statusBuku;
    }

    public void setStatusBuku(String statusBuku) {
        this.statusBuku = statusBuku;
    }

    public int getJumlahAntrean() {
        return jumlahAntrean;
    }

    public void setJumlahAntrean(int jumlahAntrean) {
        this.jumlahAntrean = jumlahAntrean;
    }
}
