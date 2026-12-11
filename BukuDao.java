package dao;

import model.Buku;

import java.util.ArrayList;
import java.util.List;

/** Akses tabel buku. */
public class BukuDao extends BaseDao {
    private static final String DASAR = "SELECT b.id_buku, b.judul, b.penulis, b.penerbit, b.tahun_terbit, b.isbn, "
            + "b.kategori, b.status_buku, (SELECT COUNT(*) FROM antrean q WHERE q.id_buku = b.id_buku "
            + "AND q.status_antrean IN ('Menunggu', 'Siap Diambil')) AS jumlah_antrean FROM buku b";

    private static final Pemeta<Buku> PEMETA = rs -> {
        Buku b = new Buku();
        b.setIdBuku(rs.getInt("id_buku"));
        b.setJudul(rs.getString("judul"));
        b.setPenulis(rs.getString("penulis"));
        b.setPenerbit(rs.getString("penerbit"));
        int tahun = rs.getInt("tahun_terbit");
        b.setTahunTerbit(rs.wasNull() ? null : tahun);
        b.setIsbn(rs.getString("isbn"));
        b.setKategori(rs.getString("kategori"));
        b.setStatusBuku(rs.getString("status_buku"));
        b.setJumlahAntrean(rs.getInt("jumlah_antrean"));
        return b;
    };

    private String kondisi(String kata, String status, String kategori, List<Object> args) {
        StringBuilder w = new StringBuilder(" WHERE 1 = 1");
        if (kata != null && !kata.isBlank()) {
            w.append(" AND (b.judul LIKE ? OR b.penulis LIKE ? OR b.isbn LIKE ? OR b.kategori LIKE ? OR b.id_buku = ?)");
            for (int i = 0; i < 4; i++) {
                args.add(suka(kata));
            }
            args.add(kata.trim().matches("\\d{1,9}") ? Integer.valueOf(kata.trim()) : Integer.valueOf(-1));
        }
        if (status != null && !status.isBlank()) {
            w.append(" AND b.status_buku = ?");
            args.add(status);
        }
        if (kategori != null && !kategori.isBlank()) {
            w.append(" AND b.kategori = ?");
            args.add(kategori);
        }
        return w.toString();
    }

    /** Mencari buku. limit nol atau negatif berarti tanpa batas. */
    public List<Buku> cari(String kata, String status, String kategori, int limit, int offset) {
        List<Object> args = new ArrayList<>();
        String sql = DASAR + kondisi(kata, status, kategori, args) + " ORDER BY b.id_buku";
        if (limit > 0) {
            sql += " LIMIT ? OFFSET ?";
            args.add(limit);
            args.add(offset);
        }
        return daftar(sql, PEMETA, args.toArray());
    }

    public int hitungCari(String kata, String status, String kategori) {
        List<Object> args = new ArrayList<>();
        return hitung("SELECT COUNT(*) FROM buku b" + kondisi(kata, status, kategori, args), args.toArray());
    }

    public Buku cariById(int idBuku) {
        return satu(DASAR + " WHERE b.id_buku = ?", PEMETA, idBuku);
    }

    /**
     * Mencari eksemplar berdasarkan ISBN (tanda hubung dan spasi diabaikan). Eksemplar yang Tersedia
     * didahulukan, lalu yang Dicadangkan, kemudian ID terkecil.
     */
    public Buku cariByIsbn(String isbn) {
        return satu(DASAR + " WHERE REPLACE(REPLACE(b.isbn, '-', ''), ' ', '') = ? ORDER BY "
                + "CASE b.status_buku WHEN 'Tersedia' THEN 0 WHEN 'Dicadangkan' THEN 1 ELSE 2 END, b.id_buku LIMIT 1",
                PEMETA, isbn);
    }

    /** Mengunci baris buku selama transaksi berjalan. */
    public Buku kunci(int idBuku) {
        satu("SELECT id_buku FROM buku WHERE id_buku = ? FOR UPDATE", rs -> rs.getInt(1), idBuku);
        return cariById(idBuku);
    }

    public List<String> semuaKategori() {
        return daftar("SELECT DISTINCT kategori FROM buku ORDER BY kategori", rs -> rs.getString(1));
    }

    /** Buku berstatus Dipinjam yang belum dipinjam maupun diantre oleh anggota tersebut. */
    public List<Buku> dipinjamUntukAntrean(int idAnggota) {
        return daftar(DASAR + " WHERE b.status_buku = 'Dipinjam'"
                        + " AND NOT EXISTS (SELECT 1 FROM peminjaman p WHERE p.id_buku = b.id_buku "
                        + "AND p.id_anggota = ? AND p.tanggal_kembali IS NULL)"
                        + " AND NOT EXISTS (SELECT 1 FROM antrean q WHERE q.id_buku = b.id_buku "
                        + "AND q.id_anggota = ? AND q.status_antrean IN ('Menunggu', 'Siap Diambil'))"
                        + " ORDER BY b.judul, b.id_buku",
                PEMETA, idAnggota, idAnggota);
    }

    public int tambah(Buku b) {
        return sisip("INSERT INTO buku (judul, penulis, penerbit, tahun_terbit, isbn, kategori, status_buku) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                b.getJudul(), b.getPenulis(), b.getPenerbit(), b.getTahunTerbit(), b.getIsbn(), b.getKategori(), b.getStatusBuku());
    }

    public void ubah(Buku b) {
        ubah("UPDATE buku SET judul = ?, penulis = ?, penerbit = ?, tahun_terbit = ?, isbn = ?, kategori = ? "
                        + "WHERE id_buku = ?",
                b.getJudul(), b.getPenulis(), b.getPenerbit(), b.getTahunTerbit(), b.getIsbn(), b.getKategori(), b.getIdBuku());
    }

    public void ubahStatus(int idBuku, String status) {
        ubah("UPDATE buku SET status_buku = ? WHERE id_buku = ?", status, idBuku);
    }

    public void hapus(int idBuku) {
        ubah("DELETE FROM buku WHERE id_buku = ?", idBuku);
    }
}
