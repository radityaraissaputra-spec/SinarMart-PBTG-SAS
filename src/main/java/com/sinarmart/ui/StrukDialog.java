package com.sinarmart.ui;

import com.sinarmart.model.Struk;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.IOException;
import java.nio.file.Path;

public class StrukDialog extends JDialog {
    private final AplikasiKasir app;
    private final Transaksi transaksi;
    private final JTextArea area = new JTextArea();

    public StrukDialog(Frame owner, AplikasiKasir app, Transaksi transaksi) {
        super(owner, "Struk " + transaksi.getNomor(), Dialog.ModalityType.APPLICATION_MODAL);
        this.app = app;
        this.transaksi = transaksi;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(540, 690);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel atas = new JPanel(new BorderLayout(0, 3));
        atas.setBackground(Theme.BACKGROUND);
        atas.setBorder(Theme.padding(18, 22, 10, 22));
        atas.add(Theme.subtitle("Pratinjau Struk"), BorderLayout.NORTH);
        atas.add(Theme.muted("Transaksi " + transaksi.getNomor() + "  •  Total "
                + Format.rupiah(transaksi.hitungTotal())), BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        area.setFont(Theme.MONO);
        area.setEditable(false);
        area.setBackground(Color.WHITE);
        area.setBorder(Theme.padding(16, 18, 16, 18));
        area.setText(new Struk(transaksi).render());
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBackground(Theme.BACKGROUND);
        tengah.setBorder(Theme.padding(0, 22, 0, 22));
        tengah.add(scroll, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setBackground(Theme.BACKGROUND);
        bawah.setBorder(Theme.padding(12, 22, 18, 22));
        JLabel catatan = Theme.muted("Struk dibuat sekali saat pembayaran. Simpan sebagai .txt atau cetak.");
        bawah.add(catatan, BorderLayout.NORTH);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        JButton simpan = Theme.primary("Simpan .txt");
        JButton cetak = Theme.secondary("Cetak");
        JButton tutup = Theme.secondary("Tutup");
        simpan.addActionListener(e -> simpan());
        cetak.addActionListener(e -> cetak());
        tutup.addActionListener(e -> dispose());
        tombol.add(cetak);
        tombol.add(simpan);
        tombol.add(tutup);
        bawah.add(tombol, BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(simpan);
    }

    public void tampil() {
        setVisible(true);
    }

    private void simpan() {
        try {
            Path path = app.simpanStruk(transaksi);
            transaksi.tandaiStrukDicetak();
            Ui.sukses(this, "Struk disimpan:\n" + path);
        } catch (IOException e) {
            Ui.error(this, "Gagal menyimpan struk: " + e.getMessage());
        }
    }

    private void cetak() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g = (Graphics2D) graphics;
            g.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            g.setFont(new Font("Consolas", Font.PLAIN, 9));
            String[] lines = new Struk(transaksi).render().split("\n");
            int y = 14;
            for (String line : lines) {
                g.drawString(line, 8, y);
                y += 12;
            }
            return Printable.PAGE_EXISTS;
        });
        if (!job.printDialog()) return;
        try {
            job.print();
        } catch (PrinterException e) {
            Ui.error(this, "Gagal mencetak: " + e.getMessage());
        }
    }
}
