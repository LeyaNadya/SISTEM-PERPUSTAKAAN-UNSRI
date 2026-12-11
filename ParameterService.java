package service;

import config.KoneksiDatabase;
import dao.ParameterDao;
import model.ParameterSistem;

import java.time.LocalDateTime;
import java.util.List;

/** Pengaturan parameter aturan peminjaman dan tarif denda oleh Admin. */
public class ParameterService {
    private final ParameterDao parameterDao = new ParameterDao();

    /** Versi parameter yang berlaku. Bila belum ada, dipakai nilai bawaan. */
    public ParameterSistem aktif() {
        ParameterSistem p = parameterDao.aktif();
        return p != null ? p : ParameterSistem.bawaan();
    }

    public List<ParameterSistem> riwayat() {
        return parameterDao.riwayat();
    }

    /** Menyimpan perubahan sebagai versi baru yang berlaku untuk transaksi berikutnya. */
    public ParameterSistem simpan(ParameterSistem baru, int idAdmin) {
        baru.validasi();
        return KoneksiDatabase.dalamTransaksi(() -> {
            parameterDao.nonaktifkanSemua();
            baru.setIdUser(idAdmin);
            baru.setTanggalBerlaku(LocalDateTime.now());
            baru.setStatusAktif(true);
            baru.setIdParameter(parameterDao.tambah(baru));
            return baru;
        });
    }
}
