package ui;

import config.Format;
import config.Waktu;
import service.LaporanService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Pratinjau laporan per rentang tanggal, cetak melalui fasilitas cetak sistem operasi, dan ekspor CSV. */
public class PanelLaporan extends PanelHalaman {
    private final LaporanService layanan = new LaporanService();
    private final JComboBox<String> jenis = Tema.combo(LaporanService.LAPORAN_PEMINJAMAN,
            LaporanService.LAPORAN_PENGEMBALIAN, LaporanService.LAPORAN_DENDA);
    private final Komponen.KolomTeks dari = Tema.kolom("dd/mm/yyyy");
    private final Komponen.KolomTeks sampai = Tema.kolom("dd/mm/yyyy");
    private final JTable tabel = new JTable();
    private final JButton cetak = Tema.tombolUtama("Cetak Laporan");
    private final JButton ekspor = Tema.tombol("Ekspor CSV");
    private LaporanService.HasilLaporan hasil;

    public PanelLaporan() {
        super("Cetak / Ekspor Laporan");
        TabelData.stilTabel(tabel);
        tabel.setModel(new DefaultTableModel());
        dari.setPreferredSize(new java.awt.Dimension(170, 38));
        sampai.setPreferredSize(new java.awt.Dimension(170, 38));
        jenis.setPreferredSize(new java.awt.Dimension(220, 38));

        JButton tampilkan = Tema.tombol("Tampilkan");
        tampilkan.addActionListener(e -> tampilkan());
        JPanel filter = Tema.transparan(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filter.add(kolomBerlabel("Jenis laporan", jenis));
        filter.add(javax.swing.Box.createHorizontalStrut(14));
        filter.add(kolomBerlabel("Dari tanggal", dari));
        filter.add(javax.swing.Box.createHorizontalStrut(14));
        filter.add(kolomBerlabel("Sampai tanggal", sampai));
        filter.add(javax.swing.Box.createHorizontalStrut(14));
        JPanel tb = Tema.transparan(new BorderLayout());
        tb.add(tampilkan, BorderLayout.SOUTH);
        tb.setPreferredSize(new java.awt.Dimension(110, 63));
        filter.add(tb);

        cetak.addActionListener(e -> cetak());
        ekspor.addActionListener(e -> ekspor());
        cetak.setEnabled(false);
        ekspor.setEnabled(false);
        JPanel aksi = Tema.transparan(new FlowLayout(FlowLayout.LEFT, 0, 0));
        aksi.add(cetak);
        aksi.add(javax.swing.Box.createHorizontalStrut(12));
        aksi.add(ekspor);

        JPanel tengah = Tema.transparan(new BorderLayout(0, 18));
        tengah.add(filter, BorderLayout.NORTH);
        tengah.add(Tema.kotak("Pratinjau Laporan", Tema.gulir(tabel)), BorderLayout.CENTER);
        tengah.add(aksi, BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);
    }

    private static JPanel kolomBerlabel(String label, Component c) {
        JPanel p = Tema.transparan(new BorderLayout(0, 5));
        p.add(Tema.labelIsian(label), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void onTampil() {
        if (dari.getText().isEmpty()) {
            LocalDate h = Waktu.hariIni();
            dari.setText(Format.tanggal(h.withDayOfMonth(1)));
            sampai.setText(Format.tanggal(h));
        }
    }

    private void tampilkan() {
        try {
            hasil = layanan.susun((String) jenis.getSelectedItem(), Format.urai(dari.getText(), "Tanggal awal"),
                    Format.urai(sampai.getText(), "Tanggal akhir"));
            DefaultTableModel m = new DefaultTableModel(hasil.kolom.toArray(), 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
            for (Object[] b : hasil.baris) {
                m.addRow(b);
            }
            tabel.setModel(m);
            boolean ada = !hasil.baris.isEmpty();
            cetak.setEnabled(ada);
            ekspor.setEnabled(ada);
            if (!ada) {
                Pesan.info(this, "Tidak ada data pada rentang tanggal tersebut.");
            }
        } catch (RuntimeException e) {
            Pesan.tangani(this, e);
        }
    }

    private String judulLaporan() {
        return "Laporan " + hasil.jenis + " " + Format.tanggal(hasil.dari) + " sampai " + Format.tanggal(hasil.sampai);
    }

    private void cetak() {
        if (hasil == null) {
            return;
        }
        try {
            tabel.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(judulLaporan()), new MessageFormat("Halaman {0}"));
        } catch (java.awt.print.PrinterException e) {
            Pesan.galat(this, "Pencetakan gagal: " + e.getMessage());
        }
    }

    private void ekspor() {
        if (hasil == null) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan_" + hasil.jenis.toLowerCase() + "_"
                + DateTimeFormatter.ofPattern("yyyyMMdd").format(hasil.dari) + "_"
                + DateTimeFormatter.ofPattern("yyyyMMdd").format(hasil.sampai) + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path tujuan = fc.getSelectedFile().toPath();
        if (Files.exists(tujuan) && !Pesan.konfirmasi(this, "Berkas " + tujuan.getFileName() + " sudah ada. Timpa?", "Timpa")) {
            return;
        }
        try {
            Files.writeString(tujuan, "\uFEFF" + LaporanService.keCsv(hasil), StandardCharsets.UTF_8);
            Pesan.info(this, "Laporan diekspor ke " + tujuan);
        } catch (IOException e) {
            Pesan.galat(this, "Ekspor gagal: " + e.getMessage());
        }
    }
}
