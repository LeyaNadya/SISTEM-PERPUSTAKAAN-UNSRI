package ui;

import model.AturanException;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/** Dialog isian modal: label di atas isian, tombol Batal dan Simpan di bawah. */
public class FormDialog extends JDialog {
    private final JPanel isi = new JPanel(new GridBagLayout());
    private final GridBagConstraints c = new GridBagConstraints();
    private final JLabel galat = Tema.label(" ");
    private final javax.swing.JButton simpan;

    public FormDialog(Window induk, String judul, String teksSimpan, Runnable aksiSimpan) {
        super(induk, judul, ModalityType.APPLICATION_MODAL);
        isi.setBackground(Color.WHITE);
        isi.setBorder(Tema.kosong(22, 26, 8, 26));
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Color.WHITE);
        bawah.setBorder(Tema.kosong(6, 26, 20, 26));
        galat.setFont(Tema.FONT_TEBAL);
        bawah.add(galat, BorderLayout.NORTH);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        tombol.setBackground(Color.WHITE);
        javax.swing.JButton batal = Tema.tombol("Batal");
        batal.addActionListener(e -> dispose());
        simpan = Tema.tombolUtama(teksSimpan);
        simpan.addActionListener(e -> {
            try {
                aksiSimpan.run();
                dispose();
            } catch (AturanException ex) {
                galat.setText("<html>" + ex.getMessage().replace("\n", "<br>") + "</html>");
                pack();
            } catch (RuntimeException ex) {
                Pesan.tangani(this, ex);
            }
        });
        tombol.add(batal);
        tombol.add(simpan);
        bawah.add(tombol, BorderLayout.SOUTH);

        getContentPane().setBackground(Color.WHITE);
        getContentPane().add(new JScrollPane(isi, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER) {{
            setBorder(null);
            getViewport().setBackground(Color.WHITE);
        }}, BorderLayout.CENTER);
        getContentPane().add(bawah, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(simpan);
    }

    public <K extends JComponent> K tambah(String label, K komponen) {
        c.insets = new Insets(0, 0, 4, 0);
        isi.add(Tema.labelIsian(label), c);
        c.gridy++;
        c.insets = new Insets(0, 0, 14, 0);
        komponen.setPreferredSize(new java.awt.Dimension(420, komponen.getPreferredSize().height < 38 ? 38
                : komponen.getPreferredSize().height));
        isi.add(komponen, c);
        c.gridy++;
        return komponen;
    }

    public void tampil(Component relatifKe) {
        pack();
        setMinimumSize(new java.awt.Dimension(480, 0));
        setLocationRelativeTo(relatifKe);
        setVisible(true);
    }
}
