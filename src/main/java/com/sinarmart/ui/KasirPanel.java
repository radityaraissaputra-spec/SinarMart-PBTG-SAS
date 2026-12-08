package com.sinarmart.ui;

import com.sinarmart.model.Barang;
import com.sinarmart.model.DetailTransaksi;
import com.sinarmart.model.Shift;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class KasirPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final JTextField cari = Theme.field();
    private final DefaultTableModel modelProduk = Ui.model("Kode", "Nama", "Kategori", "Harga", "Stok");
    private final DefaultTableModel modelKeranjang = Ui.model("Kode", "Nama", "Qty", "Harga", "Subtotal");
    private final JTable tabelProduk = Ui.table(modelProduk);
    private final JTable tabelKeranjang = Ui.table(modelKeranjang);
    private final JLabel labelShift = Theme.muted("Belum ada shift");
    private final JLabel labelSubtotal = new JLabel("Rp 0");
    private final JLabel labelDiskon = new JLabel("Rp 0");
    private final JLabel labelTotal = new JLabel("Rp 0");
    private final JLabel labelDraft = Theme.muted("Belum ada transaksi");
    private final JSpinner jumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JButton bayar = Theme.primary("Bayar");
    private final JButton tambah = Theme.primary("Tambah");

    public KasirPanel(AplikasiKasir app) {
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        setBorder(Theme.padding(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel kiri = Ui.header("Kasir", "Cari barang, atur keranjang, lalu proses pembayaran.");
        header.add(kiri, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        kanan.setOpaque(false);
        kanan.add(labelShift);
        JButton riwayat = Theme.secondary("Riwayat");
        riwayat.addActionListener(e -> new RiwayatDialog(Ui.frameOf(this), app).tampil());
        kanan.add(riwayat);
        header.add(kanan, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelProduk(), panelKeranjang());
        split.setBorder(null);
        split.setDividerSize(12);
        split.setResizeWeight(0.56);
        split.setBackground(Theme.BACKGROUND);
        add(split, BorderLayout.CENTER);
        javax.swing.SwingUtilities.invokeLater(() -> split.setDividerLocation(0.58));

        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { isiProduk(); }
            public void removeUpdate(DocumentEvent e) { isiProduk(); }
            public void changedUpdate(DocumentEvent e) { isiProduk(); }
        });
        cari.addActionListener(e -> {
            List<Barang> hasil = app.cariBarang(cari.getText(), true);
            if (hasil.size() == 1) {
                tambahBarang(hasil.get(0));
            } else if (hasil.isEmpty()) {
                Ui.error(this, "Barang dengan kata kunci tersebut tidak ditemukan.");
            }
        });
        cari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN && tabelProduk.getRowCount() > 0) {
                    tabelProduk.requestFocus();
                    tabelProduk.setRowSelectionInterval(0, 0);
                }
            }
        });
        tabelProduk.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) tambahTerpilih();
            }
        });
        tabelProduk.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) tambahTerpilih();
            }
        });
        tabelKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelKeranjang.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) hapusTerpilih();
            }
        });
        tambah.addActionListener(e -> tambahTerpilih());
        bayar.addActionListener(e -> bukaPembayaran());

        SwingUtilities.invokeLater(this::refreshData);
    }

    private JPanel panelProduk() {
        JPanel card = Theme.card(new BorderLayout(0, 10));
        JPanel atas = new JPanel(new BorderLayout(8, 0));
        atas.setOpaque(false);
        JPanel searchWrap = new JPanel(new BorderLayout(8, 0));
        searchWrap.setOpaque(false);
        cari.setToolTipText("Ketik kode atau nama barang, lalu Enter.");
        searchWrap.add(cari, BorderLayout.CENTER);
        atas.add(searchWrap, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        jumlah.setPreferredSize(new Dimension(65, 36));
        aksi.add(Theme.muted("Qty"));
        aksi.add(jumlah);
        aksi.add(tambah);
        atas.add(aksi, BorderLayout.SOUTH);

        card.add(atas, BorderLayout.NORTH);
        Theme.styleTable(tabelProduk);
        Ui.lebarKolom(tabelProduk, 80, 190, 110, 90, 60);
        tabelProduk.getColumnModel().getColumn(4).setCellRenderer(new StokRenderer());
        card.add(Theme.scroll(tabelProduk), BorderLayout.CENTER);

        JLabel info = Theme.muted("Dobel-klik atau tekan Enter untuk menambahkan barang ke keranjang.");
        info.setBorder(Theme.padding(6, 0, 0, 0));
        card.add(info, BorderLayout.SOUTH);
        return card;
    }

    private JPanel panelKeranjang() {
        JPanel card = Theme.card(new BorderLayout(0, 10));
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JLabel judul = Theme.subtitle("Keranjang");
        labelDraft.setHorizontalAlignment(SwingConstants.RIGHT);
        atas.add(judul, BorderLayout.WEST);
        atas.add(labelDraft, BorderLayout.EAST);
        card.add(atas, BorderLayout.NORTH);

        Ui.lebarKolom(tabelKeranjang, 65, 150, 45, 80, 95);
        card.add(Theme.scroll(tabelKeranjang), BorderLayout.CENTER);

        JPanel bawah = new JPanel();
        bawah.setLayout(new javax.swing.BoxLayout(bawah, javax.swing.BoxLayout.Y_AXIS));
        bawah.setOpaque(false);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        aksi.setOpaque(false);
        JButton plus = Theme.secondary("+1");
        JButton minus = Theme.secondary("-1");
        JButton hapus = Theme.danger("Batalkan item");
        plus.setPreferredSize(new Dimension(52, 34));
        minus.setPreferredSize(new Dimension(52, 34));
        plus.addActionListener(e -> ubahQty(1));
        minus.addActionListener(e -> ubahQty(-1));
        hapus.addActionListener(e -> hapusTerpilih());
        aksi.add(plus);
        aksi.add(minus);
        aksi.add(hapus);
        bawah.add(aksi);
        bawah.add(javax.swing.Box.createVerticalStrut(12));

        JPanel ringkasan = new JPanel();
        ringkasan.setLayout(new javax.swing.BoxLayout(ringkasan, javax.swing.BoxLayout.Y_AXIS));
        ringkasan.setOpaque(false);
        ringkasan.add(barisRingkasan("Subtotal", labelSubtotal, false));
        ringkasan.add(barisRingkasan("Diskon 5% (> Rp100.000)", labelDiskon, false));
        ringkasan.add(barisRingkasan("TOTAL", labelTotal, true));
        bawah.add(ringkasan);
        bawah.add(javax.swing.Box.createVerticalStrut(12));

        JPanel tombol = new JPanel(new GridLayout(1, 2, 8, 0));
        tombol.setOpaque(false);
        JButton kosong = Theme.secondary("Kosongkan");
        kosong.addActionListener(e -> kosongkan());
        bayar.setPreferredSize(new Dimension(140, 44));
        tombol.add(kosong);
        tombol.add(bayar);
        bawah.add(tombol);
        card.add(bawah, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refreshData() {
        isiProduk();
        isiKeranjang();
        Shift shift = app.getShiftAktif();
        if (shift == null) {
            labelShift.setText("Shift belum dibuka");
            labelShift.setForeground(Theme.DANGER);
        } else {
            labelShift.setText("Shift " + shift.getKasir() + " • " + Format.tanggalJam(shift.getWaktuBuka()));
            labelShift.setForeground(Theme.MUTED);
        }
    }

    private void isiProduk() {
        modelProduk.setRowCount(0);
        for (Barang b : app.cariBarang(cari.getText(), true)) {
            modelProduk.addRow(new Object[]{
                    b.getKode(), b.getNama(), b.getKategori(),
                    Format.rupiah(b.getHargaJual()), b.getStok()
            });
        }
    }

    private void isiKeranjang() {
        modelKeranjang.setRowCount(0);
        Transaksi draft = app.getDraft();
        if (draft == null) {
            labelDraft.setText("Belum ada transaksi");
            labelSubtotal.setText("Rp 0");
            labelDiskon.setText("Rp 0");
            labelTotal.setText("Rp 0");
            bayar.setEnabled(false);
            return;
        }
        for (DetailTransaksi d : draft.getDetail()) {
            modelKeranjang.addRow(new Object[]{
                    d.getKode(), d.getNama(), d.getJumlah(),
                    Format.rupiah(d.getHargaSatuan()), Format.rupiah(d.subtotal())
            });
        }
        labelDraft.setText(draft.totalItem() + " item • " + draft.getNomorTampil());
        labelSubtotal.setText(Format.rupiah(draft.hitungSubtotal()));
        labelDiskon.setText(draft.hitungDiskon() > 0
                ? "-" + Format.rupiah(draft.hitungDiskon()) : "Rp 0");
        labelTotal.setText(Format.rupiah(draft.hitungTotal()));
        bayar.setEnabled(!draft.getDetail().isEmpty());
    }

    private void tambahTerpilih() {
        int row = tabelProduk.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Pilih barang terlebih dahulu.");
            return;
        }
        String kode = String.valueOf(modelProduk.getValueAt(tabelProduk.convertRowIndexToModel(row), 0));
        Barang b = app.cariBarang(kode).orElse(null);
        if (b != null) tambahBarang(b);
    }

    private void tambahBarang(Barang b) {
        try {
            int qty = (Integer) jumlah.getValue();
            app.tambahKeKeranjang(b.getKode(), qty);
            isiKeranjang();
            isiProduk();
            cari.selectAll();
            cari.requestFocus();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void ubahQty(int delta) {
        int row = tabelKeranjang.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Pilih item pada keranjang terlebih dahulu.");
            return;
        }
        int modelRow = tabelKeranjang.convertRowIndexToModel(row);
        String kode = String.valueOf(modelKeranjang.getValueAt(modelRow, 0));
        int qty = Integer.parseInt(String.valueOf(modelKeranjang.getValueAt(modelRow, 2)));
        try {
            app.ubahJumlah(kode, qty + delta);
            isiKeranjang();
            isiProduk();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void hapusTerpilih() {
        int row = tabelKeranjang.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Pilih item pada keranjang terlebih dahulu.");
            return;
        }
        int modelRow = tabelKeranjang.convertRowIndexToModel(row);
        String kode = String.valueOf(modelKeranjang.getValueAt(modelRow, 0));
        try {
            app.hapusItem(kode);
            isiKeranjang();
            isiProduk();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void kosongkan() {
        if (app.getDraft() == null) return;
        if (Ui.konfirmasi(this, "Kosongkan seluruh keranjang?")) {
            app.batalkanDraft();
            isiKeranjang();
            isiProduk();
        }
    }

    private void bukaPembayaran() {
        if (app.getShiftAktif() == null) {
            Ui.error(this, "Buka shift terlebih dahulu sebelum melakukan pembayaran.");
            return;
        }
        if (app.getDraft() == null || app.getDraft().getDetail().isEmpty()) {
            Ui.error(this, "Keranjang masih kosong.");
            return;
        }
        new PaymentDialog(Ui.frameOf(this), app, transaksi -> {
            refreshData();
            new StrukDialog(Ui.frameOf(this), app, transaksi).tampil();
        }).tampil();
    }

    private JPanel barisRingkasan(String label, JLabel nilai, boolean total) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setBorder(Theme.padding(3, 0, 3, 0));
        JLabel l = total ? Theme.bold(label) : Theme.muted(label);
        nilai.setHorizontalAlignment(SwingConstants.RIGHT);
        nilai.setFont(total ? new Font("Segoe UI", Font.BOLD, 22) : Theme.FONT_BOLD);
        nilai.setForeground(total ? Theme.EMERALD_DARK : Theme.TEXT);
        if (!total && label.startsWith("Diskon")) nilai.setForeground(Theme.EMERALD_DARK);
        p.add(l, BorderLayout.CENTER);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    private static class StokRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            long stok = value instanceof Number n ? n.longValue() : 0;
            if (!isSelected) {
                c.setForeground(stok <= 5 ? Theme.DANGER : Theme.TEXT);
                c.setFont(stok <= 5 ? Theme.FONT_BOLD : Theme.FONT);
            }
            return c;
        }
    }
}
