package service;

import config.KoneksiDatabase;
import dao.AntreanDao;
import dao.BukuDao;
import dao.PeminjamanDao;
import model.AturanException;
import model.Buku;

import java.util.List;

/** Pengelolaan data buku dan pencarian katalog. */
public class BukuService {
    private final BukuDao bukuDao = new BukuDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final AntreanDao antreanDao = new AntreanDao();

    public List<Buku> cari(String kata, String status, String kategori) {
        return bukuDao.cari(kata, status, kategori, 0, 0);
    }

    public List<Buku> cari(String kata, String status, String kategori, int limit, int offset) {
        return bukuDao.cari(kata, status, kategori, limit, offset);
    }

    public int hitung(String kata, String status, String kategori) {
        return bukuDao.hitungCari(kata, status, kategori);
    }

    public List<String> kategori() {
        return bukuDao.semuaKategori();
    }

    public Buku cariById(int idBuku) {
        return bukuDao.cariById(idBuku);
    }

    /**
     * Mencari satu buku dari isian petugas. Menerima ID buku (boleh berawalan seperti "ID 12" atau "B012"),
     * ISBN, atau judul yang hanya cocok dengan satu buku. Mengembalikan null bila tidak ada yang cocok.
     */
    public Buku cariByKode(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        String t = teks.trim();
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?i)^(?:id|bk|b)?[\\s#:.\\-]*(\\d{1,9})$").matcher(t);
        if (m.matches()) {
            Buku b = bukuDao.cariById(Integer.parseInt(m.group(1)));
            if (b != null) {
                return b;
            }
        }
        String isbn = t.replaceAll("[\\s-]", "");
        if (isbn.matches("\\d{10,13}|\\d{9}[0-9Xx]")) {
            Buku b = bukuDao.cariByIsbn(isbn);
            if (b != null) {
                return b;
            }
        }
        List<Buku> cocok = bukuDao.cari(t, null, null, 2, 0);
        return cocok.size() == 1 ? cocok.get(0) : null;
    }

    /** Menambah satu atau beberapa eksemplar. Setiap eksemplar memperoleh ID buku sendiri. */
    public int tambah(Buku buku, int jumlahEksemplar) {
        if (jumlahEksemplar < 1 || jumlahEksemplar > 100) {
            throw new AturanException("Jumlah eksemplar harus antara 1 dan 100.");
        }
        buku.validasi();
        buku.setStatusBuku(Buku.TERSEDIA);
        return KoneksiDatabase.dalamTransaksi(() -> {
            for (int i = 0; i < jumlahEksemplar; i++) {
                bukuDao.tambah(buku);
            }
            return jumlahEksemplar;
        });
    }

    /** Mengubah data buku. Status hanya dapat diganti manual antara Tersedia dan Rusak. */
    public void ubah(Buku buku, String statusBaru) {
        buku.validasi();
        KoneksiDatabase.dalamTransaksi(() -> {
            Buku lama = bukuDao.kunci(buku.getIdBuku());
            if (lama == null) {
                throw new AturanException("Buku tidak ditemukan.");
            }
            if (statusBaru != null && !statusBaru.equals(lama.getStatusBuku())) {
                if (!lama.statusBolehDiubahManual()) {
                    throw new AturanException("Status " + lama.getStatusBuku()
                            + " hanya berubah melalui transaksi, bukan manual.");
                }
                if (!Buku.TERSEDIA.equals(statusBaru) && !Buku.RUSAK.equals(statusBaru)) {
                    throw new AturanException("Status yang dapat dipilih manual hanya Tersedia atau Rusak.");
                }
                bukuDao.ubahStatus(lama.getIdBuku(), statusBaru);
            }
            bukuDao.ubah(buku);
            return null;
        });
    }

    public void hapus(int idBuku) {
        KoneksiDatabase.dalamTransaksi(() -> {
            Buku b = bukuDao.kunci(idBuku);
            if (b == null) {
                throw new AturanException("Buku tidak ditemukan.");
            }
            if (b.isDipinjam() || b.isDicadangkan()) {
                throw new AturanException("Buku berstatus " + b.getStatusBuku() + " tidak dapat dihapus.");
            }
            if (peminjamanDao.hitungByBuku(idBuku) > 0 || antreanDao.hitungByBuku(idBuku) > 0) {
                throw new AturanException("Buku memiliki riwayat transaksi sehingga tidak dapat dihapus.");
            }
            bukuDao.hapus(idBuku);
            return null;
        });
    }
}
