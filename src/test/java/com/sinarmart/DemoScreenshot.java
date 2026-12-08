package com.sinarmart;

import com.sinarmart.model.MetodeBayar;
import com.sinarmart.model.Retur;
import com.sinarmart.model.Shift;
import com.sinarmart.model.TindakanRetur;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Penyimpanan;
import com.sinarmart.ui.MainFrame;
import com.sinarmart.ui.PaymentDialog;
import com.sinarmart.ui.RiwayatDialog;
import com.sinarmart.ui.StrukDialog;
import com.sinarmart.ui.Theme;
import com.sinarmart.ui.TutupShiftDialog;
import com.sinarmart.ui.Ui;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Menghasilkan tangkapan layar nyata dari komponen Swing untuk dokumentasi.
 * Jalankan: .\screenshots.ps1
 */
public final class DemoScreenshot {
    private DemoScreenshot() {
    }

    public static void main(String[] args) throws Exception {
        Theme.install();
        Path folder = Files.createTempDirectory("sinarmart-screenshot-");
        Path docs = Path.of("docs");
        Files.createDirectories(docs);

        AplikasiKasir app = new AplikasiKasir(new Penyimpanan(folder));
        final MainFrame[] frameRef = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame(app);
            frame.setSize(1240, 760);
            frame.setVisible(true);
            frameRef[0] = frame;
        });
        Thread.sleep(700);
        MainFrame frame = frameRef[0];
        simpan(frame.getContentPane(), docs.resolve("01-login.png"));
        SwingUtilities.invokeAndWait(() -> frame.masukSebagai("rina", "uji12345"));
        Thread.sleep(500);
        SwingUtilities.invokeAndWait(frame::validate);
        simpan(frame.getContentPane(), docs.resolve("02-dashboard.png"));

        // Layar buka shift sebelum ada shift aktif.
        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("shift");
            frame.validate();
        });
        Thread.sleep(300);
        simpan(frame.getContentPane(), docs.resolve("09-buka-shift.png"));

        app.bukaShift(200_000);
        app.tambahKeKeranjang("B001", 1);
        app.tambahKeKeranjang("B002", 2);
        app.tambahKeKeranjang("B003", 3);
        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("kasir");
            frame.validate();
        });
        Thread.sleep(500);
        simpan(frame.getContentPane(), docs.resolve("03-kasir.png"));

        PaymentDialog[] bayarRef = new PaymentDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            PaymentDialog dialog = new PaymentDialog(frame, app, t -> {
            });
            dialog.pack();
            dialog.setSize(520, 610);
            dialog.validate();
            bayarRef[0] = dialog;
        });
        setText(bayarRef[0], "nominal", "120000");
        SwingUtilities.invokeAndWait(() -> bayarRef[0].validate());
        simpan(bayarRef[0].getContentPane(), docs.resolve("04-pembayaran.png"));
        SwingUtilities.invokeAndWait(() -> bayarRef[0].dispose());

        // Kasus tepat Rp100.000: lima barang dengan harga yang dijumlahkan pas.
        app.batalkanDraft();
        app.tambahKeKeranjang("B001", 1);
        app.tambahKeKeranjang("B002", 1);
        app.tambahKeKeranjang("B003", 1);
        app.tambahKeKeranjang("B004", 3);
        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("kasir");
            frame.validate();
        });
        Thread.sleep(300);
        simpan(frame.getContentPane(), docs.resolve("10-tepat-100000.png"));
        app.batalkanDraft();

        // Transaksi pertama dilakukan saat offline.
        app.tambahKeKeranjang("B001", 1);
        app.tambahKeKeranjang("B002", 2);
        app.tambahKeKeranjang("B003", 3);
        app.setOnline(false);
        Transaksi transaksi1 = app.bayar(MetodeBayar.TUNAI, 120_000);
        StrukDialog[] strukRef = new StrukDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            StrukDialog dialog = new StrukDialog(frame, app, transaksi1);
            dialog.pack();
            dialog.setSize(540, 690);
            dialog.validate();
            strukRef[0] = dialog;
        });
        simpan(strukRef[0].getContentPane(), docs.resolve("05-struk.png"));
        SwingUtilities.invokeAndWait(() -> strukRef[0].dispose());

        Path strukTxt = app.simpanStruk(transaksi1);
        Files.copy(strukTxt, docs.resolve("contoh-struk.txt"),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        RiwayatDialog[] riwayatRef = new RiwayatDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            RiwayatDialog dialog = new RiwayatDialog(frame, app);
            dialog.pack();
            dialog.setSize(980, 700);
            dialog.validate();
            riwayatRef[0] = dialog;
        });
        simpan(riwayatRef[0].getContentPane(), docs.resolve("06-riwayat-offline.png"));
        SwingUtilities.invokeAndWait(() -> riwayatRef[0].dispose());

        // Simulasikan server menerima transaksi tetapi respons hilang.
        app.setOnline(true);
        app.setSimulasiResponsHilang(true);
        app.kirimUlang(true);
        app.setSimulasiResponsHilang(false);
        RiwayatDialog[] hilangRef = new RiwayatDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            RiwayatDialog dialog = new RiwayatDialog(frame, app);
            dialog.pack();
            dialog.setSize(980, 700);
            dialog.validate();
            hilangRef[0] = dialog;
        });
        simpan(hilangRef[0].getContentPane(), docs.resolve("11-respons-hilang.png"));
        SwingUtilities.invokeAndWait(() -> hilangRef[0].dispose());

        // Kirim ulang setelah respons hilang: server harus tetap satu transaksi.
        app.kirimUlang(false);
        RiwayatDialog[] syncRef = new RiwayatDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            RiwayatDialog dialog = new RiwayatDialog(frame, app);
            dialog.pack();
            dialog.setSize(980, 700);
            dialog.validate();
            pilihTab(dialog.getContentPane(), "Data Server");
            syncRef[0] = dialog;
        });
        Thread.sleep(250);
        simpan(syncRef[0].getContentPane(), docs.resolve("12-server-satu-transaksi.png"));
        SwingUtilities.invokeAndWait(() -> syncRef[0].dispose());

        // Transaksi kedua berurutan agar nomor -0002 terlihat.
        app.tambahKeKeranjang("B004", 1);
        Transaksi transaksi2 = app.bayar(MetodeBayar.QRIS, 4_000);
        RiwayatDialog[] duaRef = new RiwayatDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            RiwayatDialog dialog = new RiwayatDialog(frame, app);
            dialog.pack();
            dialog.setSize(980, 700);
            dialog.validate();
            duaRef[0] = dialog;
        });
        Thread.sleep(250);
        simpan(duaRef[0].getContentPane(), docs.resolve("13-riwayat-dua-transaksi.png"));
        SwingUtilities.invokeAndWait(() -> duaRef[0].dispose());

        // Retur diajukan kasir dan masih menunggu keputusan pemilik.
        Retur returContoh = app.ajukanRetur(transaksi2.getNomor(), "B004", 1, false,
                "Kemasan penyok saat diterima pembeli", TindakanRetur.UANG_KEMBALI);

        // Pesan penolakan nyata dari aturan bisnis.
        tangkapError(frame, () -> {
            try {
                app.tambahKeKeranjang("B001", 9999);
            } catch (RuntimeException e) {
                Ui.error(frame, e.getMessage());
            }
        }, docs.resolve("19-error-stok.png"));
        app.batalkanDraft();
        tangkapError(frame, () -> {
            try {
                app.bukaShift(200_000);
            } catch (RuntimeException e) {
                Ui.error(frame, e.getMessage());
            }
        }, docs.resolve("20-error-shift-ganda.png"));
        tangkapError(frame, () -> {
            try {
                transaksi1.tambahBarang(app.cariBarang("B004").orElseThrow(), 1);
            } catch (RuntimeException e) {
                Ui.error(frame, e.getMessage());
            }
        }, docs.resolve("21-error-transaksi-lunas.png"));

        // Pesan pembayaran tunai kurang di dalam dialog pembayaran.
        app.tambahKeKeranjang("B001", 1);
        app.tambahKeKeranjang("B002", 2);
        app.tambahKeKeranjang("B003", 3);
        PaymentDialog[] kurangRef = new PaymentDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            PaymentDialog dialog = new PaymentDialog(frame, app, t -> {
            });
            dialog.pack();
            dialog.setSize(520, 610);
            dialog.validate();
            kurangRef[0] = dialog;
        });
        setText(kurangRef[0], "nominal", "100000");
        SwingUtilities.invokeAndWait(() -> kurangRef[0].validate());
        simpan(kurangRef[0].getContentPane(), docs.resolve("14-pembayaran-kurang.png"));
        SwingUtilities.invokeAndWait(() -> kurangRef[0].dispose());
        app.batalkanDraft();

        // Tutup shift dengan selisih kas -5.000.
        TutupShiftDialog[] tutupRef = new TutupShiftDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            TutupShiftDialog dialog = new TutupShiftDialog(frame, app);
            dialog.pack();
            dialog.setSize(540, 650);
            dialog.validate();
            tutupRef[0] = dialog;
        });
        setText(tutupRef[0], "fisik", "308050");
        SwingUtilities.invokeAndWait(() -> tutupRef[0].validate());
        simpan(tutupRef[0].getContentPane(), docs.resolve("15-tutup-shift.png"));

        Shift shiftTutup = app.tutupShift(308_050);
        SwingUtilities.invokeAndWait(() -> {
            try {
                Method hasil = TutupShiftDialog.class.getDeclaredMethod("tampilkanHasil", Shift.class);
                hasil.setAccessible(true);
                hasil.invoke(tutupRef[0], shiftTutup);
                tutupRef[0].validate();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        Thread.sleep(200);
        simpan(tutupRef[0].getContentPane(), docs.resolve("16-shift-terkunci.png"));
        SwingUtilities.invokeAndWait(() -> tutupRef[0].dispose());

        SwingUtilities.invokeAndWait(() -> frame.masukSebagai("pemilik", "uji12345"));
        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("penerimaan");
            frame.validate();
        });
        Thread.sleep(400);
        simpan(frame.getContentPane(), docs.resolve("22-penerimaan.png"));

        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("retur");
            frame.validate();
        });
        Thread.sleep(400);
        simpan(frame.getContentPane(), docs.resolve("23-retur.png"));

        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("pemasok");
            frame.validate();
        });
        Thread.sleep(300);
        simpan(frame.getContentPane(), docs.resolve("24-pemasok.png"));

        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("jejak");
            frame.validate();
        });
        Thread.sleep(300);
        simpan(frame.getContentPane(), docs.resolve("25-jejak-perubahan.png"));

        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("laporan");
            frame.validate();
        });
        Thread.sleep(400);
        simpan(frame.getContentPane(), docs.resolve("07-laporan.png"));

        SwingUtilities.invokeAndWait(() -> {
            frame.navigate("barang");
            frame.validate();
        });
        Thread.sleep(300);
        simpan(frame.getContentPane(), docs.resolve("08-barang.png"));

        SwingUtilities.invokeAndWait(frame::dispose);
        System.out.println("Screenshot dibuat di: " + docs.toAbsolutePath());
        System.out.println("Transaksi 1: " + transaksi1.getNomor() + " status " + transaksi1.getStatusKirim());
        System.out.println("Transaksi 2: " + transaksi2.getNomor() + " status " + transaksi2.getStatusKirim());
        System.out.println("Retur contoh: " + returContoh.getNomor() + " status " + returContoh.getStatus());
        System.out.println("Jumlah data server: " + app.getServer().jumlahTransaksi());
    }

    private static void simpan(Component komponen, Path target) throws IOException {
        int w = Math.max(komponen.getWidth(), 100);
        int h = Math.max(komponen.getHeight(), 100);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        komponen.printAll(g);
        g.dispose();
        ImageIO.write(img, "png", target.toFile());
        System.out.println("  " + target);
    }

    private static void tangkapError(MainFrame frame, Runnable aksi, Path target) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Timer timer = new Timer(450, e -> {
                for (Window w : Window.getWindows()) {
                    if (w instanceof JDialog dialog && dialog.isShowing()) {
                        try {
                            dialog.pack();
                            dialog.validate();
                            simpan(dialog, target);
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                        dialog.dispose();
                        return;
                    }
                }
            });
            timer.setRepeats(false);
            timer.start();
            aksi.run();
        });
    }

    private static void setText(Object target, String fieldName, String text) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        Object value = f.get(target);
        Method setText = value.getClass().getMethod("setText", String.class);
        setText.invoke(value, text);
    }

    private static void pilihTab(Container c, String judul) {
        for (Component child : c.getComponents()) {
            if (child instanceof JTabbedPane tabs) {
                for (int i = 0; i < tabs.getTabCount(); i++) {
                    if (tabs.getTitleAt(i).equals(judul)) {
                        tabs.setSelectedIndex(i);
                        return;
                    }
                }
            }
            if (child instanceof Container container) pilihTab(container, judul);
        }
    }
}
