package com.sinarmart.ui;

import com.sinarmart.model.Barang;
import com.sinarmart.model.DetailPenerimaan;
import com.sinarmart.model.Pemasok;
import com.sinarmart.model.Penerimaan;
import com.sinarmart.model.StatusBayar;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PenerimaanDialog extends JDialog {
    private final AplikasiKasir app;
    private final JTextField noFaktur = Theme.field();
    private final JComboBox<Pemasok> pemasok = new JComboBox<>();
    private final JTextField tanggal = Theme.field();
    private final JComboBox<String> statusBayar = new JComboBox<>(new String[]{"Tunai", "Utang"});
    private final JTextField jatuhTempo = Theme.field();
    private final JComboBox<Barang> barang = new JComboBox<>();
    private final JSpinner jumlahFaktur = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JSpinner jumlahBaik = new JSpinner(new SpinnerNumberModel(1, 0, 9999, 1));
    private final JTextField catatan = Theme.field();
    private final DefaultTableModel model = Ui.model("Kode", "Barang", "Faktur", "Baik", "Rusak", "Catatan");
    private final JTable tabel = Ui.table(model);
    private final JLabel pesan = new JLabel(" ");
    private final Map<String, Barang> petaBarang = new LinkedHashMap<>();

    public PenerimaanDialog(Frame owner, AplikasiKasir app) {
        super(owner, "Catat Penerimaan Barang", Dialog.ModalityType.APPLICATION_MODAL);
        this.app = app;
        setSize(880, 700);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Theme.BACKGROUND);
        isi.setBorder(Theme.padding(18, 22, 16, 22));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.subtitle("Catat Penerimaan Barang"), BorderLayout.NORTH);
        header.add(Theme.muted("Stok belum bertambah sampai pemilik menyetujui hasil pemeriksaan."), BorderLayout.CENTER);
        isi.add(header, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);
        tengah.add(formFaktur(), BorderLayout.NORTH);
        tengah.add(formDetail(), BorderLayout.CENTER);
        isi.add(tengah, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton batal = Theme.secondary("Batal");
        batal.addActionListener(e -> dispose());
        JButton simpan = Theme.primary("Simpan Penerimaan");
        simpan.addActionListener(e -> simpan());
        aksi.add(batal);
        aksi.add(simpan);
        isi.add(aksi, BorderLayout.SOUTH);

        add(isi, BorderLayout.CENTER);
        getRootPane().setDefaultButton(simpan);

        for (Pemasok p : app.daftarPemasok()) pemasok.addItem(p);
        for (Barang b : app.barangAktif()) {
            petaBarang.put(b.getKode(), b);
            barang.addItem(b);
        }
        tanggal.setText(LocalDate.now().toString());
        jatuhTempo.setText(LocalDate.now().plusDays(14).toString());
        statusBayar.addActionListener(e -> jatuhTempo.setEnabled(statusBayar.getSelectedIndex() == 1));
        jatuhTempo.setEnabled(false);
    }

    public void tampil() {
        setVisible(true);
    }

    private JPanel formFaktur() {
        JPanel card = Theme.card(new GridLayout(0, 3, 12, 10));
        card.add(Ui.fieldGroup("Nomor faktur", noFaktur));
        card.add(Ui.fieldGroup("Pemasok", pemasok));
        card.add(Ui.fieldGroup("Tanggal (yyyy-MM-dd)", tanggal));
        card.add(Ui.fieldGroup("Status bayar", statusBayar));
        card.add(Ui.fieldGroup("Jatuh tempo (yyyy-MM-dd)", jatuhTempo));
        JLabel info = Theme.muted("Pembayaran utang wajib memiliki jatuh tempo.");
        card.add(info);
        return card;
    }

    private JPanel formDetail() {
        JPanel card = Theme.card(new BorderLayout(0, 10));
        card.add(Theme.bold("Rincian barang datang"), BorderLayout.NORTH);

        JPanel baris = new JPanel(new GridLayout(0, 5, 8, 8));
        baris.setOpaque(false);
        baris.add(Ui.fieldGroup("Barang", barang));
        baris.add(Ui.fieldGroup("Jumlah faktur", jumlahFaktur));
        baris.add(Ui.fieldGroup("Jumlah baik", jumlahBaik));
        baris.add(Ui.fieldGroup("Catatan", catatan));
        JButton tambah = Theme.secondary("Tambah Baris");
        tambah.addActionListener(e -> tambahBaris());
        JPanel aksiTambah = new JPanel(new BorderLayout());
        aksiTambah.setOpaque(false);
        aksiTambah.add(tambah, BorderLayout.SOUTH);
        baris.add(aksiTambah);
        card.add(baris, BorderLayout.NORTH);

        Ui.lebarKolom(tabel, 70, 220, 60, 60, 60, 220);
        card.add(Theme.scroll(tabel), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JButton hapus = Theme.secondary("Hapus Baris");
        hapus.addActionListener(e -> hapusBaris());
        bawah.add(hapus, BorderLayout.WEST);
        pesan.setForeground(Theme.DANGER);
        pesan.setFont(Theme.FONT_SMALL);
        bawah.add(pesan, BorderLayout.CENTER);
        card.add(bawah, BorderLayout.SOUTH);
        return card;
    }

    private void tambahBaris() {
        Barang b = (Barang) barang.getSelectedItem();
        if (b == null) {
            pesan.setText("Pilih barang terlebih dahulu.");
            return;
        }
        int faktur = (Integer) jumlahFaktur.getValue();
        int baik = (Integer) jumlahBaik.getValue();
        if (baik > faktur) {
            pesan.setText("Jumlah baik tidak boleh melebihi jumlah faktur.");
            return;
        }
        model.addRow(new Object[]{
                b.getKode(), b.getNama(), faktur, baik, faktur - baik,
                catatan.getText().isBlank() ? "-" : catatan.getText().trim()
        });
        pesan.setText(" ");
        catatan.setText("");
    }

    private void hapusBaris() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            pesan.setText("Pilih baris yang akan dihapus.");
            return;
        }
        model.removeRow(tabel.convertRowIndexToModel(row));
    }

    private void simpan() {
        try {
            if (model.getRowCount() == 0) throw new IllegalArgumentException("Tambahkan minimal satu baris barang.");
            Pemasok p = (Pemasok) pemasok.getSelectedItem();
            if (p == null) throw new IllegalArgumentException("Pemasok belum tersedia.");
            LocalDate tgl = LocalDate.parse(tanggal.getText().trim());
            StatusBayar bayar = statusBayar.getSelectedIndex() == 1 ? StatusBayar.UTANG : StatusBayar.TUNAI;
            LocalDate tempo = bayar == StatusBayar.UTANG ? LocalDate.parse(jatuhTempo.getText().trim()) : null;

            List<DetailPenerimaan> detail = new ArrayList<>();
            for (int i = 0; i < model.getRowCount(); i++) {
                String kode = String.valueOf(model.getValueAt(i, 0));
                Barang b = petaBarang.get(kode);
                if (b == null) throw new IllegalArgumentException("Barang tidak ditemukan: " + kode);
                detail.add(new DetailPenerimaan(b,
                        Integer.parseInt(String.valueOf(model.getValueAt(i, 2))),
                        Integer.parseInt(String.valueOf(model.getValueAt(i, 3))),
                        Integer.parseInt(String.valueOf(model.getValueAt(i, 4))),
                        String.valueOf(model.getValueAt(i, 5))));
            }
            Penerimaan hasil = app.catatPenerimaan(noFaktur.getText(), p.id(), tgl, bayar, tempo, detail);
            Ui.sukses(this, "Penerimaan " + hasil.getNoFaktur() + " dicatat.\n"
                    + "Status: " + hasil.getStatus().getLabel()
                    + ". Stok belum bertambah sampai pemilik menyetujui.");
            dispose();
        } catch (RuntimeException e) {
            pesan.setText(e.getMessage());
        }
    }
}
