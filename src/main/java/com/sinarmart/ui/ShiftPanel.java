package com.sinarmart.ui;

import com.sinarmart.model.Shift;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class ShiftPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final JPanel isi = new JPanel(new BorderLayout());
    private final DefaultTableModel model = Ui.model("No", "Waktu", "Total", "Metode", "Status");

    public ShiftPanel(AplikasiKasir app) {
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 16));
        setBorder(Theme.padding(22, 24, 22, 24));

        JPanel header = Ui.header("Shift & Kas", "Buka shift dengan modal awal, pantau kas, dan tutup shift dengan aman.");
        add(header, BorderLayout.NORTH);
        isi.setOpaque(false);
        add(isi, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        isi.removeAll();
        Shift shift = app.getShiftAktif();
        if (shift == null) {
            isi.add(panelBuka(), BorderLayout.CENTER);
        } else {
            isi.add(panelAktif(shift), BorderLayout.CENTER);
        }
        isi.revalidate();
        isi.repaint();
    }

    private JPanel panelBuka() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JPanel card = Theme.card(new BorderLayout(0, 16));
        card.setMaximumSize(new Dimension(620, 400));

        JPanel atas = new JPanel(new BorderLayout(0, 4));
        atas.setOpaque(false);
        atas.add(Theme.subtitle("Buka Shift Baru"), BorderLayout.NORTH);
        atas.add(Theme.muted("Masukkan modal awal uang tunai di laci kasir. Satu kasir hanya boleh memiliki satu shift terbuka."), BorderLayout.CENTER);
        card.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 12));
        tengah.setOpaque(false);

        JTextField modal = Theme.field();
        modal.setPreferredSize(new Dimension(300, 42));
        tengah.add(Ui.fieldGroup("Modal awal laci (Rp)", modal), BorderLayout.NORTH);

        JPanel catatan = new JPanel(new GridLayout(0, 1, 0, 6));
        catatan.setOpaque(false);
        catatan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254)),
                Theme.padding(11, 13, 11, 13)));
        catatan.setBackground(new Color(239, 246, 255));
        JLabel t1 = new JLabel("Kasir: " + (app.getPengguna() == null ? "-" : app.getPengguna().nama()));
        JLabel t2 = Theme.muted("Nomor shift dibuat otomatis. Tutup shift di akhir jam kerja.");
        catatan.add(t1);
        catatan.add(t2);
        tengah.add(catatan, BorderLayout.CENTER);

        JButton buka = Theme.primary("Buka Shift");
        buka.setPreferredSize(new Dimension(160, 42));
        buka.addActionListener(e -> {
            try {
                long nilai = Format.parseAngka(modal.getText());
                Shift shift = app.bukaShift(nilai);
                Ui.sukses(this, "Shift dibuka.\nID: " + shift.getId()
                        + "\nModal awal: " + Format.rupiah(shift.getModalAwal()));
                refreshData();
            } catch (RuntimeException ex) {
                Ui.error(this, ex.getMessage());
            }
        });
        modal.addActionListener(e -> buka.doClick());
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        aksi.setOpaque(false);
        aksi.add(buka);
        tengah.add(aksi, BorderLayout.SOUTH);

        card.add(tengah, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.NORTH);
        wrapper.add(riwayatShift(), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel riwayatShift() {
        DefaultTableModel riwayatModel = Ui.model("ID Shift", "Kasir", "Dibuka", "Ditutup",
                "Modal", "Seharusnya", "Fisik", "Selisih", "Klarifikasi");
        JTable tabelRiwayat = Ui.table(riwayatModel);
        Ui.lebarKolom(tabelRiwayat, 150, 90, 135, 135, 95, 105, 105, 90, 240);
        for (Shift s : app.daftarShift()) {
            if (!s.isTertutup()) continue;
            riwayatModel.addRow(new Object[]{
                    s.getId(), s.getKasir(),
                    Format.tanggalJam(s.getWaktuBuka()),
                    s.getWaktuTutup() == null ? "-" : Format.tanggalJam(s.getWaktuTutup()),
                    Format.rupiah(s.getModalAwal()), Format.rupiah(s.getExpectedCash()),
                    Format.rupiah(s.getUangFisik()),
                    (s.getSelisih() > 0 ? "+" : s.getSelisih() < 0 ? "-" : "")
                            + Format.rupiah(Math.abs(s.getSelisih())),
                    s.getCatatanKlarifikasi() == null ? "-" : s.getCatatanKlarifikasi()
            });
        }
        JPanel card = Theme.card(new BorderLayout(0, 8));
        card.add(Theme.subtitle("Riwayat Shift Ditutup"), BorderLayout.NORTH);
        card.add(Theme.scroll(tabelRiwayat), BorderLayout.CENTER);

        if (app.getPengguna() != null && app.getPengguna().bolehKlarifikasiShift()) {
            JButton klarifikasi = Theme.secondary("Catat Klarifikasi Selisih");
            klarifikasi.addActionListener(e -> {
                int row = tabelRiwayat.getSelectedRow();
                if (row < 0) {
                    Ui.info(this, "Pilih shift yang sudah ditutup terlebih dahulu.");
                    return;
                }
                String idShift = String.valueOf(riwayatModel.getValueAt(row, 0));
                String selisihTeks = String.valueOf(riwayatModel.getValueAt(row, 7));
                if ("Rp 0".equals(selisihTeks)) {
                    Ui.info(this, "Shift ini tidak memiliki selisih kas.");
                    return;
                }
                String catatan = javax.swing.JOptionPane.showInputDialog(this,
                        "Klarifikasi selisih " + selisihTeks + " untuk " + idShift + ":",
                        "Klarifikasi Selisih Kas", javax.swing.JOptionPane.PLAIN_MESSAGE);
                if (catatan == null) return;
                try {
                    app.catatKlarifikasiShift(idShift, catatan);
                    refreshData();
                    Ui.sukses(this, "Klarifikasi shift " + idShift + " tersimpan.");
                } catch (RuntimeException ex) {
                    Ui.error(this, ex.getMessage());
                }
            });
            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            aksi.setOpaque(false);
            aksi.add(klarifikasi);
            card.add(aksi, BorderLayout.SOUTH);
        }
        return card;
    }

    private JPanel panelAktif(Shift shift) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);

        JPanel stat = new JPanel(new GridLayout(1, 4, 12, 0));
        stat.setOpaque(false);
        stat.add(Ui.statCard("Modal Awal", Format.rupiah(shift.getModalAwal()),
                "Uang awal di laci", Theme.INFO));
        stat.add(Ui.statCard("Penjualan Tunai", Format.rupiah(app.totalPenjualanTunai(shift)),
                "Masuk ke laci", Theme.EMERALD));
        stat.add(Ui.statCard("Non-Tunai", Format.rupiah(app.totalPenjualanNonTunai(shift)),
                "QRIS + transfer", Theme.WARNING));
        stat.add(Ui.statCard("Transaksi", String.valueOf(app.jumlahTransaksi(shift)),
                "Pada shift ini", Theme.NAVY_SOFT));
        wrapper.add(stat, BorderLayout.NORTH);

        JPanel card = Theme.card(new BorderLayout(0, 10));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JPanel info = new JPanel(new GridLayout(0, 1, 0, 3));
        info.setOpaque(false);
        info.add(Theme.subtitle("Shift Sedang Berjalan"));
        info.add(Theme.muted("ID " + shift.getId() + "  •  Dibuka " + Format.tanggalJam(shift.getWaktuBuka())));
        atas.add(info, BorderLayout.WEST);
        JLabel status = Ui.badge("TERBUKA", Theme.EMERALD_DARK);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(167, 243, 208)),
                Theme.padding(5, 10, 5, 10)));
        atas.add(status, BorderLayout.EAST);
        card.add(atas, BorderLayout.NORTH);

        JPanel rincian = new JPanel(new GridLayout(0, 1, 0, 10));
        rincian.setOpaque(false);
        rincian.add(baris("Uang seharusnya di laci", Format.rupiah(app.expectedCash(shift)), true));
        rincian.add(Theme.muted("Rumus: modal awal + seluruh penjualan tunai shift ini."));
        rincian.add(baris("Kasir", shift.getKasir(), false));
        rincian.add(baris("Penjualan tunai", Format.rupiah(app.totalPenjualanTunai(shift)), false));
        card.add(rincian, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bawah.setOpaque(false);
        JButton tutup = Theme.danger("Tutup Shift");
        tutup.addActionListener(e -> {
            TutupShiftDialog dialog = new TutupShiftDialog(Ui.frameOf(this), app);
            dialog.tampil();
            refreshData();
        });
        bawah.add(tutup);
        card.add(bawah, BorderLayout.SOUTH);

        model.setRowCount(0);
        for (Transaksi t : app.riwayat()) {
            if (t.getShiftId().equals(shift.getId())) {
                model.addRow(new Object[]{t.getNomor(), Format.tanggalJam(t.getWaktu()),
                        Format.rupiah(t.hitungTotal()), t.getMetodeBayar().getLabel(),
                        t.getStatusKirim().getLabel()});
            }
        }
        JTable tabel = Ui.table(model);
        Ui.lebarKolom(tabel, 160, 140, 120, 110, 120);
        JPanel riwayat = Theme.card(new BorderLayout(0, 8));
        riwayat.add(Theme.subtitle("Transaksi Shift Ini"), BorderLayout.NORTH);
        riwayat.add(Theme.scroll(tabel), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, 12));
        tengah.setOpaque(false);
        tengah.add(card, BorderLayout.NORTH);
        tengah.add(riwayat, BorderLayout.CENTER);
        wrapper.add(tengah, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel baris(String label, String nilai, boolean besar) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = Theme.muted(label);
        JLabel v = new JLabel(nilai);
        v.setFont(besar ? new Font("Segoe UI", Font.BOLD, 20) : Theme.FONT_BOLD);
        v.setForeground(besar ? Theme.EMERALD_DARK : Theme.TEXT);
        p.add(l, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }
}
