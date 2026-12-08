package com.sinarmart.ui;

import com.sinarmart.model.DetailTransaksi;
import com.sinarmart.model.LayananServer;
import com.sinarmart.model.Transaksi;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;

public class RiwayatDialog extends JDialog {
    private final AplikasiKasir app;
    private final DefaultTableModel modelRiwayat = Ui.model("No", "Waktu", "Kasir", "Total", "Metode", "Status");
    private final JTable tabelRiwayat = Ui.table(modelRiwayat);
    private final DefaultTableModel modelServer = Ui.model("No", "Diterima", "Kasir", "Total", "Kunci Unik");
    private final JTable tabelServer = Ui.table(modelServer);
    private final JTextArea detail = Ui.logArea();
    private final JTextArea log = Ui.logArea();
    private final JLabel status = Theme.muted("");
    private final JCheckBox simulasi = new JCheckBox("Simulasi respons hilang");

    public RiwayatDialog(Frame owner, AplikasiKasir app) {
        super(owner, "Riwayat Transaksi Lokal", Dialog.ModalityType.APPLICATION_MODAL);
        this.app = app;
        setSize(980, 700);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);
        header.setBorder(Theme.padding(18, 22, 10, 22));
        JPanel kiri = new JPanel(new BorderLayout(0, 3));
        kiri.setOpaque(false);
        kiri.add(Theme.subtitle("Riwayat Transaksi Lokal"), BorderLayout.NORTH);
        kiri.add(Theme.muted("Status Menunggu kirim berarti transaksi sudah lunas dan tersimpan lokal, tetapi belum dikonfirmasi server."), BorderLayout.CENTER);
        header.add(kiri, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        kanan.setOpaque(false);
        kanan.add(status);
        JButton server = Theme.secondary("Data Server");
        server.addActionListener(e -> tampilkanDataServer());
        kanan.add(server);
        header.add(kanan, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);
        tabs.addTab("Riwayat Lokal", tabLokal());
        tabs.addTab("Data Server", tabServer());
        tabs.addTab("Log Sinkronisasi", tabLog());
        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(Theme.BACKGROUND);
        isi.setBorder(Theme.padding(0, 22, 18, 22));
        isi.add(tabs, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        refreshData();
    }

    public void tampil() {
        setVisible(true);
    }

    private JPanel tabLokal() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Theme.CARD);
        p.setBorder(Theme.padding(12, 12, 12, 12));

        Ui.lebarKolom(tabelRiwayat, 160, 140, 100, 120, 100, 120);
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanDetail();
        });
        p.add(Theme.scroll(tabelRiwayat), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setOpaque(false);
        JScrollPane scrollDetail = new JScrollPane(detail);
        scrollDetail.setPreferredSize(new Dimension(900, 170));
        scrollDetail.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        bawah.add(scrollDetail, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        JButton sinkron = Theme.primary("Kirim Ulang Antrean");
        sinkron.addActionListener(e -> sinkron());
        JButton struk = Theme.secondary("Lihat Struk");
        struk.addActionListener(e -> lihatStruk());
        JButton retur = Theme.secondary("Ajukan Retur");
        retur.setEnabled(app.getPengguna() != null && app.getPengguna().bolehAjukanRetur());
        retur.addActionListener(e -> retur());
        JButton tutup = Theme.secondary("Tutup");
        tutup.addActionListener(e -> dispose());
        simulasi.setOpaque(false);
        simulasi.setFont(Theme.FONT_SMALL);
        simulasi.setSelected(app.isSimulasiResponsHilang());
        simulasi.addActionListener(e -> app.setSimulasiResponsHilang(simulasi.isSelected()));
        aksi.add(sinkron);
        aksi.add(struk);
        aksi.add(retur);
        aksi.add(simulasi);
        aksi.add(tutup);
        bawah.add(aksi, BorderLayout.SOUTH);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JPanel tabServer() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Theme.CARD);
        p.setBorder(Theme.padding(12, 12, 12, 12));
        Ui.lebarKolom(tabelServer, 160, 140, 100, 120, 340);
        p.add(Theme.scroll(tabelServer), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bawah.setOpaque(false);
        JButton muat = Theme.secondary("Muat Ulang Data Server");
        muat.addActionListener(e -> {
            isiServer();
            Ui.info(this, "Data server dimuat ulang. Jumlah transaksi: " + app.getServer().jumlahTransaksi());
        });
        JButton tutup = Theme.secondary("Tutup");
        tutup.addActionListener(e -> dispose());
        bawah.add(muat);
        bawah.add(tutup);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JPanel tabLog() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.CARD);
        p.setBorder(Theme.padding(12, 12, 12, 12));
        JScrollPane scroll = new JScrollPane(log);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void refreshData() {
        modelRiwayat.setRowCount(0);
        for (Transaksi t : app.riwayat()) {
            modelRiwayat.addRow(new Object[]{
                    t.getNomor(), Format.tanggalJam(t.getWaktu()), t.getKasir(),
                    Format.rupiah(t.hitungTotal()), t.getMetodeBayar().getLabel(),
                    t.getStatusKirim().getLabel()
            });
        }
        isiServer();
        log.setText(String.join("\n", app.getLogSinkron()));
        log.setCaretPosition(log.getDocument().getLength());
        status.setText((app.isOnline() ? "ONLINE" : "OFFLINE") + " | Antrean "
                + app.jumlahMenungguKirim() + " | Server " + app.getServer().jumlahTransaksi());
        status.setForeground(app.isOnline() ? Theme.EMERALD_DARK : Theme.DANGER);
        if (tabelRiwayat.getRowCount() > 0 && tabelRiwayat.getSelectedRow() < 0) {
            tabelRiwayat.setRowSelectionInterval(0, 0);
        }
        tampilkanDetail();
    }

    private void isiServer() {
        modelServer.setRowCount(0);
        for (LayananServer.CatatanServer c : app.getServer().getCatatan()) {
            modelServer.addRow(new Object[]{
                    c.getNomor(), Format.tanggalJam(c.getWaktuDiterima()), c.getKasir(),
                    Format.rupiah(c.getTotal()), c.getIdempotencyKey()
            });
        }
    }

    private Transaksi terpilih() {
        int row = tabelRiwayat.getSelectedRow();
        if (row < 0) return null;
        int modelRow = tabelRiwayat.convertRowIndexToModel(row);
        String nomor = String.valueOf(modelRiwayat.getValueAt(modelRow, 0));
        return app.transaksiByNomor(nomor).orElse(null);
    }

    private void tampilkanDetail() {
        Transaksi t = terpilih();
        if (t == null) {
            detail.setText("Pilih transaksi untuk melihat detail.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Nomor          : ").append(t.getNomor()).append('\n');
        sb.append("Waktu          : ").append(Format.tanggalJam(t.getWaktu())).append('\n');
        sb.append("Kasir / Shift  : ").append(t.getKasir()).append(" / ").append(t.getShiftId()).append('\n');
        sb.append("Status kirim   : ").append(t.getStatusKirim().getLabel()).append('\n');
        sb.append("Idempotency key: ").append(t.getIdempotencyKey()).append('\n');
        sb.append("Pembayaran     : ").append(t.getMetodeBayar().getLabel())
                .append(" ").append(Format.rupiah(t.getNominalDibayar())).append('\n');
        sb.append("Total          : ").append(Format.rupiah(t.hitungTotal())).append('\n');
        sb.append("Rincian        : ");
        for (DetailTransaksi d : t.getDetail()) {
            sb.append(d.getNama()).append(" ").append(d.getJumlah()).append("x; ");
        }
        boolean diterima = app.getServer().sudahDiterima(t.getIdempotencyKey());
        sb.append("\nDiterima server: ").append(diterima ? "YA (kunci sudah tercatat)" : "BELUM");
        detail.setText(sb.toString());
        detail.setCaretPosition(0);
        javax.swing.SwingUtilities.invokeLater(() -> detail.setCaretPosition(0));
    }

    private void sinkron() {
        try {
            var hasil = app.kirimUlang(app.isSimulasiResponsHilang());
            refreshData();
            Ui.info(this, String.join("\n", hasil.log()));
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void lihatStruk() {
        Transaksi t = terpilih();
        if (t == null) {
            Ui.info(this, "Pilih transaksi terlebih dahulu.");
            return;
        }
        new StrukDialog(Ui.frameOf(this), app, t).tampil();
    }

    private void retur() {
        Transaksi t = terpilih();
        if (t == null) {
            Ui.info(this, "Pilih transaksi terlebih dahulu.");
            return;
        }
        new ReturDialog(Ui.frameOf(this), app, t).tampil();
        refreshData();
    }

    private void tampilkanDataServer() {
        isiServer();
        if (modelServer.getRowCount() == 0) {
            Ui.info(this, "Layanan server belum menerima transaksi.");
            return;
        }
        Ui.info(this, "Data server berisi " + app.getServer().jumlahTransaksi()
                + " transaksi unik. Buka tab Data Server untuk melihat rincian.");
    }
}
