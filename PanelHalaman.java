package ui;

import config.Format;
import model.Peminjaman;

import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.List;

/** Dasar setiap layar: judul di atas dan isi di tengah. onTampil dipanggil setiap layar dibuka. */
public abstract class PanelHalaman extends JPanel {

    protected PanelHalaman(String judul) {
        super(new BorderLayout(0, 20));
        setBackground(Tema.LATAR);
        setBorder(Tema.kosong(30, 36, 30, 36));
        if (judul != null) {
            add(Tema.judulHalaman(judul), BorderLayout.NORTH);
        }
    }

    /** Memuat ulang data layar. */
    public void onTampil() {
    }

    /** Label kecil di atas satu isian. */
    protected static JPanel isianBerlabel(String label, JComponent isian) {
        JPanel p = Tema.putih(new BorderLayout(0, 5));
        p.add(Tema.labelIsian(label), BorderLayout.NORTH);
        p.add(isian, BorderLayout.CENTER);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 70));
        return p;
    }

    /** Bila hasil pencarian berisi beberapa peminjaman, petugas memilih salah satu. Null bila dibatalkan. */
    protected Peminjaman pilihPeminjaman(List<Peminjaman> daftar) {
        if (daftar.size() == 1) {
            return daftar.get(0);
        }
        String[] opsi = daftar.stream().map(p -> Format.kodePinjam(p.getIdPinjam()) + "  " + p.getJudulBuku()
                + "  (jatuh tempo " + Format.tanggal(p.getTanggalJatuhTempo()) + ")").toArray(String[]::new);
        Object dipilih = JOptionPane.showInputDialog(this, "Anggota memiliki " + daftar.size()
                + " peminjaman aktif. Pilih satu.", "Pilih peminjaman", JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[0]);
        if (dipilih == null) {
            return null;
        }
        for (int i = 0; i < opsi.length; i++) {
            if (opsi[i].equals(dipilih)) {
                return daftar.get(i);
            }
        }
        return null;
    }
}
