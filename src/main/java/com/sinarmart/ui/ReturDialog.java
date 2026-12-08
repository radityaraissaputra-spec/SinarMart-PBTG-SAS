package com.sinarmart.ui;

import com.sinarmart.model.DetailTransaksi;
import com.sinarmart.model.Retur;
import com.sinarmart.model.TindakanRetur;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class ReturDialog extends JDialog {
    private final AplikasiKasir app;
    private final Transaksi transaksi;
    private final List<String> kodeBarang = new ArrayList<>();
    private final JComboBox<String> barang = new JComboBox<>();
    private final JSpinner jumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JCheckBox layak = new JCheckBox("Barang masih layak jual (stok dikembalikan)");
    private final JComboBox<String> tindakan = new JComboBox<>(new String[]{"Uang kembali", "Tukar barang"});
    private final JTextField alasan = Theme.field();
    private final JLabel pesan = new JLabel(" ");

    public ReturDialog(Frame owner, AplikasiKasir app, Transaksi transaksi) {
        super(owner, "Ajukan Retur " + transaksi.getNomor(), Dialog.ModalityType.APPLICATION_MODAL);
        this.app = app;
        this.transaksi = transaksi;
        setSize(520, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Theme.BACKGROUND);
        isi.setBorder(Theme.padding(20, 24, 18, 24));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.subtitle("Ajukan Retur Barang"), BorderLayout.NORTH);
        header.add(Theme.muted("Maksimal 2 hari setelah pembelian. Retur menunggu persetujuan pemilik."), BorderLayout.CENTER);
        isi.add(header, BorderLayout.NORTH);

        JPanel form = Theme.card(new GridLayout(0, 1, 0, 10));
        for (DetailTransaksi d : transaksi.getDetail()) {
            kodeBarang.add(d.getKode());
            barang.addItem(d.getKode() + " - " + d.getNama() + " (" + d.getJumlah() + "x)");
        }
        barang.addActionListener(e -> perbaruiMaks());
        perbaruiMaks();
        form.add(Ui.fieldGroup("Barang", barang));
        form.add(Ui.fieldGroup("Jumlah diretur", jumlah));
        form.add(Ui.fieldGroup("Tindakan", tindakan));
        form.add(layak);
        form.add(Ui.fieldGroup("Alasan / kondisi barang", alasan));
        JLabel info = Theme.muted("Barang rusak tidak masuk stok dan dicatat sebagai kerugian. Stok hanya kembali setelah pemilik menyetujui.");
        form.add(info);
        pesan.setForeground(Theme.DANGER);
        pesan.setFont(Theme.FONT_SMALL);
        form.add(pesan);
        isi.add(form, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton batal = Theme.secondary("Batal");
        batal.addActionListener(e -> dispose());
        JButton proses = Theme.primary("Ajukan Retur");
        proses.addActionListener(e -> proses());
        aksi.add(batal);
        aksi.add(proses);
        isi.add(aksi, BorderLayout.SOUTH);

        add(isi, BorderLayout.CENTER);
        getRootPane().setDefaultButton(proses);
        layak.setSelected(true);
        layak.setOpaque(false);
    }

    public void tampil() {
        setVisible(true);
    }

    private void perbaruiMaks() {
        int idx = barang.getSelectedIndex();
        if (idx < 0) return;
        DetailTransaksi d = transaksi.cariDetail(kodeBarang.get(idx));
        if (d != null) {
            int max = d.getJumlah();
            jumlah.setModel(new SpinnerNumberModel(1, 1, max, 1));
        }
    }

    private void proses() {
        int idx = barang.getSelectedIndex();
        if (idx < 0) return;
        try {
            TindakanRetur pilihan = tindakan.getSelectedIndex() == 1
                    ? TindakanRetur.TUKAR_BARANG : TindakanRetur.UANG_KEMBALI;
            Retur r = app.ajukanRetur(transaksi.getNomor(), kodeBarang.get(idx),
                    (Integer) jumlah.getValue(), layak.isSelected(), alasan.getText(), pilihan);
            Ui.sukses(this, "Retur diajukan dengan nomor " + r.getNomor()
                    + ".\nMenunggu persetujuan pemilik."
                    + (r.isLayakJual() ? "\nJika disetujui, stok bertambah " + r.getJumlah() + "."
                    : "\nBarang dicatat sebagai kerugian, stok tidak bertambah."));
            dispose();
        } catch (RuntimeException e) {
            pesan.setText(e.getMessage());
        }
    }
}
