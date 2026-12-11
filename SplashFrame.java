package ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.net.URL;

/**
 * Layar pembuka (animasi sederhana) sebelum masuk ke halaman Login UPT Perpustakaan UNSRI.
 * Menggunakan javax.swing.Timer sederhana sesuai materi PBO agar mudah dipelajari pemula.
 */
public class SplashFrame extends JFrame {
    private int nilaiProgres = 0;
    private int langkah = 0;
    private final JProgressBar progres = new JProgressBar(0, 100);
    private final JLabel status = new JLabel("Memuat sistem perpustakaan...");
    private final Timer timer;

    public SplashFrame() {
        super("UPT Perpustakaan UNSRI - Selamat Datang");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel tengah = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xD3D3FF));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Lingkaran dekorasi halus yang bergerak pelan
                int geser = (int) (Math.sin(langkah * 0.08) * 10);
                g2.setColor(new Color(139, 139, 255, 45));
                g2.fillOval(getWidth() / 2 - 220, 40 + geser, 180, 180);
                g2.fillOval(getWidth() / 2 + 70, 260 - geser, 150, 150);
                g2.dispose();
            }
        };
        tengah.setBorder(Tema.kosong(48, 48, 48, 48));

        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(new Color(0xE6E6FF));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.PALET_UNGU, 2),
                Tema.kosong(36, 48, 36, 48)));

        URL urlLogo = SplashFrame.class.getResource("/logo.png");
        ImageIcon ikonLogo = Tema.skalaHalus(urlLogo, 118, 100);
        JLabel logo = new JLabel(ikonLogo != null ? ikonLogo : new ImageIcon());
        logo.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(logo);
        kartu.add(Box.createVerticalStrut(16));

        JLabel judul = new JLabel("UPT PERPUSTAKAAN UNIVERSITAS SRIWIJAYA");
        judul.setFont(Tema.FONT_SUB.deriveFont(18f));
        judul.setForeground(Tema.TEKS);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(6));

        JLabel sub = new JLabel("Sistem Informasi Peminjaman Buku - Kampus Palembang");
        sub.setFont(Tema.FONT);
        sub.setForeground(Tema.TEKS_REDUP);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(24));

        progres.setStringPainted(true);
        progres.setFont(Tema.FONT_KECIL.deriveFont(java.awt.Font.BOLD));
        progres.setForeground(Tema.PALET_UNGU);
        progres.setBackground(Color.WHITE);
        progres.setPreferredSize(new Dimension(380, 24));
        progres.setMaximumSize(new Dimension(380, 24));
        progres.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(progres);
        kartu.add(Box.createVerticalStrut(10));

        status.setFont(Tema.FONT_KECIL);
        status.setForeground(Tema.TEKS_REDUP);
        status.setAlignmentX(CENTER_ALIGNMENT);
        kartu.add(status);
        kartu.add(Box.createVerticalStrut(20));

        JButton masuk = Tema.tombolUtama("Masuk ke Halaman Login");
        masuk.setPreferredSize(new Dimension(240, 42));
        masuk.setMaximumSize(new Dimension(240, 42));
        masuk.setAlignmentX(CENTER_ALIGNMENT);
        masuk.addActionListener(e -> bukaLogin());
        kartu.add(masuk);

        JPanel pembungkus = new JPanel(new java.awt.GridBagLayout());
        pembungkus.setOpaque(false);
        pembungkus.add(kartu);
        tengah.add(pembungkus, BorderLayout.CENTER);

        add(tengah, BorderLayout.CENTER);
        add(Tema.buatFooter(), BorderLayout.SOUTH);

        // Animasi sederhana menggunakan Swing Timer setiap 35 ms
        timer = new Timer(35, e -> {
            langkah++;
            if (nilaiProgres < 100) {
                nilaiProgres += 2;
                progres.setValue(nilaiProgres);
                if (nilaiProgres == 40) {
                    status.setText("Menyiapkan koleksi buku & data anggota...");
                } else if (nilaiProgres == 80) {
                    status.setText("Siap digunakan!");
                }
            } else {
                bukaLogin();
            }
            tengah.repaint();
        });
        timer.start();

        setSize(960, 680);
        setMinimumSize(new Dimension(620, 560));
        setLocationRelativeTo(null);
        if (urlLogo != null) {
            setIconImage(new ImageIcon(urlLogo).getImage());
        }
    }

    private void bukaLogin() {
        timer.stop();
        new LoginFrame().setVisible(true);
        dispose();
    }
}
