package com.koperasi.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Helper untuk membangun form Swing + tema tampilan modern. */
public final class UI {
    public static final Color AKSEN = Color.decode("#7B1E3A");
    public static final Color AKSEN_GELAP = Color.decode("#4E0F24");
    public static final Color AKSEN_TERANG = Color.decode("#A6384F");
    public static final Color LATAR = Color.decode("#F7F4F5");
    public static final Color BAHAYA = Color.decode("#DC2626");

    private UI() { }

    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JPanel panelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    public static void baris(JPanel p, int row, String label, JComponent isi) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 10);
        g.gridy = row;
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(isi, g);
    }

    /** Panel dengan gradasi biru (header / sisi login). */
    public static class PanelGradasi extends JPanel {
        private final boolean vertikal;
        public PanelGradasi(boolean vertikal) { this.vertikal = vertikal; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(vertikal
                    ? new GradientPaint(0, 0, AKSEN_TERANG, getWidth(), getHeight(), AKSEN_GELAP)
                    : new GradientPaint(0, 0, AKSEN, getWidth(), 0, AKSEN_TERANG));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(255, 255, 255, 25));
            g2.fillOval(getWidth() - 140, -60, 220, 220);
            g2.fillOval(-60, getHeight() - 90, 160, 160);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Membungkus isi frame dengan header judul + padding, lalu mempercantik komponen. */
    public static void pasang(JFrame f, String judul, String subjudul) {
        Container lama = f.getContentPane();
        JPanel header = new PanelGradasi(false);
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JLabel lj = new JLabel(judul);
        lj.setForeground(Color.WHITE);
        lj.setFont(lj.getFont().deriveFont(Font.BOLD, 20f));
        JLabel ls = new JLabel(subjudul);
        ls.setForeground(new Color(255, 255, 255, 200));
        JPanel teks = new JPanel(new BorderLayout());
        teks.setOpaque(false);
        teks.add(lj, BorderLayout.NORTH);
        teks.add(ls, BorderLayout.SOUTH);
        header.add(teks, BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
        isi.add(lama, BorderLayout.CENTER);
        if (lama instanceof JComponent) ((JComponent) lama).setOpaque(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(isi, BorderLayout.CENTER);
        f.setContentPane(root);
        percantik(isi);
    }

    public static void primer(JButton b) {
        b.putClientProperty("FlatLaf.style", "background:#7B1E3A;foreground:#FFFFFF;"
                + "hoverBackground:#9A2F4A;pressedBackground:#4E0F24;borderWidth:0;focusWidth:0;"
                + "arc:12;margin:6,16,6,16;font:bold");
    }

    public static void bahaya(JButton b) {
        b.putClientProperty("FlatLaf.style", "background:#DC2626;foreground:#FFFFFF;"
                + "hoverBackground:#EF4444;pressedBackground:#B91C1C;borderWidth:0;focusWidth:0;"
                + "arc:12;margin:6,16,6,16;font:bold");
    }

    public static void sekunder(JButton b) {
        b.putClientProperty("FlatLaf.style", "arc:12;margin:6,16,6,16;borderColor:#CBD5E1;"
                + "background:#FFFFFF;hoverBackground:#F8EEF1");
    }

    /** Terapkan gaya ke semua tombol, tabel, scroll, dan tab di dalam container. */
    public static void percantik(Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof JButton) {
                JButton b = (JButton) k;
                String t = b.getText() == null ? "" : b.getText().toLowerCase();
                if (t.contains("hapus") || t.contains("batal")) bahaya(b);
                else if (t.contains("simpan") || t.contains("tambah") || t.contains("tampil")
                        || t.contains("masuk") || t.contains("cari") || t.contains("ubah")
                        || t.contains("preview")) primer(b);
                else sekunder(b);
                b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            } else if (k instanceof JTable) {
                JTable t = (JTable) k;
                t.setRowHeight(32);
                t.setShowVerticalLines(false);
                t.setIntercellSpacing(new java.awt.Dimension(0, 1));
                t.setFillsViewportHeight(true);
            } else if (k instanceof JScrollPane) {
                ((JScrollPane) k).setBorder(BorderFactory.createLineBorder(Color.decode("#DCE3EE")));
            } else if (k instanceof JTabbedPane) {
                ((JTabbedPane) k).putClientProperty("JTabbedPane.tabType", "underlined");
                ((JTabbedPane) k).putClientProperty("JTabbedPane.tabHeight", 38);
            } else if (k instanceof javax.swing.JTextField || k instanceof javax.swing.JComboBox) {
                ((JComponent) k).putClientProperty("JComponent.minimumWidth", 0);
            }
            if (k instanceof JPanel && k.getClass() == JPanel.class) ((JPanel) k).setOpaque(false);
            if (k instanceof Container) percantik((Container) k);
        }
    }
}
