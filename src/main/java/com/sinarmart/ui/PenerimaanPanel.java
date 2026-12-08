package com.sinarmart.ui;

import com.sinarmart.model.DetailPenerimaan;
import com.sinarmart.model.Penerimaan;
import com.sinarmart.model.StatusVerifikasi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

public class PenerimaanPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final DefaultTableModel model = Ui.model("No Faktur", "Pemasok", "Tanggal", "Status",
            "Bayar", "Jatuh Tempo", "Baik", "Rusak", "Dibuat", "Diverifikasi");
    private final JTable tabel = Ui.table(model);
    private final JTextArea detail = new JTextArea();
    private final JButton setujui = Theme.primary("Setujui");
    private final JButton tolak = Theme.secondary("Tolak");

    public PenerimaanPanel(AplikasiKasir app) {
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        setBorder(Theme.padding(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.header("Penerimaan Barang",
                "Catat barang datang dari pemasok. Stok bertambah hanya setelah pemilik menyetujui."), BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        aksi.setOpaque(false);
        JButton catat = Theme.primary("Catat Penerimaan");
        catat.addActionListener(e -> new PenerimaanDialog(Ui.frameOf(this), app).tampil());
        catat.addActionListener(e -> refreshData());
        setujui.addActionListener(e -> verifikasi(true));
        tolak.addActionListener(e -> verifikasi(false));
        aksi.add(catat);
        aksi.add(setujui);
        aksi.add(tolak);
        header.add(aksi, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel card = Theme.card(new BorderLayout(0, 10));
        Ui.lebarKolom(tabel, 160, 120, 90, 90, 70, 95, 45, 45, 100, 100);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanDetail();
        });
        card.add(Theme.scroll(tabel), BorderLayout.CENTER);

        detail.setEditable(false);
        detail.setFont(Theme.MONO);
        detail.setBackground(Theme.CARD);
        detail.setForeground(Theme.TEXT);
        detail.setBorder(Theme.padding(8, 10, 8, 10));
        JScrollPane scroll = new JScrollPane(detail);
        scroll.setPreferredSize(new Dimension(900, 150));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(scroll, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void refreshData() {
        String terpilih = noFakturTerpilih();
        model.setRowCount(0);
        for (Penerimaan p : app.daftarPenerimaan()) {
            model.addRow(new Object[]{
                    p.getNoFaktur(), p.getPemasok().nama(), Format.tanggal(p.getTanggal()),
                    p.getStatus().getLabel(), p.getStatusBayar().getLabel(),
                    p.getJatuhTempo() == null ? "-" : Format.tanggal(p.getJatuhTempo()),
                    p.totalBaik(), p.totalRusak(), p.getDibuatOleh(),
                    p.getDiverifikasiOleh() == null ? "-" : p.getDiverifikasiOleh()
            });
        }
        Penerimaan dipilih = terpilih();
        boolean pemilik = app.getPengguna() != null && app.getPengguna().bolehVerifikasiPenerimaan();
        setujui.setEnabled(pemilik && dipilih != null && dipilih.getStatus() == StatusVerifikasi.MENUNGGU);
        tolak.setEnabled(pemilik && dipilih != null && dipilih.getStatus() == StatusVerifikasi.MENUNGGU);
        if (terpilih != null) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (terpilih.equals(String.valueOf(model.getValueAt(i, 0)))) {
                    tabel.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
        if (tabel.getSelectedRow() < 0 && tabel.getRowCount() > 0) tabel.setRowSelectionInterval(0, 0);
        tampilkanDetail();
    }

    private Penerimaan terpilih() {
        String no = noFakturTerpilih();
        if (no == null) return null;
        return app.daftarPenerimaan().stream()
                .filter(p -> p.getNoFaktur().equalsIgnoreCase(no))
                .findFirst().orElse(null);
    }

    private String noFakturTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) return null;
        return String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(row), 0));
    }

    private void tampilkanDetail() {
        Penerimaan p = terpilih();
        boolean pemilik = app.getPengguna() != null && app.getPengguna().bolehVerifikasiPenerimaan();
        setujui.setEnabled(pemilik && p != null && p.getStatus() == StatusVerifikasi.MENUNGGU);
        tolak.setEnabled(pemilik && p != null && p.getStatus() == StatusVerifikasi.MENUNGGU);
        if (p == null) {
            detail.setText("Pilih penerimaan untuk melihat rincian.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Faktur      : ").append(p.getNoFaktur()).append('\n');
        sb.append("Pemasok     : ").append(p.getPemasok().nama()).append(" / ").append(p.getPemasok().kontak()).append('\n');
        sb.append("Tanggal     : ").append(Format.tanggal(p.getTanggal())).append('\n');
        sb.append("Status      : ").append(p.getStatus().getLabel());
        if (p.getDiverifikasiOleh() != null) sb.append(" oleh ").append(p.getDiverifikasiOleh());
        sb.append('\n');
        sb.append("Pembayaran  : ").append(p.getStatusBayar().getLabel());
        if (p.getJatuhTempo() != null) sb.append(" (jatuh tempo ").append(Format.tanggal(p.getJatuhTempo())).append(')');
        sb.append('\n');
        sb.append("Rincian     :\n");
        for (DetailPenerimaan d : p.getDetail()) {
            sb.append("  - ").append(d.getKodeBarang()).append(" ").append(d.getNamaBarang())
                    .append(" | faktur ").append(d.getJumlahFaktur())
                    .append(", baik ").append(d.getJumlahBaik())
                    .append(", rusak ").append(d.getJumlahRusak())
                    .append(d.getCatatan().isBlank() ? "" : " | " + d.getCatatan())
                    .append('\n');
        }
        sb.append("Total baik  : ").append(p.totalBaik())
                .append(" | rusak: ").append(p.totalRusak());
        detail.setText(sb.toString());
        detail.setCaretPosition(0);
    }

    private void verifikasi(boolean setuju) {
        Penerimaan p = terpilih();
        if (p == null) {
            Ui.info(this, "Pilih penerimaan terlebih dahulu.");
            return;
        }
        if (p.getStatus() != StatusVerifikasi.MENUNGGU) {
            Ui.info(this, "Penerimaan ini sudah diverifikasi.");
            return;
        }
        String aksi = setuju ? "Setujui" : "Tolak";
        StringBuilder pesan = new StringBuilder(aksi).append(" penerimaan ").append(p.getNoFaktur()).append("?\n\n");
        for (DetailPenerimaan d : p.getDetail()) {
            pesan.append("- ").append(d.getNamaBarang()).append(": baik ").append(d.getJumlahBaik())
                    .append(", rusak ").append(d.getJumlahRusak()).append('\n');
        }
        pesan.append(setuju
                ? "\nStok barang baik akan ditambahkan."
                : "\nStok tidak akan berubah.");
        if (!Ui.konfirmasi(this, pesan.toString())) return;
        try {
            app.verifikasiPenerimaan(p.getId(), setuju);
            refreshData();
            Ui.sukses(this, "Penerimaan " + p.getNoFaktur() + " "
                    + (setuju ? "disetujui. Stok barang baik sudah ditambahkan."
                    : "ditolak. Stok tidak berubah."));
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
