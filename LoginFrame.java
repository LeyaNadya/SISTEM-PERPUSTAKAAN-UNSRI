package ui;

import config.DataException;
import model.Admin;
import model.AturanException;
import model.Pengguna;
import model.PetugasSirkulasi;
import service.AutentikasiService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.net.URL;

/** Layar login UPT Perpustakaan UNSRI Kampus Palembang sesuai palet biru #8B8BFF. */
public class LoginFrame extends JFrame {
    private final AutentikasiService auth = new AutentikasiService();
    private final Komponen.KolomTeks username = Tema.kolom("Masukkan NIM / NIP / KTP / Username");
    private final Komponen.KolomSandi sandi = Tema.kolomSandi("Password");
    private final JComboBox<String> pilihanRole = Tema.combo("Otomatis", "Anggota", "Petugas", "Admin");
    private final JLabel pesan = new JLabel(" ");

    public LoginFrame() {
        super("UPT Perpustakaan UNSRI - Sistem Informasi Peminjaman Buku");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setBackground(new java.awt.Color(0xD3D3FF));

        JPanel kotak = new JPanel();
        kotak.setLayout(new BoxLayout(kotak, BoxLayout.Y_AXIS));
        kotak.setBackground(new java.awt.Color(0xE6E6FF));
        kotak.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.PALET_UNGU, 2),
                Tema.kosong(34, 46, 36, 46)));

        JLabel logo = new JLabel(muatLogo());
        logo.setAlignmentX(CENTER_ALIGNMENT);
        kotak.add(logo);
        kotak.add(Box.createVerticalStrut(12));

        JLabel judul = new JLabel("UPT PERPUSTAKAAN KAMPUS PALEMBANG");
        judul.setFont(Tema.FONT_SUB.deriveFont(16f));
        judul.setForeground(Tema.TEKS);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        kotak.add(judul);
        kotak.add(Box.createVerticalStrut(24));

        kotak.add(rata(kiri(Tema.labelIsian("NIM / NIP / KTP"))));
        kotak.add(Box.createVerticalStrut(5));
        kotak.add(rata(username));
        kotak.add(Box.createVerticalStrut(14));

        kotak.add(rata(kiri(Tema.labelIsian("PASSWORD"))));
        kotak.add(Box.createVerticalStrut(5));
        kotak.add(rata(sandi));
        kotak.add(Box.createVerticalStrut(14));

        kotak.add(rata(kiri(Tema.labelIsian("ROLE"))));
        kotak.add(Box.createVerticalStrut(5));
        pilihanRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        kotak.add(rata(pilihanRole));
        kotak.add(Box.createVerticalStrut(22));

        JButton masuk = Tema.tombolUtama("MASUK");
        masuk.setPreferredSize(new Dimension(300, 44));
        masuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        masuk.addActionListener(e -> masuk());
        kotak.add(rata(masuk));
        kotak.add(Box.createVerticalStrut(12));

        pesan.setFont(Tema.FONT_TEBAL);
        pesan.setForeground(Tema.PALET_PINK);
        pesan.setAlignmentX(CENTER_ALIGNMENT);
        kotak.add(pesan);

        kotak.setPreferredSize(new Dimension(470, kotak.getPreferredSize().height));
        tengah.add(kotak);

        add(tengah, BorderLayout.CENTER);
        add(Tema.buatFooter(), BorderLayout.SOUTH);
        getRootPane().setDefaultButton(masuk);

        setSize(1000, 720);
        setMinimumSize(new Dimension(620, 680));
        setLocationRelativeTo(null);
        URL u = LoginFrame.class.getResource("/logo.png");
        if (u != null) {
            setIconImage(new ImageIcon(u).getImage());
        }
    }

    private static <C extends java.awt.Component> C rata(C c) {
        ((javax.swing.JComponent) c).setAlignmentX(CENTER_ALIGNMENT);
        return c;
    }

    private static JPanel kiri(JLabel l) {
        l.setFont(Tema.FONT_TEBAL);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(l, BorderLayout.WEST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        return p;
    }

    private static ImageIcon muatLogo() {
        URL u = LoginFrame.class.getResource("/logo.png");
        ImageIcon ikon = Tema.skalaHalus(u, 104, 88);
        return ikon != null ? ikon : new ImageIcon();
    }

    private void masuk() {
        pesan.setText(" ");
        try {
            String roleDipilih = (String) pilihanRole.getSelectedItem();
            Pengguna p = auth.login(username.getText(), new String(sandi.getPassword()), roleDipilih);
            if (!"Otomatis".equals(roleDipilih) && !p.getPeran().equalsIgnoreCase(roleDipilih)) {
                throw new AturanException("Akun ini terdaftar sebagai " + p.getPeran() + ", bukan " + roleDipilih + ".");
            }
            JFrame utama;
            if (p instanceof Admin) {
                utama = new AdminFrame(p);
            } else if (p instanceof PetugasSirkulasi) {
                utama = new PetugasFrame(p);
            } else {
                utama = new AnggotaFrame((model.Anggota) p);
            }
            utama.setLocationRelativeTo(null);
            utama.setVisible(true);
            dispose();
        } catch (AturanException e) {
            pesan.setText(e.getMessage());
            sandi.setText("");
            sandi.requestFocusInWindow();
        } catch (DataException e) {
            Pesan.galat(this, e.getMessage());
        }
    }
}
