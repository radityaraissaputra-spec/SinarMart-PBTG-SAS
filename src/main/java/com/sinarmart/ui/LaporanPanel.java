package com.sinarmart.ui;

import com.sinarmart.model.Barang;
import com.sinarmart.model.Laporan;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public class LaporanPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final JComboBox<String> periode = Theme.combo("Hari Ini", "7 Hari", "30 Hari", "Semua");
    private final JLabel rentang = Theme.muted("");
    private final JLabel omzet = nilai();
    private final JLabel transaksi = nilai();
    private final JLabel laba = nilai();
    private final JLabel item = nilai();
    private final JLabel diskon = nilai();
    private final JLabel retur = nilai();
    private final DefaultTableModel modelTerlaris = Ui.model("Kode", "Nama", "Terjual", "Omzet");
    private final DefaultTableModel modelStok = Ui.model("Kode", "Nama", "Stok", "Minimum", "Status");
    private final DefaultTableModel modelTransaksi = Ui.model("No", "Waktu", "Kasir", "Total", "Metode", "Kirim");
    private final JTable tabelTerlaris = Ui.table(modelTerlaris);
    private final JTable tabelStok = Ui.table(modelStok);
    private final JTable tabelTransaksi = Ui.table(modelTransaksi);
    private Laporan laporan;

    public LaporanPanel(AplikasiKasir app) {
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        setBorder(Theme.padding(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel kiri = Ui.header("Laporan Penjualan", "Ringkasan omzet, laba kotor, barang terlaris, dan stok menipis.");
        header.add(kiri, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        kanan.setOpaque(false);
        kanan.add(Theme.muted("Periode"));
        kanan.add(periode);
        JButton ekspor = Theme.secondary("Ekspor CSV");
        ekspor.addActionListener(e -> ekspor());
        kanan.add(ekspor);
        header.add(kanan, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 12));
        tengah.setOpaque(false);
        JPanel stat = new JPanel(new GridLayout(2, 3, 12, 10));
        stat.setOpaque(false);
        stat.add(stat("Total Omzet", omzet, Theme.EMERALD));
        stat.add(stat("Transaksi", transaksi, Theme.INFO));
        stat.add(stat("Laba Kotor", laba, Theme.WARNING));
        stat.add(stat("Item Terjual", item, Theme.NAVY_SOFT));
        stat.add(stat("Total Diskon", diskon, Theme.DANGER));
        stat.add(stat("Total Retur", retur, Theme.WARNING));
        tengah.add(stat, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);
        tabs.addTab("Barang Terlaris", tabTerlaris());
        tabs.addTab("Stok Menipis", tabStok());
        tabs.addTab("Daftar Transaksi", tabTransaksi());
        JPanel tabWrap = Theme.card(new BorderLayout());
        tabWrap.add(tabs, BorderLayout.CENTER);
        tengah.add(tabWrap, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(rentang, BorderLayout.WEST);
        footer.add(Theme.muted("Laba kotor = penjualan - harga beli barang - diskon."), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        periode.addActionListener(e -> refreshData());
        refreshData();
    }

    private JLabel nilai() {
        JLabel l = new JLabel("Rp 0");
        l.setFont(new java.awt.Font("Segoe UI", Font.BOLD, 22));
        l.setForeground(Theme.TEXT);
        return l;
    }

    private JPanel stat(String label, JLabel nilai, Color aksen) {
        JPanel p = Theme.card(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, aksen),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        Theme.padding(14, 16, 14, 16))));
        p.add(Theme.muted(label), BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    private JPanel tabTerlaris() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.CARD);
        Ui.lebarKolom(tabelTerlaris, 100, 260, 100, 140);
        p.add(Theme.scroll(tabelTerlaris), BorderLayout.CENTER);
        return p;
    }

    private JPanel tabStok() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.CARD);
        Ui.lebarKolom(tabelStok, 100, 260, 80, 80, 120);
        p.add(Theme.scroll(tabelStok), BorderLayout.CENTER);
        return p;
    }

    private JPanel tabTransaksi() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.CARD);
        Ui.lebarKolom(tabelTransaksi, 160, 140, 100, 120, 100, 100);
        p.add(Theme.scroll(tabelTransaksi), BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refreshData() {
        try {
            laporan = app.laporan((String) periode.getSelectedItem());
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
            return;
        }
        omzet.setText(Format.rupiah(laporan.getTotalOmzet()));
        transaksi.setText(String.valueOf(laporan.getJumlahTransaksi()));
        laba.setText(Format.rupiah(laporan.getTotalLaba()));
        item.setText(String.valueOf(laporan.getJumlahItem()));
        diskon.setText(Format.rupiah(laporan.getTotalDiskon()));
        retur.setText(Format.rupiah(laporan.getTotalRetur()) + " (" + laporan.getJumlahRetur() + ")");
        rentang.setText(laporan.getDari().equals(LocalDate.MIN)
                ? "Seluruh data tersimpan"
                : "Periode " + Format.tanggal(laporan.getDari()) + " s.d. " + Format.tanggal(laporan.getSampai()));

        modelTerlaris.setRowCount(0);
        for (Laporan.BarisTerlaris b : laporan.getTerlaris()) {
            modelTerlaris.addRow(new Object[]{b.kode(), b.nama(), b.jumlah(), Format.rupiah(b.omzet())});
        }
        modelStok.setRowCount(0);
        for (Barang b : laporan.getStokMenipis()) {
            modelStok.addRow(new Object[]{b.getKode(), b.getNama(), b.getStok(), b.getStokMinimum(),
                    b.getStok() == 0 ? "HABIS" : "Menipis"});
        }
        modelTransaksi.setRowCount(0);
        for (Transaksi t : laporan.getTransaksi()) {
            modelTransaksi.addRow(new Object[]{t.getNomor(), Format.tanggalJam(t.getWaktu()), t.getKasir(),
                    Format.rupiah(t.hitungTotal()), t.getMetodeBayar().getLabel(), t.getStatusKirim().getLabel()});
        }
    }

    private void ekspor() {
        if (laporan == null) return;
        JFileChooser chooser = new JFileChooser(app.getPenyimpanan().getFolder().toFile());
        chooser.setSelectedFile(new java.io.File("laporan-" + LocalDate.now() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path target = chooser.getSelectedFile().toPath();
        StringBuilder sb = new StringBuilder();
        sb.append("Laporan;").append(laporan.getPeriode()).append('\n');
        sb.append("Omzet;").append(laporan.getTotalOmzet()).append('\n');
        sb.append("Laba Kotor;").append(laporan.getTotalLaba()).append('\n');
        sb.append("Total Diskon;").append(laporan.getTotalDiskon()).append('\n');
        sb.append("Total Retur;").append(laporan.getTotalRetur()).append('\n');
        sb.append("Jumlah Transaksi;").append(laporan.getJumlahTransaksi()).append('\n');
        sb.append("Jumlah Item;").append(laporan.getJumlahItem()).append('\n');
        sb.append("Jumlah Retur;").append(laporan.getJumlahRetur()).append("\n\n");
        sb.append("Nomor;Waktu;Kasir;Total;Metode;Status Kirim\n");
        for (Transaksi t : laporan.getTransaksi()) {
            sb.append(t.getNomor()).append(';')
                    .append(Format.tanggalJam(t.getWaktu())).append(';')
                    .append(t.getKasir()).append(';')
                    .append(t.hitungTotal()).append(';')
                    .append(t.getMetodeBayar().getLabel()).append(';')
                    .append(t.getStatusKirim().getLabel()).append('\n');
        }
        try {
            Files.writeString(target, sb.toString(), StandardCharsets.UTF_8);
            Ui.sukses(this, "Laporan diekspor:\n" + target);
        } catch (IOException e) {
            Ui.error(this, "Gagal mengekspor: " + e.getMessage());
        }
    }
}
