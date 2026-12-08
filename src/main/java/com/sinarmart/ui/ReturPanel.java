package com.sinarmart.ui;

import com.sinarmart.model.Retur;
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

public class ReturPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final DefaultTableModel model = Ui.model("No Retur", "No Transaksi", "Barang", "Jumlah",
            "Nilai", "Layak Jual", "Tindakan", "Status", "Diajukan", "Disetujui", "Waktu");
    private final JTable tabel = Ui.table(model);
    private final JTextArea detail = new JTextArea();
    private final JButton setujui = Theme.primary("Setujui");
    private final JButton tolak = Theme.secondary("Tolak");

    public ReturPanel(AplikasiKasir app) {
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        setBorder(Theme.padding(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.header("Retur Barang",
                "Kasir mengajukan retur; pemilik menyetujui atau menolak. Stok hanya kembali bila layak jual."), BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        aksi.setOpaque(false);
        JButton riwayat = Theme.secondary("Buka Riwayat Transaksi");
        riwayat.addActionListener(e -> new RiwayatDialog(Ui.frameOf(this), app).tampil());
        riwayat.addActionListener(e -> refreshData());
        setujui.addActionListener(e -> verifikasi(true));
        tolak.addActionListener(e -> verifikasi(false));
        aksi.add(riwayat);
        aksi.add(setujui);
        aksi.add(tolak);
        header.add(aksi, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel card = Theme.card(new BorderLayout(0, 10));
        Ui.lebarKolom(tabel, 135, 160, 150, 50, 85, 75, 100, 80, 80, 80, 100);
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
        scroll.setPreferredSize(new Dimension(900, 140));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(scroll, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void refreshData() {
        String terpilih = nomorTerpilih();
        model.setRowCount(0);
        for (Retur r : app.riwayatRetur()) {
            model.addRow(new Object[]{
                    r.getNomor(), r.getNomorTransaksi(), r.getNamaBarang(), r.getJumlah(),
                    Format.rupiah(r.getNilai()), r.isLayakJual() ? "Ya" : "Tidak",
                    r.getTindakan().getLabel(), r.getStatus().getLabel(),
                    r.getDiajukanOleh(), r.getDisetujuiOleh() == null ? "-" : r.getDisetujuiOleh(),
                    Format.tanggalJam(r.getWaktu())
            });
        }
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

    private Retur terpilih() {
        String nomor = nomorTerpilih();
        if (nomor == null) return null;
        return app.riwayatRetur().stream()
                .filter(r -> r.getNomor().equalsIgnoreCase(nomor))
                .findFirst().orElse(null);
    }

    private String nomorTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) return null;
        return String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(row), 0));
    }

    private void tampilkanDetail() {
        Retur r = terpilih();
        boolean pemilik = app.getPengguna() != null && app.getPengguna().bolehRetur();
        setujui.setEnabled(pemilik && r != null && r.getStatus() == StatusVerifikasi.MENUNGGU);
        tolak.setEnabled(pemilik && r != null && r.getStatus() == StatusVerifikasi.MENUNGGU);
        if (r == null) {
            detail.setText("Pilih retur untuk melihat rincian.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("No Retur    : ").append(r.getNomor()).append('\n');
        sb.append("Transaksi   : ").append(r.getNomorTransaksi()).append('\n');
        sb.append("Barang      : ").append(r.getKodeBarang()).append(" - ").append(r.getNamaBarang())
                .append(" (").append(r.getJumlah()).append("x)\n");
        sb.append("Nilai       : ").append(Format.rupiah(r.getNilai())).append('\n');
        sb.append("Tindakan    : ").append(r.getTindakan().getLabel()).append('\n');
        sb.append("Layak jual  : ").append(r.isLayakJual() ? "Ya (stok kembali jika disetujui)" : "Tidak (kerugian)").append('\n');
        sb.append("Alasan      : ").append(r.getAlasan()).append('\n');
        sb.append("Diajukan    : ").append(r.getDiajukanOleh()).append(" pada ").append(Format.tanggalJam(r.getWaktu())).append('\n');
        sb.append("Status      : ").append(r.getStatus().getLabel());
        if (r.getDisetujuiOleh() != null) sb.append(" oleh ").append(r.getDisetujuiOleh());
        detail.setText(sb.toString());
        detail.setCaretPosition(0);
    }

    private void verifikasi(boolean setuju) {
        Retur r = terpilih();
        if (r == null) {
            Ui.info(this, "Pilih retur terlebih dahulu.");
            return;
        }
        if (r.getStatus() != StatusVerifikasi.MENUNGGU) {
            Ui.info(this, "Retur ini sudah diverifikasi.");
            return;
        }
        String pesan = (setuju ? "Setujui" : "Tolak") + " retur " + r.getNomor() + "?\n\n"
                + r.getNamaBarang() + " " + r.getJumlah() + "x\n"
                + "Tindakan: " + r.getTindakan().getLabel() + "\n"
                + (setuju && r.isLayakJual()
                ? "Stok akan bertambah " + r.getJumlah() + "."
                : "Stok tidak akan berubah.");
        if (!Ui.konfirmasi(this, pesan)) return;
        try {
            app.verifikasiRetur(r.getNomor(), setuju);
            refreshData();
            Ui.sukses(this, "Retur " + r.getNomor() + " "
                    + (setuju ? "disetujui." : "ditolak."));
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
