package service;

import config.KoneksiDatabase;
import config.Waktu;
import dao.AnggotaDao;
import dao.DendaDao;
import model.Anggota;
import model.AturanException;
import model.Denda;
import model.ParameterSistem;
import model.Peminjaman;

import java.time.LocalDate;
import java.util.List;

/** Pembuatan denda otomatis dan pencatatan pelunasan. */
public class DendaService {
    private final DendaDao dendaDao = new DendaDao();
    private final AnggotaDao anggotaDao = new AnggotaDao();

    /** Hasil pencarian denda beserta ringkasan anggota pemiliknya. */
    public static class HasilCari {
        public List<Denda> daftar;
        public String namaAnggota;
        public double totalBelumLunas;
    }

    /**
     * Membuat denda dari peminjaman yang sudah ditandai kembali. Tarif disalin dari parameter agar
     * perubahan parameter tidak mengubah denda yang sudah terbit.
     */
    public Denda buatDenda(Peminjaman p, LocalDate tanggalKembali, ParameterSistem param, boolean langsungLunas,
                           int idPetugas) {
        long hari = p.hitungHariTerlambat(tanggalKembali);
        if (hari < 1) {
            return null;
        }
        Denda d = new Denda();
        d.setIdPinjam(p.getIdPinjam());
        d.setJumlahHariTerlambat((int) hari);
        d.setTarifHarian(param.getTarifDendaHarian());
        d.hitungTotal();
        d.setNamaAnggota(p.getNamaAnggota());
        d.setNomorIdentitas(p.getNomorIdentitas());
        if (langsungLunas) {
            d.tandaiLunas(Waktu.hariIni(), idPetugas);
        }
        d.setIdDenda(dendaDao.tambah(d));
        return d;
    }

    public HasilCari cari(String kata) {
        if (kata == null || kata.isBlank()) {
            throw new AturanException("Masukkan nomor identitas anggota atau ID pinjam.");
        }
        HasilCari h = new HasilCari();
        h.daftar = dendaDao.cariByKata(kata);
        Anggota a = anggotaDao.cariByIdentitas(kata.trim());
        if (a != null) {
            h.namaAnggota = a.getNamaLengkap();
            h.totalBelumLunas = dendaDao.totalBelumLunasByAnggota(a.getIdAnggota());
        } else if (!h.daftar.isEmpty()) {
            Anggota pemilik = anggotaDao.cariByIdentitas(h.daftar.get(0).getNomorIdentitas());
            h.namaAnggota = h.daftar.get(0).getNamaAnggota();
            h.totalBelumLunas = pemilik == null ? 0 : dendaDao.totalBelumLunasByAnggota(pemilik.getIdAnggota());
        }
        return h;
    }

    public void catatLunas(int idDenda, int idPetugas) {
        KoneksiDatabase.dalamTransaksi(() -> {
            Denda d = dendaDao.cariById(idDenda);
            if (d == null) {
                throw new AturanException("Denda tidak ditemukan.");
            }
            d.tandaiLunas(Waktu.hariIni(), idPetugas);
            dendaDao.simpanPelunasan(d);
            return null;
        });
    }

    public double totalBelumLunas(int idAnggota) {
        return dendaDao.totalBelumLunasByAnggota(idAnggota);
    }
}
