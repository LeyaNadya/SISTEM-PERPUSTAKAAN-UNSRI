package service;

import config.KoneksiDatabase;
import dao.AnggotaDao;
import dao.AntreanDao;
import dao.DendaDao;
import dao.PeminjamanDao;
import dao.UserDao;
import model.Anggota;
import model.AturanException;

import java.util.List;

/** Pendaftaran dan pengelolaan anggota beserta akun loginnya. */
public class AnggotaService {
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final UserDao userDao = new UserDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final AntreanDao antreanDao = new AntreanDao();
    private final DendaDao dendaDao = new DendaDao();

    public List<Anggota> cari(String kata) {
        return anggotaDao.cari(kata);
    }

    public Anggota cariById(int idAnggota) {
        return anggotaDao.cariById(idAnggota);
    }

    /** Mencari anggota dengan nomor identitas, atau dengan ID anggota bila tidak ada yang cocok. */
    public Anggota cariByKata(String kata) {
        if (kata == null || kata.isBlank()) {
            return null;
        }
        Anggota a = anggotaDao.cariByIdentitas(kata.trim());
        if (a == null) {
            int id = config.Format.angkaDari(kata);
            a = id > 0 ? anggotaDao.cariById(id) : null;
        }
        return a;
    }

    private void rapikan(Anggota a) {
        a.setNomorIdentitas(a.getNomorIdentitas() == null ? null : a.getNomorIdentitas().trim());
        a.setNamaLengkap(a.getNamaLengkap() == null ? null : a.getNamaLengkap().trim());
        a.setUsername(a.getNomorIdentitas());
        if (a.getNomorKpm() != null && a.getNomorKpm().isBlank()) {
            a.setNomorKpm(null);
        }
        a.validasi();
    }

    /** Mendaftarkan anggota dan akun loginnya dalam satu transaksi. Username berisi nomor identitas. */
    public int tambah(Anggota a, String sandiAwal) {
        rapikan(a);
        AkunService.periksaSandi(sandiAwal);
        return KoneksiDatabase.dalamTransaksi(() -> {
            if (anggotaDao.identitasAda(a.getNomorIdentitas(), 0) || userDao.usernameAda(a.getUsername(), 0)) {
                throw new AturanException("Nomor identitas " + a.getNomorIdentitas() + " sudah terdaftar.");
            }
            a.setStatusAktif(true);
            a.setPasswordHash(HashSandi.buat(sandiAwal));
            a.setIdUser(userDao.tambah(a));
            a.setIdAnggota(anggotaDao.tambah(a));
            return a.getIdAnggota();
        });
    }

    public void ubah(Anggota a) {
        rapikan(a);
        KoneksiDatabase.dalamTransaksi(() -> {
            if (anggotaDao.identitasAda(a.getNomorIdentitas(), a.getIdAnggota())
                    || userDao.usernameAda(a.getUsername(), a.getIdUser())) {
                throw new AturanException("Nomor identitas " + a.getNomorIdentitas() + " sudah terdaftar.");
            }
            userDao.ubah(a);
            anggotaDao.ubah(a);
            return null;
        });
    }

    public void setAktif(int idAnggota, boolean aktif) {
        Anggota a = anggotaDao.cariById(idAnggota);
        if (a == null) {
            throw new AturanException("Anggota tidak ditemukan.");
        }
        userDao.setAktif(a.getIdUser(), aktif);
    }

    /** Menghapus anggota hanya bila tidak punya pinjaman aktif, antrean aktif, denda Belum Lunas, maupun riwayat. */
    public void hapus(int idAnggota) {
        KoneksiDatabase.dalamTransaksi(() -> {
            Anggota a = anggotaDao.cariById(idAnggota);
            if (a == null) {
                throw new AturanException("Anggota tidak ditemukan.");
            }
            anggotaDao.kunci(idAnggota);
            if (peminjamanDao.hitungAktifByAnggota(idAnggota) > 0) {
                throw new AturanException("Hapus ditolak: anggota masih memiliki pinjaman aktif.");
            }
            if (antreanDao.hitungAktifByAnggota(idAnggota) > 0) {
                throw new AturanException("Hapus ditolak: anggota masih memiliki antrean aktif.");
            }
            if (dendaDao.hitungBelumLunasByAnggota(idAnggota) > 0) {
                throw new AturanException("Hapus ditolak: anggota memiliki denda Belum Lunas.");
            }
            if (peminjamanDao.hitungRiwayatByAnggota(idAnggota) > 0 || antreanDao.hitungByAnggota(idAnggota) > 0) {
                throw new AturanException("Hapus ditolak: anggota sudah memiliki riwayat transaksi. "
                        + "Gunakan Nonaktifkan.");
            }
            anggotaDao.hapus(idAnggota);
            userDao.hapus(a.getIdUser());
            return null;
        });
    }
}
