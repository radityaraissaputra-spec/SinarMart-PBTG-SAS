package com.sinarmart.ui;

import com.sinarmart.model.Pemasok;
import com.sinarmart.service.AplikasiKasir;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Kelola pemasok: tambah, ubah, dan hapus data pemasok.
 * Padanan use case "Kelola Pemasok" pada diagram dan tabel {@code pemasok}.
 */
public class PemasokPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final DefaultTableModel model = Ui.model("ID Pemasok", "Nama", "Kontak");
    private final JTable tabel = Ui.table(model);
    private final JTextField id = Theme.field();
    private final JTextField nama = Theme.field();
    private final JTextField kontak = Theme.field();
    private final JButton simpan = Theme.primary("Tambah");
    private final JButton ubah = Theme.secondary("Simpan Perubahan");
    private final JButton hapus = Theme.danger("Hapus");
    private final JButton bersih = Theme.ghost("Bersihkan");

    public PemasokPanel(AplikasiKasir app) {
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        setBorder(Theme.padding(22, 24, 22, 24));

        add(Ui.header("Kelola Pemasok",
                "Pemilik dan admin gudang mengelola data pemasok yang dipakai pada penerimaan barang."), BorderLayout.NORTH);

        JPanel card = Theme.card(new BorderLayout(0, 12));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiForm();
        });
        Ui.lebarKolom(tabel, 160, 340, 300);
        card.add(Theme.scroll(tabel), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(1, 3, 10, 0));
        form.setOpaque(false);
        form.add(Ui.fieldGroup("ID Pemasok", id));
        form.add(Ui.fieldGroup("Nama Pemasok", nama));
        form.add(Ui.fieldGroup("Kontak", kontak));
        card.add(form, BorderLayout.NORTH);

        simpan.addActionListener(e -> tambah());
        ubah.addActionListener(e -> ubah());
        hapus.addActionListener(e -> hapus());
        bersih.addActionListener(e -> bersihkan());
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(bersih);
        aksi.add(hapus);
        aksi.add(ubah);
        aksi.add(simpan);
        card.add(aksi, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        String terpilih = idTerpilih();
        model.setRowCount(0);
        for (Pemasok p : app.daftarPemasok()) {
            model.addRow(new Object[]{p.id(), p.nama(), p.kontak()});
        }
        if (terpilih != null) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (terpilih.equalsIgnoreCase(String.valueOf(model.getValueAt(i, 0)))) {
                    tabel.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
        aturTombol();
    }

    private String idTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) return null;
        return String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(row), 0));
    }

    private void isiForm() {
        int row = tabel.getSelectedRow();
        if (row >= 0) {
            id.setText(String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(row), 0)));
            nama.setText(String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(row), 1)));
            kontak.setText(String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(row), 2)));
        }
        aturTombol();
    }

    private void aturTombol() {
        boolean ada = tabel.getSelectedRow() >= 0;
        simpan.setEnabled(!ada);
        ubah.setEnabled(ada);
        hapus.setEnabled(ada);
        id.setEditable(!ada);
    }

    private void tambah() {
        try {
            Pemasok p = app.tambahPemasok(id.getText(), nama.getText(), kontak.getText());
            bersihkan();
            refreshData();
            Ui.sukses(this, "Pemasok " + p.id() + " - " + p.nama() + " ditambahkan.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void ubah() {
        String kode = idTerpilih();
        if (kode == null) return;
        try {
            app.ubahPemasok(kode, nama.getText(), kontak.getText());
            refreshData();
            Ui.sukses(this, "Pemasok " + kode + " diperbarui.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void hapus() {
        String kode = idTerpilih();
        if (kode == null) return;
        if (!Ui.konfirmasi(this, "Hapus pemasok " + kode + "?\nPemasok yang sudah dipakai penerimaan tidak dapat dihapus.")) {
            return;
        }
        try {
            app.hapusPemasok(kode);
            bersihkan();
            refreshData();
            Ui.sukses(this, "Pemasok " + kode + " dihapus.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void bersihkan() {
        tabel.clearSelection();
        id.setText("");
        nama.setText("");
        kontak.setText("");
        id.setEditable(true);
        aturTombol();
    }
}
