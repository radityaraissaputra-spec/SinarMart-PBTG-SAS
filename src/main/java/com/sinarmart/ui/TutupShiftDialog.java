package com.sinarmart.ui;

import com.sinarmart.model.Shift;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;

public class TutupShiftDialog extends JDialog {
    private final AplikasiKasir app;
    private final Shift shift;
    private final long expected;
    private final JTextField fisik = Theme.field();
    private final JLabel selisih = new JLabel("Rp 0");
    private final JLabel pesan = new JLabel(" ");
    private final JPanel root = new JPanel(new BorderLayout());

    public TutupShiftDialog(Frame owner, AplikasiKasir app) {
        super(owner, "Tutup Shift", Dialog.ModalityType.APPLICATION_MODAL);
        this.app = app;
        this.shift = app.getShiftAktif();
        if (shift == null) throw new IllegalStateException("Tidak ada shift aktif.");
        this.expected = app.expectedCash(shift);
        setSize(540, 650);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BACKGROUND);
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(Theme.padding(22, 24, 20, 24));
        add(root);
        tampilkanForm();
    }

    public void tampil() {
        setVisible(true);
    }

    private void tampilkanForm() {
        root.removeAll();
        JPanel isi = new JPanel();
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.subtitle("Tutup Shift"), BorderLayout.NORTH);
        header.add(Theme.muted("Hitung uang fisik di laci. Rekap yang ditutup tidak dapat diubah."), BorderLayout.CENTER);
        isi.add(header);
        isi.add(javax.swing.Box.createVerticalStrut(16));

        JPanel stat = new JPanel(new GridLayout(0, 1, 0, 8));
        stat.setOpaque(false);
        stat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                Theme.padding(14, 16, 14, 16)));
        stat.setBackground(Theme.CARD);
        stat.add(baris("Modal awal", Format.rupiah(shift.getModalAwal())));
        stat.add(baris("Penjualan tunai", Format.rupiah(app.totalPenjualanTunai(shift))));
        stat.add(baris("Uang seharusnya", Format.rupiah(expected), true));
        stat.add(Theme.muted("Modal awal + penjualan tunai pada shift ini."));
        isi.add(stat);
        isi.add(javax.swing.Box.createVerticalStrut(15));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setOpaque(false);
        form.add(Ui.fieldGroup("Uang fisik di laci (Rp)", fisik));

        JPanel selisihPanel = new JPanel(new BorderLayout());
        selisihPanel.setOpaque(false);
        selisihPanel.add(Theme.bold("Selisih kas"), BorderLayout.WEST);
        selisih.setFont(new Font("Segoe UI", Font.BOLD, 24));
        selisih.setForeground(Theme.EMERALD_DARK);
        selisihPanel.add(selisih, BorderLayout.EAST);
        form.add(selisihPanel);

        JPanel bantuan = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bantuan.setOpaque(false);
        JButton pas = Theme.secondary("Isi uang seharusnya");
        pas.addActionListener(e -> fisik.setText(String.valueOf(expected)));
        bantuan.add(pas);
        form.add(bantuan);

        pesan.setForeground(Theme.DANGER);
        pesan.setFont(Theme.FONT_SMALL);
        form.add(pesan);
        isi.add(form);
        isi.add(javax.swing.Box.createVerticalStrut(16));

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton batal = Theme.secondary("Batal");
        batal.addActionListener(e -> dispose());
        JButton tutup = Theme.danger("Tutup & Kunci Shift");
        tutup.addActionListener(e -> proses());
        aksi.add(batal);
        aksi.add(tutup);
        isi.add(aksi);

        root.add(isi, BorderLayout.NORTH);
        fisik.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { hitung(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { hitung(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { hitung(); }
        });
        fisik.setText(String.valueOf(expected));
        hitung();
        root.revalidate();
        root.repaint();
    }

    private void hitung() {
        long n = Format.parseAngka(fisik.getText());
        long d = n - expected;
        if (d == 0) {
            selisih.setText("Rp 0");
            selisih.setForeground(Theme.EMERALD_DARK);
        } else {
            selisih.setText((d > 0 ? "+" : "-") + Format.rupiah(Math.abs(d)));
            selisih.setForeground(d > 0 ? Theme.WARNING : Theme.DANGER);
        }
        pesan.setText(" ");
    }

    private void proses() {
        long n = Format.parseAngka(fisik.getText());
        if (!Ui.konfirmasi(this, "Tutup shift sekarang? Rekap shift akan terkunci dan tidak dapat diubah.")) return;
        try {
            Shift hasil = app.tutupShift(n);
            tampilkanHasil(hasil);
        } catch (RuntimeException e) {
            pesan.setText(e.getMessage());
        }
    }

    private void tampilkanHasil(Shift hasil) {
        root.removeAll();
        JPanel isi = new JPanel();
        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        JLabel badge = Ui.badge("SHIFT TERKUNCI", Theme.EMERALD_DARK);
        badge.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(badge);
        isi.add(javax.swing.Box.createVerticalStrut(12));
        JLabel judul = Theme.title("Shift ditutup");
        judul.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(judul);
        isi.add(javax.swing.Box.createVerticalStrut(4));
        JLabel sub = Theme.muted("Rekap tersimpan dan tidak dapat diubah.");
        sub.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(sub);
        isi.add(javax.swing.Box.createVerticalStrut(18));

        JPanel rincian = new JPanel(new GridLayout(0, 1, 0, 10));
        rincian.setOpaque(false);
        rincian.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                Theme.padding(16, 18, 16, 18)));
        rincian.setBackground(Theme.CARD);
        rincian.add(baris("ID shift", hasil.getId()));
        rincian.add(baris("Kasir", hasil.getKasir()));
        rincian.add(baris("Modal awal", Format.rupiah(hasil.getModalAwal())));
        rincian.add(baris("Penjualan tunai", Format.rupiah(hasil.getPenjualanTunai())));
        rincian.add(baris("Uang seharusnya", Format.rupiah(hasil.getExpectedCash())));
        rincian.add(baris("Uang fisik", Format.rupiah(hasil.getUangFisik())));
        rincian.add(baris("Selisih", (hasil.getSelisih() > 0 ? "+" : hasil.getSelisih() < 0 ? "-" : "")
                + Format.rupiah(Math.abs(hasil.getSelisih())), true));
        isi.add(rincian);
        isi.add(javax.swing.Box.createVerticalStrut(16));

        JLabel catatan;
        if (hasil.getSelisih() == 0) {
            catatan = new JLabel("Kas cocok. Tidak ada selisih.");
            catatan.setForeground(Theme.EMERALD_DARK);
        } else {
            catatan = new JLabel("<html>Selisih kas tercatat. Jelaskan penyebabnya kepada pemilik.<br>"
                    + "Catatan pengambilan uang tanpa bukti tidak boleh dianggap sebagai pengeluaran sah.</html>");
            catatan.setForeground(Theme.WARNING);
        }
        catatan.setFont(Theme.FONT_SMALL);
        catatan.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(catatan);
        isi.add(javax.swing.Box.createVerticalStrut(18));

        JButton selesai = Theme.primary("Selesai");
        selesai.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        selesai.addActionListener(e -> dispose());
        isi.add(selesai);
        root.add(isi, BorderLayout.NORTH);
        root.revalidate();
        root.repaint();
    }

    private JPanel baris(String label, String nilai) {
        return baris(label, nilai, false);
    }

    private JPanel baris(String label, String nilai, boolean besar) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Theme.muted(label), BorderLayout.WEST);
        JLabel v = new JLabel(nilai);
        v.setFont(besar ? new Font("Segoe UI", Font.BOLD, 18) : Theme.FONT_BOLD);
        v.setForeground(besar ? Theme.EMERALD_DARK : Theme.TEXT);
        p.add(v, BorderLayout.EAST);
        return p;
    }
}

