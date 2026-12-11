package ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.BoxLayout;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Tabel datar yang menyimpan daftar objek. Kolom aksi berisi teks yang dipisah tanda "|" dan setiap
 * bagiannya dapat diklik.
 */
public class TabelData<T> extends JTable {
    private static final Font FONT_AKSI = Tema.FONT.deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON));

    private final List<T> data = new ArrayList<>();
    private final List<Object[]> baris = new ArrayList<>();
    private final Function<T, Object[]> pemeta;
    private final String[] judul;
    private int kolomAksi = -1;
    private BiConsumer<T, String> penangan;
    private String pesanKosong = "Tidak ada data.";

    public TabelData(String[] judul, double[] bobot, Function<T, Object[]> pemeta) {
        this.judul = judul;
        this.pemeta = pemeta;
        setModel(new AbstractTableModel() {
            @Override
            public int getRowCount() {
                return baris.size();
            }

            @Override
            public int getColumnCount() {
                return TabelData.this.judul.length;
            }

            @Override
            public String getColumnName(int c) {
                return TabelData.this.judul[c];
            }

            @Override
            public Object getValueAt(int r, int c) {
                return baris.get(r)[c];
            }
        });
        stilTabel(this);
        for (int i = 0; i < bobot.length && i < judul.length; i++) {
            getColumnModel().getColumn(i).setPreferredWidth((int) (bobot[i] * 100));
        }
        MouseAdapter tikus = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (penangan == null || e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                int r = rowAtPoint(e.getPoint());
                String a = aksiDi(e.getPoint());
                if (r >= 0 && a != null) {
                    penangan.accept(data.get(r), a);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(aksiDi(e.getPoint()) != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        addMouseListener(tikus);
        addMouseMotionListener(tikus);
    }

    public void setPesanKosong(String pesan) {
        pesanKosong = pesan;
    }

    public void setData(List<T> baru) {
        data.clear();
        baris.clear();
        for (T t : baru) {
            data.add(t);
            baris.add(pemeta.apply(t));
        }
        ((AbstractTableModel) getModel()).fireTableDataChanged();
    }

    public T terpilih() {
        int r = getSelectedRow();
        return r < 0 || r >= data.size() ? null : data.get(r);
    }

    public int jumlah() {
        return data.size();
    }

    /** Menjadikan kolom bernama tertentu sebagai kolom aksi dan memasang penangan klik. */
    public void setAksi(String namaKolom, BiConsumer<T, String> handler) {
        for (int i = 0; i < judul.length; i++) {
            if (judul[i].equals(namaKolom)) {
                kolomAksi = i;
            }
        }
        penangan = handler;
        final JPanel sel = new JPanel();
        sel.setLayout(new BoxLayout(sel, BoxLayout.X_AXIS));
        getColumnModel().getColumn(kolomAksi).setCellRenderer((tbl, nilai, pilih, fokus, r, c) -> {
            sel.removeAll();
            sel.setOpaque(true);
            sel.setBackground(pilih ? Tema.SELEKSI : Color.WHITE);
            sel.setBorder(Tema.kosong(0, 10, 0, 6));
            String teks = nilai == null ? "" : nilai.toString();
            for (String a : teks.split("\\|")) {
                boolean tautan = !a.isEmpty() && !a.equals("Tidak ada") && !a.equals("Selesai");
                JLabel l = new JLabel(a);
                l.setFont(tautan ? FONT_AKSI : Tema.FONT);
                l.setForeground(tautan ? Tema.TEKS : Tema.TEKS_HINT);
                l.setAlignmentY(Component.CENTER_ALIGNMENT);
                l.setBorder(Tema.kosong(0, 0, 0, 14));
                if (tautan) {
                    l.putClientProperty("aksi", a);
                }
                sel.add(l);
            }
            return sel;
        });
    }

    private String aksiDi(Point titik) {
        int r = rowAtPoint(titik);
        int c = columnAtPoint(titik);
        if (r < 0 || c < 0 || c != kolomAksi) {
            return null;
        }
        Rectangle sel = getCellRect(r, c, false);
        Component rend = prepareRenderer(getCellRenderer(r, c), r, c);
        rend.setBounds(0, 0, sel.width, sel.height);
        ((Container) rend).doLayout();
        Component anak = ((Container) rend).getComponentAt(titik.x - sel.x, titik.y - sel.y);
        if (anak instanceof JLabel) {
            Object a = ((JLabel) anak).getClientProperty("aksi");
            return a == null ? null : a.toString();
        }
        return null;
    }

    public JScrollPane bungkus() {
        return Tema.gulir(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (baris.isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.TEKS_HINT);
            g2.setFont(Tema.FONT);
            g2.drawString(pesanKosong, 12, 28 + (getParent() == null ? 0 : 0));
            g2.dispose();
        }
    }

    /** Gaya tabel bersama: sel putih, garis tipis, kepala tabel abu-abu tebal. */
    public static void stilTabel(JTable t) {
        t.setRowHeight(38);
        t.setShowGrid(true);
        t.setGridColor(Tema.GARIS_LEMBUT);
        t.setIntercellSpacing(new Dimension(1, 1));
        t.setFont(Tema.FONT);
        t.setForeground(Tema.TEKS);
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(Tema.SELEKSI);
        t.setSelectionForeground(Tema.TEKS);
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        final JLabel sel = new JLabel();
        sel.setOpaque(true);
        sel.setFont(Tema.FONT);
        sel.setBorder(Tema.kosong(0, 10, 0, 10));
        t.setDefaultRenderer(Object.class, (tbl, nilai, pilih, fokus, r, c) -> {
            sel.setText(nilai == null ? "" : nilai.toString());
            sel.setBackground(pilih ? Tema.SELEKSI : Color.WHITE);
            sel.setForeground(Tema.TEKS);
            return sel;
        });
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 38));
        final JLabel kepala = new JLabel();
        kepala.setOpaque(true);
        kepala.setFont(Tema.FONT_TEBAL);
        kepala.setBackground(Tema.HEADER_TABEL);
        kepala.setForeground(Tema.TEKS);
        kepala.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, Tema.GARIS_LEMBUT), Tema.kosong(0, 10, 0, 10)));
        h.setDefaultRenderer((tbl, nilai, pilih, fokus, r, c) -> {
            kepala.setText(nilai == null ? "" : nilai.toString());
            return kepala;
        });
    }
}
