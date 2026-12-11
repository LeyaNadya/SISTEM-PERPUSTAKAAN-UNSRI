package ui;

import model.Buku;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.HashMap;
import java.util.Map;

/**
 * Materi 9 (Static dan Final):
 * Menyimpan daftar 5 kategori standar, lokasi gambar sampul resolusi tinggi,
 * dan sinopsis berbahasa Indonesia tanpa menambah kolom baru pada basis data.
 */
public final class KatalogInfo {
    public static final String[] KATEGORI_BUKU = {
        "fantasy fiction",
        "romance",
        "horror",
        "non fiction",
        "historical fiction"
    };

    private static final Map<String, String> SAMPUL = new HashMap<>();
    private static final Map<String, String> SINOPSIS = new HashMap<>();

    static {
        // 1. Non Fiction
        SAMPUL.put("akuntansi keuangan menengah vol. 1 edisi ifrs", "/covers/akuntansi_kieso.jpg");
        SINOPSIS.put("akuntansi keuangan menengah vol. 1 edisi ifrs",
                "Buku rujukan utama akuntansi keuangan berbasis International Financial Reporting Standards (IFRS) "
                + "karya Donald E. Kieso, Jerry J. Weygandt, dan Terry D. Warfield terbitan Penerbit Salemba Empat. "
                + "Membahas kerangka konseptual pelaporan keuangan, laporan laba rugi, laporan posisi keuangan, arus kas, "
                + "serta pengelolaan kas, piutang, dan persediaan secara sistematis.");

        SAMPUL.put("kursus mandiri python", "/covers/kursus_python.jpg");
        SINOPSIS.put("kursus mandiri python",
                "Panduan praktis karya Budi Raharjo (Penerbit Informatika) untuk menjadi programmer Python dalam 5 tahap: "
                + "dasar-dasar Python, pemrograman berorientasi objek (PBO), eksplorasi pustaka standar, "
                + "pengolahan SQL dengan MySQL, serta pemrograman antarmuka grafis (GUI).");

        SAMPUL.put("5 kisah menerbitkan buku", "/covers/lima_kisah_buku.png");
        SINOPSIS.put("5 kisah menerbitkan buku",
                "Kumpulan pengalaman nyata karya Benbasyar Elfiyanoor yang diterbitkan oleh Stiletto Book. "
                + "Mengulas lima perjalanan inspiratif para penulis dalam menembus dunia penerbitan, mulai dari "
                + "membangun ide naskah, proses penyuntingan, hingga strategi menerbitkan buku secara mandiri maupun mayor.");

        SAMPUL.put("sejarah peradaban kota, arsitektur dan seni dunia islam: daulah abbasiyah", "/covers/arsitektur_abbasiyah.png");
        SINOPSIS.put("sejarah peradaban kota, arsitektur dan seni dunia islam: daulah abbasiyah",
                "Karya Ashadi (Penerbit Arsitektur UMJ Press) yang mengkaji perkembangan tata kota, arsitektur monumental, "
                + "serta seni rupa pada masa keemasan Dinasti Abbasiyah seperti Baghdad dan Samarra. "
                + "Menjelaskan perpaduan ilmu pengetahuan, estetika bangunan, dan kebudayaan Islam klasik.");

        // 2. Fantasy Fiction
        SAMPUL.put("harry potter and the philosopher's stone", "/covers/hp_philosopher.jpg");
        SINOPSIS.put("harry potter and the philosopher's stone",
                "Kisah awal Harry Potter karya J.K. Rowling tentang anak laki-laki yang menerima surat undangan dari "
                + "Sekolah Sihir Hogwarts. Bersama Ron Weasley dan Hermione Granger, Harry mengungkap misteri Batu Bertuah "
                + "yang diincar oleh kekuatan gelap.");

        SAMPUL.put("harry potter and the chamber of secrets", "/covers/hp_chamber.png");
        SINOPSIS.put("harry potter and the chamber of secrets",
                "Tahun kedua Harry Potter di Hogwarts diwarnai teror Kamar Rahasia yang membuat sejumlah murid membeku. "
                + "Harry harus menyingkap rahasia masa lalu Tom Riddle dan menghadapi monster legendaris Basilisk.");

        SAMPUL.put("harry potter and the prisoner of azkaban", "/covers/hp_azkaban.jpg");
        SINOPSIS.put("harry potter and the prisoner of azkaban",
                "Tahun ketiga Harry Potter di Hogwarts diwarnai kaburnya Sirius Black dari penjara Azkaban. "
                + "Di bawah penjagaan Dementor yang mencekam, Harry menemukan kebenaran tentang masa lalu keluarganya.");

        SAMPUL.put("harry potter and the goblet of fire", "/covers/hp_goblet.jpg");
        SINOPSIS.put("harry potter and the goblet of fire",
                "Hogwarts menjadi tuan rumah Turnamen Triwizard yang mempertemukan tiga sekolah sihir besar. "
                + "Nama Harry secara misterius terpilih oleh Piala Api sehingga ia harus melewati tiga tugas berbahaya.");

        SAMPUL.put("harry potter and the order of the phoenix", "/covers/hp_phoenix.png");
        SINOPSIS.put("harry potter and the order of the phoenix",
                "Di tengah penolakan Kementerian Sihir terhadap kabar kembalinya Voldemort, Harry bersama para sahabatnya "
                + "membentuk Laskar Dumbledore untuk berlatih sihir pertahanan secara diam-diam.");

        SAMPUL.put("harry potter and the half-blood prince", "/covers/hp_half_blood.png");
        SINOPSIS.put("harry potter and the half-blood prince",
                "Dumbledore membimbing Harry menelusuri ingatan masa lalu Tom Riddle guna menemukan rahasia Horcrux. "
                + "Sementara itu, sebuah buku ramuan misterius milik Pangeran Berdarah Campuran membantu Harry di kelas.");

        SAMPUL.put("harry potter and the deathly hallows", "/covers/hp_deathly_hallows.jpg");
        SINOPSIS.put("harry potter and the deathly hallows",
                "Penutup epik serial Harry Potter karya J.K. Rowling. Harry, Ron, dan Hermione berburu sisa Horcrux "
                + "sekaligus mengungkap legenda Relikui Kematian menjelang pertempuran terakhir di Hogwarts.");

        SAMPUL.put("fantastic beasts and where to find them", "/covers/fantastic_beasts.jpg");
        SINOPSIS.put("fantastic_beasts and where to find them",
                "Karya J.K. Rowling (ditulis sebagai Newt Scamander, terbitan Bloomsbury) yang memuat ensiklopedia "
                + "berbagai makhluk magis dari seluruh dunia, lengkap dengan klasifikasi bahaya dan habitatnya.");

        SAMPUL.put("the hobbit, or there and back again", "/covers/the_hobbit.jpg");
        SINOPSIS.put("the hobbit, or there and back again",
                "Novel fantasi klasik karya J.R.R. Tolkien tentang Bilbo Baggins yang diajak penyihir Gandalf dan "
                + "tiga belas kurcaci dalam petualangan merebut kembali harta karun Gunung Sunyi dari naga Smaug.");

        SAMPUL.put("a split second (sekejap)", "/covers/a_split_second.jpg");
        SINOPSIS.put("a split second (sekejap)",
                "Novel karya Janae Marks (terbitan Gramedia Pustaka Utama) tentang dua gadis kembar yang menemukan "
                + "fenomena waktu misterius di balik sebuah jam antik. Setiap keputusan dalam hitungan detik "
                + "mengubah takdir keluarga dan persahabatan mereka.");

        // 3. Romance
        SAMPUL.put("amicella", "/covers/amicella.png");
        SINOPSIS.put("amicella",
                "Novel romansa karya Yusa Atmaja terbitan Stiletto Book. Mengisahkan perjalanan batin Amicella dalam "
                + "menata kembali hati yang patah, menghadapi perpisahan yang datang begitu mudah, serta belajar berdamai "
                + "dengan kehilangan di pergantian tahun.");

        SAMPUL.put("fate took the long way home", "/covers/fate_long_way.png");
        SINOPSIS.put("fate took the long way home",
                "Novel romansa karya Indah Aini tentang pertemuan kembali dua hati yang sempat dipisahkan oleh jarak "
                + "dan pilihan hidup. Melalui kenangan dan penantian panjang, keduanya belajar memaafkan masa lalu.");

        SAMPUL.put("malioboro at midnight", "/covers/malioboro.jpg");
        SINOPSIS.put("malioboro at midnight",
                "Kisah romansa karya Skysphire tentang Serana Nighita dan Malioboro Hartigan di tengah suasana malam "
                + "Yogyakarta. Di antara luka lama dan harapan baru, keduanya menemukan kehangatan di saat paling sunyi.");

        SAMPUL.put("dear nathan", "/covers/dear_nathan.jpg");
        SINOPSIS.put("dear nathan",
                "Novel remaja populer karya Erisca Febriani tentang Salma, siswi pindahan yang tertib, dan Nathan, "
                + "pemuda penuh misteri yang kerap terlibat masalah. Pertemuan tak terduga membawa keduanya memahami arti "
                + "keluarga, kepercayaan, dan cinta pertama.");

        // 4. Horror
        SAMPUL.put("the ritual", "/covers/the_ritual.jpg");
        SINOPSIS.put("the ritual",
                "Novel horor mencekam karya Adam Nevill tentang empat sahabat yang tersesat di hutan belantara Skandinavia. "
                + "Saat mencari jalan pintas di tengah pepohonan gelap, mereka menemukan jejak ritual kuno dan sosok "
                + "misterius yang mengintai di antara pepohonan.");

        SAMPUL.put("i am legend", "/covers/i_am_legend.jpg");
        SINOPSIS.put("i am legend",
                "Karya klasik horor-fiksi ilmiah Richard Matheson tentang Robert Neville, manusia terakhir yang bertahan "
                + "hidup di tengah wabah misterius yang mengubah seluruh populasi menjadi makhluk malam haus darah.");

        SAMPUL.put("night shift", "/covers/night_shift.png");
        SINOPSIS.put("night shift",
                "Kumpulan cerita pendek horor legendaris karya Stephen King yang menghimpun dua puluh kisah mencekam "
                + "tentang teror di tempat kerja, rumah tua, dan sudut-sudut gelap kehidupan sehari-hari.");

        SAMPUL.put("danur: gerbang dialog", "/covers/danur.png");
        SINOPSIS.put("danur: gerbang dialog",
                "Kisah horor karya Risa Saraswati mengenai kemampuannya berkomunikasi dengan lima sahabat tak kasatmata "
                + "berkebangsaan Belanda sejak kecil, membuka tabir peristiwa mistis yang menegangkan sekaligus menyentuh.");

        // 5. Historical Fiction
        SAMPUL.put("senandung gunung lumbung", "/covers/senandung_gunung_lumbung.jpg");
        SINOPSIS.put("senandung gunung lumbung",
                "Naskah fiksi historis karya Adhyatnika Geusan Ulun (Januari 2024) yang diangkat dari kisah epik perjuangan "
                + "tokoh legendaris Parahyangan, Dipati Ukur, dalam menegakkan keadilan dan kehormatan Tatar Sunda.");

        SAMPUL.put("laut bercerita", "/covers/laut_bercerita.jpg");
        SINOPSIS.put("laut bercerita",
                "Novel fiksi sejarah karya Leila S. Chudori (2017) tentang Biru Laut dan kawan-kawan aktivis mahasiswa pada "
                + "peristiwa 1998, serta pencarian panjang keluarga dan adiknya, Asmara Jati, demi keadilan dan kebenaran.");

        SAMPUL.put("muhammad: lelaki penggenggam hujan", "/covers/muhammad.jpg");
        SINOPSIS.put("muhammad: lelaki penggenggam hujan",
                "Novel fiksi histori karya Tasaro G.K. tentang perjalanan Kashva dari Persia melintasi Suriah, perbatasan India, "
                + "hingga Yatsrib demi mencari sosok Pangeran Kedamaian yang dinubuatkan dalam kitab suci: Muhammad Al-Amin.");

        SAMPUL.put("max havelaar", "/covers/max_havelaar.jpg");
        SINOPSIS.put("max havelaar",
                "Karya klasik Multatuli (Eduard Douwes Dekker, terjemahan Indonesia 1972) tentang Max Havelaar, pejabat "
                + "Belanda di Jawa yang berjuang menentang penindasan sistem tanam paksa dan korupsi kolonial.");
    }

    private KatalogInfo() {
    }

    /** Mengambil sampul buku resolusi tinggi yang diskalakan tajam dengan BICUBIC. */
    public static ImageIcon sampul(String judul, int lebar, int tinggi) {
        if (judul == null) {
            return null;
        }
        String jalur = SAMPUL.get(judul.trim().toLowerCase());
        if (jalur == null) {
            return null;
        }
        return Tema.skalaHalus(KatalogInfo.class.getResource(jalur), lebar, tinggi);
    }

    /** Mengambil sinopsis berbahasa Indonesia untuk judul buku tertentu. */
    public static String sinopsis(Buku b) {
        if (b == null || b.getJudul() == null) {
            return "Sinopsis belum tersedia.";
        }
        String teks = SINOPSIS.get(b.getJudul().trim().toLowerCase());
        if (teks != null) {
            return teks;
        }
        return "Buku \"" + b.getJudul() + "\" karya " + b.getPenulis()
                + " termasuk dalam kategori " + b.getKategori() + " dan tersedia di koleksi UPT Perpustakaan UNSRI.";
    }

    /** Menampilkan dialog detail & sinopsis buku dengan sampul resolusi tinggi. */
    public static void tampilkanSinopsis(Component induk, Buku b, int tersedia, int total) {
        Window pemilik = SwingUtilities.getWindowAncestor(induk);
        JDialog d = new JDialog(pemilik, "Detail & Sinopsis Buku", JDialog.ModalityType.APPLICATION_MODAL);
        d.setSize(620, 440);
        d.setLocationRelativeTo(induk);

        JPanel utama = new JPanel(new BorderLayout(18, 16));
        utama.setBackground(Color.WHITE);
        utama.setBorder(Tema.kosong(20, 22, 16, 22));

        ImageIcon ikon = sampul(b.getJudul(), 150, 215);
        JLabel lblSampul = new JLabel(ikon);
        lblSampul.setPreferredSize(new Dimension(150, 215));
        lblSampul.setHorizontalAlignment(JLabel.CENTER);
        lblSampul.setBorder(Tema.garis());
        if (ikon == null) {
            lblSampul.setOpaque(true);
            lblSampul.setBackground(Tema.BLOK);
            lblSampul.setText(b.getKategori());
        }
        JPanel kiri = Tema.transparan(new BorderLayout());
        kiri.add(lblSampul, BorderLayout.NORTH);
        utama.add(kiri, BorderLayout.WEST);

        JPanel kanan = Tema.transparan(null);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));

        JLabel jdl = new JLabel("<html><body style='width:370px'><b>" + b.getJudul() + "</b></body></html>");
        jdl.setFont(Tema.FONT_SUB);
        jdl.setForeground(Tema.TEKS);
        jdl.setAlignmentX(Component.LEFT_ALIGNMENT);
        kanan.add(jdl);
        kanan.add(Box.createVerticalStrut(6));

        String tahun = b.getTahunTerbit() == null ? "-" : String.valueOf(b.getTahunTerbit());
        String penerbit = b.getPenerbit() == null ? "-" : b.getPenerbit();
        String ketStok = tersedia > 0
                ? "Tersedia " + tersedia + " dari " + total + " buku"
                : "Habis / Tidak Tersedia (0 dari " + total + " buku)";
        JLabel meta = new JLabel("<html><body style='width:370px'>"
                + "Penulis: " + b.getPenulis()
                + "<br>Penerbit: " + penerbit + " (" + tahun + ")"
                + "<br>ISBN: " + b.getIsbn()
                + "<br>Kategori: <b>" + b.getKategori() + "</b>"
                + "<br>Ketersediaan: <b>" + ketStok + "</b>"
                + "</body></html>");
        meta.setFont(Tema.FONT_KECIL);
        meta.setForeground(Tema.TEKS_REDUP);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        kanan.add(meta);
        kanan.add(Box.createVerticalStrut(12));

        JTextArea area = new JTextArea(sinopsis(b));
        area.setFont(Tema.FONT);
        area.setForeground(Tema.TEKS);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setBackground(Tema.LATAR);
        area.setBorder(Tema.kosong(10, 12, 10, 12));

        JScrollPane gulir = new JScrollPane(area);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS_LEMBUT));
        gulir.setAlignmentX(Component.LEFT_ALIGNMENT);
        kanan.add(gulir);
        utama.add(kanan, BorderLayout.CENTER);

        JPanel bawah = Tema.transparan(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton tutup = Tema.tombolUtama("Tutup");
        tutup.addActionListener(e -> d.dispose());
        bawah.add(tutup);
        utama.add(bawah, BorderLayout.SOUTH);

        d.setContentPane(utama);
        d.setVisible(true);
    }
}
