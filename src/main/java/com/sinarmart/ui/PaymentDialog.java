package com.sinarmart.ui;

import com.sinarmart.model.MetodeBayar;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import java.util.function.Consumer;

public class PaymentDialog extends JDialog {
    private final AplikasiKasir app;
    private final Transaksi draft;
    private final Consumer<Transaksi> onPaid;
    private final JComboBox<String> metode = Theme.combo("Tunai", "QRIS", "Transfer Bank");
    private final JTextField nominal = Theme.field();
    private final JLabel kembalian = new JLabel("Rp 0");
    private final JLabel pesan = new JLabel(" ");
    private final JLabel totalLabel = new JLabel();
    private final JButton bayar = Theme.primary("Bayar & Simpan");

    public PaymentDialog(Frame owner, AplikasiKasir app, Consumer<Transaksi> onPaid) {
        super(owner, "Pembayaran", Dialog.ModalityType.APPLICATION_MODAL);
        this.app = app;
        this.draft = app.getDraft();
        this.onPaid = onPaid;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(520, 610);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel isi = new JPanel();
        isi.setLayout(new BorderLayout(0, 14));
        isi.setBackground(Theme.BACKGROUND);
        isi.setBorder(Theme.padding(20, 24, 18, 24));

        JPanel atas = new JPanel(new BorderLayout(0, 2));
        atas.setOpaque(false);
        atas.add(Theme.subtitle("Pembayaran"), BorderLayout.NORTH);
        atas.add(Theme.muted("Total transaksi: " + draft.totalItem() + " item"), BorderLayout.CENTER);
        isi.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel();
        tengah.setLayout(new javax.swing.BoxLayout(tengah, javax.swing.BoxLayout.Y_AXIS));
        tengah.setOpaque(false);

        JPanel totalCard = Theme.card(new BorderLayout());
        totalCard.setBackground(new Color(6, 78, 59));
        totalCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(6, 95, 70)),
                Theme.padding(16, 18, 16, 18)));
        JLabel kecil = new JLabel("TOTAL YANG HARUS DIBAYAR");
        kecil.setForeground(new Color(167, 243, 208));
        kecil.setFont(new Font("Segoe UI", Font.BOLD, 11));
        totalLabel.setText(Format.rupiah(draft.hitungTotal()));
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        totalCard.add(kecil, BorderLayout.NORTH);
        totalCard.add(totalLabel, BorderLayout.CENTER);
        JLabel diskon = new JLabel("Subtotal " + Format.rupiah(draft.hitungSubtotal())
                + "  •  Diskon " + Format.rupiah(draft.hitungDiskon()));
        diskon.setForeground(new Color(209, 250, 229));
        diskon.setFont(Theme.FONT_SMALL);
        totalCard.add(diskon, BorderLayout.SOUTH);
        tengah.add(totalCard);
        tengah.add(javax.swing.Box.createVerticalStrut(16));

        JPanel form = Theme.card(new GridLayout(0, 1, 0, 10));
        form.add(Ui.fieldGroup("Metode pembayaran", metode));
        form.add(Ui.fieldGroup("Nominal diterima", nominal));
        JPanel cepat = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        cepat.setOpaque(false);
        JButton pas = kecil("Uang pas");
        JButton lima = kecil("50.000");
        JButton seratus = kecil("100.000");
        pas.addActionListener(e -> nominal.setText(String.valueOf(draft.hitungTotal())));
        lima.addActionListener(e -> nominal.setText("50000"));
        seratus.addActionListener(e -> nominal.setText("100000"));
        cepat.add(pas);
        cepat.add(lima);
        cepat.add(seratus);
        form.add(cepat);

        JPanel barisKembali = new JPanel(new BorderLayout());
        barisKembali.setOpaque(false);
        JLabel labelKembali = Theme.bold("Kembalian");
        kembalian.setFont(new Font("Segoe UI", Font.BOLD, 22));
        kembalian.setForeground(Theme.EMERALD_DARK);
        barisKembali.add(labelKembali, BorderLayout.WEST);
        barisKembali.add(kembalian, BorderLayout.EAST);
        form.add(barisKembali);

        pesan.setForeground(Theme.DANGER);
        pesan.setFont(Theme.FONT_SMALL);
        form.add(pesan);
        tengah.add(form);

        isi.add(tengah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bawah.setOpaque(false);
        JButton batal = Theme.secondary("Batal");
        batal.addActionListener(e -> dispose());
        bayar.setPreferredSize(new Dimension(160, 42));
        bayar.addActionListener(e -> proses());
        bawah.add(batal);
        bawah.add(bayar);
        isi.add(bawah, BorderLayout.SOUTH);

        add(isi, BorderLayout.CENTER);

        metode.addActionListener(e -> modeBayar());
        nominal.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { hitung(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { hitung(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { hitung(); }
        });
        nominal.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                long n = Format.parseAngka(nominal.getText());
                if (n > 0) nominal.setText(String.valueOf(n));
                hitung();
            }
        });
        nominal.setText(String.valueOf(draft.hitungTotal()));
        modeBayar();
        getRootPane().setDefaultButton(bayar);
    }

    public void tampil() {
        setVisible(true);
    }

    private JButton kecil(String teks) {
        JButton b = new JButton(teks);
        b.setFont(Theme.FONT_SMALL);
        b.setBackground(new Color(241, 245, 249));
        b.setForeground(Theme.TEXT);
        b.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        b.setFocusPainted(false);
        return b;
    }

    private MetodeBayar metodeTerpilih() {
        return switch (metode.getSelectedIndex()) {
            case 1 -> MetodeBayar.QRIS;
            case 2 -> MetodeBayar.TRANSFER;
            default -> MetodeBayar.TUNAI;
        };
    }

    private void modeBayar() {
        boolean tunai = metodeTerpilih() == MetodeBayar.TUNAI;
        if (!tunai) {
            nominal.setText(String.valueOf(draft.hitungTotal()));
        }
        nominal.setEnabled(tunai);
        hitung();
    }

    private void hitung() {
        long n = Format.parseAngka(nominal.getText());
        long kembali = app.previewKembalian(metodeTerpilih(), n);
        kembalian.setText(Format.rupiah(kembali));
        if (n > 0 && n < draft.hitungTotal()) {
            kembalian.setText("Kurang " + Format.rupiah(draft.hitungTotal() - n));
            kembalian.setForeground(Theme.DANGER);
        } else {
            kembalian.setForeground(Theme.EMERALD_DARK);
        }
        pesan.setText(" ");
    }

    private void proses() {
        long n = Format.parseAngka(nominal.getText());
        try {
            Transaksi hasil = app.bayar(metodeTerpilih(), n);
            dispose();
            onPaid.accept(hasil);
        } catch (RuntimeException e) {
            pesan.setText(e.getMessage());
        }
    }
}
