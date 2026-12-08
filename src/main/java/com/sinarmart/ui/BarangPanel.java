package com.sinarmart.ui;

import com.sinarmart.model.Barang;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BarangPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final JTextField cari = Theme.field();
    private final DefaultTableModel model = Ui.model("Kode", "Nama", "Kategori", "Satuan",
            "Harga Beli", "Harga Jual", "Stok", "Min", "Status");
    private final JTable tabel = Ui.table(model);

    public BarangPanel(AplikasiKasir app) {
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        setBorder(Theme.padding(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.header("Data Barang", "Kelola harga, stok, batas minimum, dan status barang."), BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        aksi.setOpaque(false);
        JButton tambah = Theme.primary("Tambah Barang");
        tambah.addActionListener(e -> bukaDialog(null));
        JButton edit = Theme.secondary("Edit");
        edit.addActionListener(e -> editTerpilih());
        JButton stok = Theme.secondary("Tambah Stok");
        stok.addActionListener(e -> tambahStok());
        JButton status = Theme.secondary("Aktif / Nonaktif");
        status.addActionListener(e -> ubahStatus());
        aksi.add(tambah);
        aksi.add(edit);
        aksi.add(stok);
        aksi.add(status);
        header.add(aksi, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel card = Theme.card(new BorderLayout(0, 10));
        JPanel barisCari = new JPanel(new BorderLayout(8, 0));
        barisCari.setOpaque(false);
        cari.setToolTipText("Cari kode, nama, atau kategori.");
        barisCari.add(cari, BorderLayout.CENTER);
        barisCari.add(Theme.muted("Dobel-klik baris untuk mengedit"), BorderLayout.EAST);
        card.add(barisCari, BorderLayout.NORTH);
        Ui.lebarKolom(tabel, 80, 185, 120, 70, 100, 100, 55, 55, 80);
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editTerpilih();
            }
        });
        card.add(Theme.scroll(tabel), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshData(); }
            public void removeUpdate(DocumentEvent e) { refreshData(); }
            public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        for (Barang b : app.cariBarang(cari.getText(), false)) {
            model.addRow(new Object[]{
                    b.getKode(), b.getNama(), b.getKategori(), b.getSatuan(),
                    Format.rupiah(b.getHargaBeli()), Format.rupiah(b.getHargaJual()),
                    b.getStok() + (b.stokMenipis() ? " !" : ""), b.getStokMinimum(),
                    b.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
    }

    private Barang terpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) return null;
        int modelRow = tabel.convertRowIndexToModel(row);
        String kode = String.valueOf(model.getValueAt(modelRow, 0));
        return app.cariBarang(kode).orElse(null);
    }

    private void bukaDialog(Barang b) {
        new BarangDialog(Ui.frameOf(this), app, b, this::refreshData).tampil();
    }

    private void editTerpilih() {
        Barang b = terpilih();
        if (b == null) {
            Ui.info(this, "Pilih barang terlebih dahulu.");
            return;
        }
        bukaDialog(b);
    }

    private void tambahStok() {
        Barang b = terpilih();
        if (b == null) {
            Ui.info(this, "Pilih barang terlebih dahulu.");
            return;
        }
        String input = JOptionPane.showInputDialog(this,
                "Jumlah stok masuk untuk " + b.getNama() + ":", "Tambah Stok", JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;
        try {
            long jumlah = Format.parseAngka(input);
            if (jumlah <= 0) throw new IllegalArgumentException("Jumlah stok harus lebih dari 0.");
            app.tambahStok(b.getKode(), jumlah);
            refreshData();
            Ui.sukses(this, "Stok " + b.getNama() + " bertambah " + jumlah + ".");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void ubahStatus() {
        Barang b = terpilih();
        if (b == null) {
            Ui.info(this, "Pilih barang terlebih dahulu.");
            return;
        }
        try {
            if (b.isAktif()) {
                if (!Ui.konfirmasi(this, "Nonaktifkan " + b.getNama() + "? Barang tidak dihapus dan riwayat tetap aman.")) return;
                app.nonaktifkanBarang(b.getKode());
            } else {
                app.aktifkanBarang(b.getKode());
            }
            refreshData();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
