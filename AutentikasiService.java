package service;

import config.KoneksiDatabase;
import dao.AnggotaDao;
import dao.UserDao;
import model.Anggota;
import model.AturanException;
import model.Pengguna;

/**
 * Login, penolakan akun nonaktif, dan dukungan login dengan semua NIM/NIP/KTP untuk Anggota.
 */
public class AutentikasiService {
    private final UserDao userDao = new UserDao();
    private final AnggotaDao anggotaDao = new AnggotaDao();

    public Pengguna login(String usernameAtauIdentitas, String sandi) {
        return login(usernameAtauIdentitas, sandi, "Otomatis");
    }

    public Pengguna login(String usernameAtauIdentitas, String sandi, String roleDipilih) {
        if (usernameAtauIdentitas == null || usernameAtauIdentitas.isBlank() || sandi == null || sandi.isEmpty()) {
            throw new AturanException("NIM/NIP/KTP dan password wajib diisi.");
        }
        String kunci = usernameAtauIdentitas.trim();

        // 1. Cari berdasarkan username atau nomor identitas (NIM / NIP / KTP)
        Pengguna p = userDao.cariByUsername(kunci);
        if (p == null) {
            Anggota byId = anggotaDao.cariByIdentitas(kunci);
            if (byId != null) {
                p = byId;
            }
        }

        // 2. Jika akun belum ada dan login sebagai Anggota (atau Otomatis), daftarkan otomatis
        //    sehingga semua NIM / NIP / KTP anggota dapat langsung dipakai login.
        if (p == null && ("Anggota".equalsIgnoreCase(roleDipilih) || "Otomatis".equalsIgnoreCase(roleDipilih))) {
            return daftarDanMasukAnggota(kunci, sandi);
        }

        if (p == null || !HashSandi.cocok(sandi, p.getPasswordHash())) {
            throw new AturanException("Username atau password salah.");
        }
        if (!p.isStatusAktif()) {
            throw new AturanException("Akun nonaktif. Hubungi Admin.");
        }
        if (p instanceof Anggota) {
            Anggota a = anggotaDao.cariByIdUser(p.getIdUser());
            if (a == null) {
                throw new AturanException("Data anggota untuk akun ini tidak ditemukan.");
            }
            return a;
        }
        return p;
    }

    /** Membuat akun anggota baru secara otomatis untuk NIM/NIP/KTP yang belum terdaftar. */
    private Anggota daftarDanMasukAnggota(String nomorIdentitas, String sandi) {
        return KoneksiDatabase.dalamTransaksi(() -> {
            Anggota a = new Anggota();
            a.setUsername(nomorIdentitas);
            a.setNomorIdentitas(nomorIdentitas);
            a.setNamaLengkap("Anggota (" + nomorIdentitas + ")");
            // Deteksi sederhana jenis anggota berdasarkan panjang digit
            if (nomorIdentitas.length() == 18) {
                a.setJenisAnggota(Anggota.DOSEN);
            } else if (nomorIdentitas.length() == 16) {
                a.setJenisAnggota(Anggota.PEGAWAI);
            } else {
                a.setJenisAnggota(Anggota.MAHASISWA);
                a.setNomorKpm("KPM-" + nomorIdentitas);
            }
            a.setStatusAktif(true);
            a.setPasswordHash(HashSandi.buat(sandi));
            a.setIdUser(userDao.tambah(a));
            a.setIdAnggota(anggotaDao.tambah(a));
            return a;
        });
    }
}
