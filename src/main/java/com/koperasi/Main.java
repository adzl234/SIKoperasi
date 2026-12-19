package com.koperasi;

import com.koperasi.model.AnggotaKoperasi;
import com.koperasi.model.Pelanggan;
import com.koperasi.model.PelangganUmum;
import com.koperasi.model.Penjualan;
import com.koperasi.model.Produk;
import com.koperasi.model.ProdukSatuan;
import com.koperasi.model.ProdukTimbang;
import com.koperasi.util.Format;
import com.koperasi.view.LoginForm;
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
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // memakai look and feel bawaan
        }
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
