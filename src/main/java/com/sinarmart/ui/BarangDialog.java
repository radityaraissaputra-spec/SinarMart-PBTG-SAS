package com.sinarmart.ui;

import com.sinarmart.model.Barang;
import com.sinarmart.model.Peran;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

public class BarangDialog extends JDialog {
    private final AplikasiKasir app;
    private final Barang existing;
    private final Runnable onSimpan;
    private final JTextField kode = Theme.field();
    private final JTextField nama = Theme.field();
    private final JTextField kategori = Theme.field();
    private final JTextField satuan = Theme.field();
    private final JTextField hargaBeli = Theme.field();
    private final JTextField hargaJual = Theme.field();
    private final JTextField stok = Theme.field();
    private final JTextField stokMinimum = Theme.field();
    private final JCheckBox setujui = new JCheckBox("Pemilik menyetujui harga jual di bawah harga beli");
    private final JLabel pesan = new JLabel(" ");

    public BarangDialog(Frame owner, AplikasiKasir app, Barang existing, Runnable onSimpan) {
        super(owner, existing == null ? "Tambah Barang" : "Edit Barang", Dialog.ModalityType.APPLICATION_MODAL);
        this.app = app;
        this.existing = existing;
        this.onSimpan = onSimpan;
        setSize(580, 660);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Theme.BACKGROUND);
        isi.setBorder(Theme.padding(20, 24, 18, 24));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.subtitle(existing == null ? "Barang Baru" : "Edit Barang"), BorderLayout.NORTH);
        header.add(Theme.muted("Harga jual tidak boleh lebih rendah dari harga beli kecuali disetujui pemilik."), BorderLayout.CENTER);
        isi.add(header, BorderLayout.NORTH);

        JPanel form = Theme.card(new GridLayout(0, 2, 12, 10));
        form.add(Ui.fieldGroup("Kode / barcode *", kode));
        form.add(Ui.fieldGroup("Nama barang *", nama));
        form.add(Ui.fieldGroup("Kategori", kategori));
        form.add(Ui.fieldGroup("Satuan", satuan));
        form.add(Ui.fieldGroup("Harga beli (Rp)", hargaBeli));
        form.add(Ui.fieldGroup("Harga jual (Rp)", hargaJual));
        form.add(Ui.fieldGroup("Stok awal", stok));
        form.add(Ui.fieldGroup("Stok minimum", stokMinimum));
        setujui.setOpaque(false);
        setujui.setFont(Theme.FONT_SMALL);
        if (app.getPengguna() == null || app.getPengguna().peran() != Peran.PEMILIK) {
            setujui.setVisible(false);
        }
        form.add(setujui);
        pesan.setForeground(Theme.DANGER);
        pesan.setFont(Theme.FONT_SMALL);
        form.add(pesan);
        isi.add(form, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton batal = Theme.secondary("Batal");
        batal.addActionListener(e -> dispose());
        JButton simpan = Theme.primary("Simpan");
        simpan.addActionListener(e -> simpan());
        aksi.add(batal);
        aksi.add(simpan);
        isi.add(aksi, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);

        if (existing != null) {
            kode.setText(existing.getKode());
            kode.setEnabled(false);
            nama.setText(existing.getNama());
            kategori.setText(existing.getKategori());
            satuan.setText(existing.getSatuan());
            hargaBeli.setText(String.valueOf(existing.getHargaBeli()));
            hargaJual.setText(String.valueOf(existing.getHargaJual()));
            stok.setText(String.valueOf(existing.getStok()));
            stok.setEnabled(false);
            stokMinimum.setText(String.valueOf(existing.getStokMinimum()));
            if (app.getPengguna() == null || app.getPengguna().peran() != Peran.PEMILIK) {
                hargaJual.setEnabled(false);
                setujui.setEnabled(false);
            }
        } else {
            kategori.setText("Umum");
            satuan.setText("pcs");
            stok.setText("0");
            stokMinimum.setText("0");
            hargaBeli.setText("0");
            hargaJual.setText("0");
        }
        getRootPane().setDefaultButton(simpan);
    }

    public void tampil() {
        setVisible(true);
    }

    private void simpan() {
        try {
            long beli = Format.parseAngka(hargaBeli.getText());
            long jual = Format.parseAngka(hargaJual.getText());
            long stokAwal = Format.parseAngka(stok.getText());
            long min = Format.parseAngka(stokMinimum.getText());
            if (existing == null) {
                app.tambahBarangBaru(kode.getText(), nama.getText(), kategori.getText(), satuan.getText(),
                        beli, jual, stokAwal, min);
            } else {
                app.ubahIdentitasBarang(existing.getKode(), nama.getText(), kategori.getText(),
                        satuan.getText(), min);
                if (app.getPengguna().peran() == Peran.PEMILIK) {
                    boolean approval = setujui.isSelected();
                    app.ubahHargaJual(existing.getKode(), jual, approval);
                    app.ubahHargaBeli(existing.getKode(), beli);
                } else {
                    app.ubahHargaBeli(existing.getKode(), beli);
                }
            }
            onSimpan.run();
            dispose();
        } catch (RuntimeException e) {
            pesan.setText(e.getMessage());
        }
    }
}
