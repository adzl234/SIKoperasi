package com.koperasi;

import com.koperasi.model.AnggotaKoperasi;
import com.koperasi.model.Pelanggan;
import com.koperasi.model.PelangganUmum;
import com.koperasi.model.Penjualan;
import com.koperasi.model.Produk;
import com.koperasi.model.ProdukSatuan;
import com.koperasi.model.ProdukTimbang;
import com.koperasi.util.Format;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.koperasi.view.LoginForm;
import java.awt.Color;
import java.util.Collections;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi.
 *   java -jar si-koperasi-1.0.jar           -> GUI (login)
 *   java -jar si-koperasi-1.0.jar --demo    -> demo polymorphism di konsol (tanpa database)
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            demoPolimorfisme();
            return;
        }
        // Tema modern FlatLaf
        String aksen = "#7B1E3A";
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", aksen));
        System.setProperty("flatlaf.useWindowDecorations", "false");
        FlatLightLaf.setup();
        java.util.Set<String> fonts = new java.util.HashSet<>(java.util.Arrays.asList(
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Noto Sans"}) {
            if (fonts.contains(f)) { UIManager.put("defaultFont", new java.awt.Font(f, java.awt.Font.PLAIN, 14)); break; }
        }
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
        UIManager.put("Table.rowHeight", 32);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", new Color(0xE8EDF5));
        UIManager.put("Table.alternateRowColor", new Color(0xFBF7F8));
        UIManager.put("Table.selectionBackground", new Color(0xF3D9E0));
        UIManager.put("Table.selectionForeground", new Color(0x4E0F24));
        UIManager.put("TableHeader.background", new Color(0xF6E8EC));
        UIManager.put("TableHeader.foreground", Color.decode("#4E0F24"));
        UIManager.put("TableHeader.height", 36);
        UIManager.put("TableHeader.separatorColor", new Color(0xF6E8EC));
        UIManager.put("TableHeader.bottomSeparatorColor", Color.decode(aksen));
        UIManager.put("TableHeader.font", UIManager.getFont("Label.font").deriveFont(java.awt.Font.BOLD));
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }

    private static void demoPolimorfisme() {
        Produk[] produk = {
            new ProdukSatuan("P001", "Buku Tulis", 4000, 100),
            new ProdukTimbang("P005", "Beras", 14500, 50)
        };
        Pelanggan[] pelanggan = {
            new PelangganUmum(1, "Budi", "081234567890"),
            new AnggotaKoperasi(2, "Siti", "081234567891", "202553001")
        };
        for (Pelanggan pl : pelanggan) {
            Penjualan pj = new Penjualan();
            pj.setPelanggan(pl);                 // upcasting
            pj.tambahDetail(produk[0], 3);       // 3 pcs
            pj.tambahDetail(produk[1], 1.25);    // 1,25 kg
            System.out.println("Pelanggan : " + pl);
            System.out.println("  Total   : " + Format.rupiah(pj.getTotalKotor()));
            System.out.println("  Diskon  : " + Format.rupiah(pj.getDiskon())
                    + " (" + Format.angka(pl.getPersenDiskon()) + "%)");
            System.out.println("  Bayar   : " + Format.rupiah(pj.getTotalBayar()));
        }
    }
}