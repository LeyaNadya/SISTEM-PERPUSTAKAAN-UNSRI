package dao;

import model.Antrean;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel antrean. */
public class AntreanDao extends BaseDao {
    private static final String DASAR = "SELECT q.id_antrean, q.id_anggota, q.id_buku, q.waktu_daftar, q.nomor_urut, "
            + "q.status_antrean, q.batas_ambil, ua.nama_lengkap AS nama_anggota, a.nomor_identitas, b.judul "
            + "FROM antrean q JOIN anggota a ON a.id_anggota = q.id_anggota JOIN users ua ON ua.id_user = a.id_user "
            + "JOIN buku b ON b.id_buku = q.id_buku";

    private static final Pemeta<Antrean> PEMETA = rs -> {
        Antrean q = new Antrean();
        q.setIdAntrean(rs.getInt("id_antrean"));
        q.setIdAnggota(rs.getInt("id_anggota"));
        q.setIdBuku(rs.getInt("id_buku"));
        q.setWaktuDaftar(waktu(rs, "waktu_daftar"));
        q.setNomorUrut(rs.getInt("nomor_urut"));
        q.setStatusAntrean(rs.getString("status_antrean"));
        q.setBatasAmbil(tgl(rs, "batas_ambil"));
        q.setNamaAnggota(rs.getString("nama_anggota"));
        q.setNomorIdentitas(rs.getString("nomor_identitas"));
        q.setJudulBuku(rs.getString("judul"));
        return q;
    };

    public int tambah(Antrean q) {
        return sisip("INSERT INTO antrean (id_anggota, id_buku, waktu_daftar, nomor_urut, status_antrean, batas_ambil) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                q.getIdAnggota(), q.getIdBuku(), q.getWaktuDaftar(), q.getNomorUrut(), q.getStatusAntrean(), q.getBatasAmbil());
    }

    public Antrean cariById(int idAntrean) {
        return satu(DASAR + " WHERE q.id_antrean = ?", PEMETA, idAntrean);
    }

    public List<Antrean> cari(String kata, String status) {
        List<Object> args = new ArrayList<>();
        StringBuilder sql = new StringBuilder(DASAR).append(" WHERE 1 = 1");
        if (kata != null && !kata.isBlank()) {
            sql.append(" AND (ua.nama_lengkap LIKE ? OR b.judul LIKE ? OR a.nomor_identitas LIKE ?)");
            args.add(suka(kata));
            args.add(suka(kata));
            args.add(suka(kata));
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND q.status_antrean = ?");
            args.add(status);
        }
        sql.append(" ORDER BY q.id_buku, q.nomor_urut");
        return daftar(sql.toString(), PEMETA, args.toArray());
    }

    public List<Antrean> byAnggota(int idAnggota) {
        return daftar(DASAR + " WHERE q.id_anggota = ? ORDER BY q.id_antrean DESC", PEMETA, idAnggota);
    }

    public List<Antrean> aktifByBuku(int idBuku) {
        return daftar(DASAR + " WHERE q.id_buku = ? AND q.status_antrean IN ('Menunggu', 'Siap Diambil') "
                + "ORDER BY q.nomor_urut", PEMETA, idBuku);
    }

    public List<Antrean> siapDiambilByBuku(int idBuku) {
        return daftar(DASAR + " WHERE q.id_buku = ? AND q.status_antrean = 'Siap Diambil' ORDER BY q.nomor_urut",
                PEMETA, idBuku);
    }

    public Antrean menungguPertama(int idBuku) {
        return satu(DASAR + " WHERE q.id_buku = ? AND q.status_antrean = 'Menunggu' ORDER BY q.nomor_urut LIMIT 1",
                PEMETA, idBuku);
    }

    public Antrean aktifByAnggotaBuku(int idAnggota, int idBuku) {
        return satu(DASAR + " WHERE q.id_anggota = ? AND q.id_buku = ? AND q.status_antrean IN ('Menunggu', 'Siap Diambil') "
                + "ORDER BY q.nomor_urut LIMIT 1", PEMETA, idAnggota, idBuku);
    }

    public int nomorUrutBerikut(int idBuku) {
        return hitung("SELECT COALESCE(MAX(nomor_urut), 0) + 1 FROM antrean WHERE id_buku = ?", idBuku);
    }

    public int hitungAktifByBuku(int idBuku) {
        return hitung("SELECT COUNT(*) FROM antrean WHERE id_buku = ? AND status_antrean IN ('Menunggu', 'Siap Diambil')",
                idBuku);
    }

    public int hitungAktifByAnggota(int idAnggota) {
        return hitung("SELECT COUNT(*) FROM antrean WHERE id_anggota = ? AND status_antrean IN ('Menunggu', 'Siap Diambil')",
                idAnggota);
    }

    public int hitungByBuku(int idBuku) {
        return hitung("SELECT COUNT(*) FROM antrean WHERE id_buku = ?", idBuku);
    }

    public int hitungByAnggota(int idAnggota) {
        return hitung("SELECT COUNT(*) FROM antrean WHERE id_anggota = ?", idAnggota);
    }

    public void simpanStatus(Antrean q) {
        ubah("UPDATE antrean SET status_antrean = ?, batas_ambil = ? WHERE id_antrean = ?",
                q.getStatusAntrean(), q.getBatasAmbil(), q.getIdAntrean());
    }

    /** Buku yang masih punya antrean aktif atau berstatus Dicadangkan, sebagai bahan pemrosesan antrean. */
    public List<Integer> idBukuPerluProses() {
        return daftar("SELECT id_buku FROM antrean WHERE status_antrean IN ('Menunggu', 'Siap Diambil') "
                + "UNION SELECT id_buku FROM buku WHERE status_buku = 'Dicadangkan'", rs -> rs.getInt(1));
    }
}
