package com.sinarmart.ui;

import com.sinarmart.model.Barang;
import com.sinarmart.model.Shift;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final Consumer<String> navigate;
    private final JLabel sapaan = Theme.title("Dashboard");
    private final JLabel sub = Theme.muted("");
    private final JLabel omzet = new JLabel();
    private final JLabel transaksi = new JLabel();
    private final JLabel stok = new JLabel();
    private final JLabel antrean = new JLabel();
    private final JLabel penerimaan = new JLabel();
    private final JLabel retur = new JLabel();
    private final JPanel shiftCard = new JPanel(new BorderLayout());
    private final DefaultTableModel modelStok = Ui.model("Kode", "Barang", "Stok", "Min");
    private final DefaultTableModel modelTransaksi = Ui.model("No", "Waktu", "Total", "Status");
    private final JTable tabelStok = Ui.table(modelStok);
    private final JTable tabelTransaksi = Ui.table(modelTransaksi);

    public DashboardPanel(AplikasiKasir app, Consumer<String> navigate) {
        this.app = app;
        this.navigate = navigate;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        setBorder(Theme.padding(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(sapaan, BorderLayout.NORTH);
        header.add(sub, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        JPanel stat = new JPanel(new GridLayout(2, 3, 12, 10));
        stat.setOpaque(false);
        stat.add(statCard("Omzet Hari Ini", omzet, Theme.EMERALD));
        stat.add(statCard("Transaksi Hari Ini", transaksi, Theme.INFO));
        stat.add(statCard("Stok Menipis", stok, Theme.WARNING));
        stat.add(statCard("Menunggu Kirim", antrean, Theme.DANGER));
        stat.add(statCard("Penerimaan Menunggu", penerimaan, Theme.WARNING));
        stat.add(statCard("Retur Menunggu", retur, Theme.INFO));
        isi.add(stat);
        isi.add(Box.createVerticalStrut(14));

        JPanel baris = new JPanel(new GridLayout(1, 2, 12, 0));
        baris.setOpaque(false);
        shiftCard.setOpaque(false);
        baris.add(shiftCard);
        baris.add(quickCard());
        isi.add(baris);
        isi.add(Box.createVerticalStrut(14));

        JPanel bawah = new JPanel(new GridLayout(1, 2, 12, 0));
        bawah.setOpaque(false);
        bawah.add(tabelCard("Stok Menipis", tabelStok));
        bawah.add(tabelCard("Transaksi Terbaru", tabelTransaksi));
        isi.add(bawah);
        add(isi, BorderLayout.CENTER);

        Ui.lebarKolom(tabelStok, 70, 180, 60, 60);
        Ui.lebarKolom(tabelTransaksi, 140, 110, 90, 90);
        refreshData();
    }

    private JPanel statCard(String label, JLabel nilai, Color aksen) {
        JPanel p = Theme.card(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, aksen),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        Theme.padding(14, 16, 14, 16))));
        p.add(Theme.muted(label), BorderLayout.NORTH);
        nilai.setFont(new Font("Segoe UI", Font.BOLD, 24));
        nilai.setForeground(Theme.TEXT);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    private JPanel quickCard() {
        JPanel card = Theme.card(new BorderLayout(0, 10));
        card.add(Theme.subtitle("Aksi Cepat"), BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 8));
        grid.setOpaque(false);
        if (app.getPengguna() != null && app.getPengguna().bolehKasir()) {
            JButton kasir = Theme.primary("Mulai Transaksi");
            kasir.addActionListener(e -> navigate.accept("kasir"));
            grid.add(kasir);
        }
        if (app.getPengguna() != null && app.getPengguna().bolehKasir()) {
            JButton shift = Theme.secondary("Buka / Tutup Shift");
            shift.addActionListener(e -> navigate.accept("shift"));
            grid.add(shift);
        }
        if (app.getPengguna() != null && app.getPengguna().bolehKelolaBarang()) {
            JButton barang = Theme.secondary("Data Barang");
            barang.addActionListener(e -> navigate.accept("barang"));
            grid.add(barang);
            JButton terima = Theme.secondary("Penerimaan");
            terima.addActionListener(e -> navigate.accept("penerimaan"));
            grid.add(terima);
        }
        if (app.getPengguna() != null && app.getPengguna().bolehKelolaPemasok()) {
            JButton pemasok = Theme.secondary("Kelola Pemasok");
            pemasok.addActionListener(e -> navigate.accept("pemasok"));
            grid.add(pemasok);
        }
        if (app.getPengguna() != null && app.getPengguna().bolehAjukanRetur()) {
            JButton retur = Theme.secondary("Retur");
            retur.addActionListener(e -> navigate.accept("retur"));
            grid.add(retur);
        }
        if (app.getPengguna() != null && app.getPengguna().bolehLaporan()) {
            JButton laporan = Theme.secondary("Laporan");
            laporan.addActionListener(e -> navigate.accept("laporan"));
            grid.add(laporan);
        }
        if (app.getPengguna() != null && app.getPengguna().bolehLihatJejak()) {
            JButton jejak = Theme.secondary("Jejak Perubahan");
            jejak.addActionListener(e -> navigate.accept("jejak"));
            grid.add(jejak);
        }
        JButton riwayat = Theme.secondary("Riwayat Transaksi");
        riwayat.addActionListener(e -> new RiwayatDialog(Ui.frameOf(this), app).tampil());
        grid.add(riwayat);
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel tabelCard(String judul, JTable tabel) {
        JPanel card = Theme.card(new BorderLayout(0, 8));
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(Theme.subtitle(judul), BorderLayout.WEST);
        JLabel hint = Theme.muted("5 teratas");
        atas.add(hint, BorderLayout.EAST);
        card.add(atas, BorderLayout.NORTH);
        card.add(Theme.scroll(tabel), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refreshData() {
        String nama = app.getPengguna() == null ? "" : app.getPengguna().nama();
        sapaan.setText("Halo, " + nama);
        sub.setText("Ringkasan operasional Toko Sinar Mart • "
                + Format.tanggal(java.time.LocalDate.now()));
        setNilai(omzet, Format.rupiah(app.totalOmzetHariIni()));
        setNilai(transaksi, String.valueOf(app.jumlahTransaksiHariIni()));
        setNilai(stok, String.valueOf(app.stokMenipis().size()));
        setNilai(antrean, String.valueOf(app.jumlahMenungguKirim()));
        setNilai(penerimaan, String.valueOf(app.jumlahPenerimaanMenunggu()));
        setNilai(retur, String.valueOf(app.jumlahReturMenunggu()));

        modelStok.setRowCount(0);
        for (Barang b : app.stokMenipis().stream().limit(5).toList()) {
            modelStok.addRow(new Object[]{b.getKode(), b.getNama(), b.getStok(), b.getStokMinimum()});
        }
        modelTransaksi.setRowCount(0);
        for (Transaksi t : app.transaksiTerbaru(5)) {
            modelTransaksi.addRow(new Object[]{t.getNomor(), Format.tanggalJam(t.getWaktu()),
                    Format.rupiah(t.hitungTotal()), t.getStatusKirim().getLabel()});
        }
        isiShift();
    }

    private void setNilai(JLabel label, String nilai) {
        label.setText(nilai);
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(Theme.TEXT);
        label.setBorder(Theme.padding(0, 0, 2, 0));
        if (label.getParent() != null) {
            label.getParent().revalidate();
            label.getParent().repaint();
        }
    }

    private void isiShift() {
        shiftCard.removeAll();
        if (app.getPengguna() == null || !app.getPengguna().bolehKasir()) {
            JPanel card = Theme.card(new BorderLayout(0, 10));
            card.add(Theme.subtitle("Akses Pengguna"), BorderLayout.NORTH);
            card.add(Theme.muted("Anda login sebagai " + app.getPengguna().labelPeran()
                    + ". Gunakan menu sesuai hak akses."), BorderLayout.CENTER);
            shiftCard.add(card, BorderLayout.CENTER);
            shiftCard.revalidate();
            shiftCard.repaint();
            return;
        }
        Shift shift = app.getShiftAktif();
        JPanel card = Theme.card(new BorderLayout(0, 10));
        if (shift == null) {
            JLabel badge = Ui.badge("SHIFT BELUM DIBUKA", Theme.WARNING);
            card.add(badge, BorderLayout.NORTH);
            JLabel info = new JLabel("<html>Buka shift dan masukkan modal awal laci<br>sebelum memulai transaksi.</html>");
            info.setFont(Theme.FONT);
            card.add(info, BorderLayout.CENTER);
            JButton buka = Theme.primary("Buka Shift");
            buka.addActionListener(e -> navigate.accept("shift"));
            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            aksi.setOpaque(false);
            aksi.add(buka);
            card.add(aksi, BorderLayout.SOUTH);
        } else {
            JLabel badge = Ui.badge("SHIFT TERBUKA", Theme.EMERALD_DARK);
            card.add(badge, BorderLayout.NORTH);
            JLabel info = new JLabel("<html>Kasir <b>" + shift.getKasir() + "</b><br>Dibuka "
                    + Format.tanggalJam(shift.getWaktuBuka()) + "<br>Kas seharusnya di laci: <b>"
                    + Format.rupiah(app.expectedCash(shift)) + "</b></html>");
            info.setFont(Theme.FONT);
            card.add(info, BorderLayout.CENTER);
            JButton lanjut = Theme.primary("Lanjut ke Kasir");
            lanjut.addActionListener(e -> navigate.accept("kasir"));
            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            aksi.setOpaque(false);
            aksi.add(lanjut);
            card.add(aksi, BorderLayout.SOUTH);
        }
        shiftCard.add(card, BorderLayout.CENTER);
        shiftCard.revalidate();
        shiftCard.repaint();
    }
}
