package com.sinarmart.ui;

import com.sinarmart.model.Pengguna;
import com.sinarmart.service.AplikasiKasir;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final AplikasiKasir app;
    private final JPanel root = new JPanel(new BorderLayout());
    private final JPanel sidebar = new JPanel();
    private final JPanel content = new JPanel();
    private final CardLayout cards = new CardLayout();
    private final Map<String, JPanel> halaman = new LinkedHashMap<>();
    private final Map<String, JButton> tombolNav = new LinkedHashMap<>();
    private final Theme.StatusPill statusPill = new Theme.StatusPill();
    private final JButton tombolOnline = Theme.secondary("Simulasikan Offline");
    private final JButton tombolSync = Theme.primary("Kirim Antrean");
    private final JCheckBox simulasi = new JCheckBox("Simulasi respons hilang");
    private JLabel labelPengguna = Theme.muted("");
    private JLabel labelPeran = Theme.muted("");
    private String halamanAktif = "dashboard";

    public MainFrame(AplikasiKasir app) {
        this.app = app;
        setTitle("SinarMart POS - Toko Sinar Mart");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 680));
        java.awt.Dimension layar = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1280, layar.width - 80), Math.min(820, layar.height - 100));
        setLocationRelativeTo(null);
        setContentPane(root);
        root.setBackground(Theme.BACKGROUND);
        tampilkanLogin();
    }

    public void mulai() {
        setVisible(true);
    }

    /**
     * Dipakai oleh alat demo/screenshot dan pengujian UI. Login tetap divalidasi
     * melalui AplikasiKasir.
     */
    public void masukSebagai(String username, String password) {
        Pengguna p = app.login(username, password);
        root.removeAll();
        buildShell(p);
        root.revalidate();
        root.repaint();
        navigate("dashboard");
    }

    private void tampilkanLogin() {
        root.removeAll();
        JPanel login = new LoginPanel(app, this::setelahLogin);
        root.add(login, BorderLayout.CENTER);
        root.revalidate();
        root.repaint();
    }

    private void setelahLogin(Pengguna pengguna) {
        root.removeAll();
        buildShell(pengguna);
        root.revalidate();
        root.repaint();
        navigate("dashboard");
    }

    private void buildShell(Pengguna pengguna) {
        sidebar.removeAll();
        tombolNav.clear();
        halaman.clear();
        sidebar.setBackground(Theme.NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(232, 800));
        sidebar.setBorder(Theme.padding(22, 16, 18, 16));
        sidebar.add(brand());
        sidebar.add(Box.createVerticalStrut(26));
        sidebar.add(section("MENU UTAMA"));
        sidebar.add(Box.createVerticalStrut(8));

        tambahNav("dashboard", "Dashboard");
        if (pengguna.bolehKasir()) {
            tambahNav("kasir", "Kasir");
            tambahNav("shift", "Shift & Kas");
        }
        if (pengguna.bolehKelolaBarang()) {
            tambahNav("barang", "Data Barang");
            tambahNav("penerimaan", "Penerimaan");
        }
        if (pengguna.bolehKelolaPemasok()) {
            tambahNav("pemasok", "Pemasok");
        }
        if (pengguna.bolehAjukanRetur()) {
            tambahNav("retur", "Retur");
        }
        if (pengguna.bolehLaporan()) {
            tambahNav("laporan", "Laporan");
        }
        if (pengguna.bolehLihatJejak()) {
            tambahNav("jejak", "Jejak Perubahan");
        }
        JButton riwayat = navButton("Riwayat Transaksi");
        riwayat.addActionListener(e -> new RiwayatDialog(this, app).tampil());
        sidebar.add(riwayat);
        sidebar.add(Box.createVerticalGlue());

        JPanel kartuUser = new JPanel(new BorderLayout(10, 0));
        kartuUser.setOpaque(false);
        kartuUser.setMaximumSize(new Dimension(200, 58));
        JLabel inisial = new JLabel(initial(pengguna.nama()), SwingConstants.CENTER);
        inisial.setOpaque(true);
        inisial.setBackground(Theme.EMERALD);
        inisial.setForeground(Color.WHITE);
        inisial.setFont(new Font("Segoe UI", Font.BOLD, 15));
        inisial.setPreferredSize(new Dimension(40, 40));
        kartuUser.add(inisial, BorderLayout.WEST);
        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        labelPengguna = new JLabel(pengguna.nama());
        labelPengguna.setForeground(Color.WHITE);
        labelPengguna.setFont(Theme.FONT_BOLD);
        labelPeran = new JLabel(pengguna.labelPeran());
        labelPeran.setForeground(new Color(148, 163, 184));
        labelPeran.setFont(Theme.FONT_SMALL);
        info.add(labelPengguna);
        info.add(labelPeran);
        kartuUser.add(info, BorderLayout.CENTER);
        sidebar.add(kartuUser);
        sidebar.add(Box.createVerticalStrut(12));

        JButton logout = navButton("Keluar");
        logout.setForeground(new Color(252, 165, 165));
        logout.addActionListener(e -> logout());
        sidebar.add(logout);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBackground(Theme.BACKGROUND);
        kanan.add(buildTopbar(pengguna), BorderLayout.NORTH);

        content.removeAll();
        content.setLayout(cards);
        content.setBackground(Theme.BACKGROUND);
        halaman.put("dashboard", new DashboardPanel(app, this::navigate));
        if (pengguna.bolehKasir()) {
            halaman.put("kasir", new KasirPanel(app));
            halaman.put("shift", new ShiftPanel(app));
        }
        if (pengguna.bolehKelolaBarang()) {
            halaman.put("barang", new BarangPanel(app));
            halaman.put("penerimaan", new PenerimaanPanel(app));
        }
        if (pengguna.bolehKelolaPemasok()) halaman.put("pemasok", new PemasokPanel(app));
        if (pengguna.bolehAjukanRetur()) halaman.put("retur", new ReturPanel(app));
        if (pengguna.bolehLaporan()) halaman.put("laporan", new LaporanPanel(app));
        if (pengguna.bolehLihatJejak()) halaman.put("jejak", new JejakPanel(app));
        for (Map.Entry<String, JPanel> e : halaman.entrySet()) {
            content.add(e.getValue(), e.getKey());
        }
        kanan.add(content, BorderLayout.CENTER);
        root.add(sidebar, BorderLayout.WEST);
        root.add(kanan, BorderLayout.CENTER);
        updateStatus();
    }

    private JPanel brand() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(200, 50));
        JLabel logo = new JLabel("SM", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(Theme.EMERALD);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logo.setPreferredSize(new Dimension(40, 40));
        p.add(logo, BorderLayout.WEST);
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        JLabel nama = new JLabel("SinarMart");
        nama.setForeground(Color.WHITE);
        nama.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel sub = new JLabel("Point of Sale");
        sub.setForeground(new Color(148, 163, 184));
        sub.setFont(Theme.FONT_SMALL);
        teks.add(nama);
        teks.add(sub);
        p.add(teks, BorderLayout.CENTER);
        return p;
    }

    private JLabel section(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(100, 116, 139));
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setBorder(Theme.padding(0, 8, 0, 0));
        return l;
    }

    private void tambahNav(String key, String label) {
        JButton b = navButton(label);
        b.addActionListener(e -> navigate(key));
        tombolNav.put(key, b);
        sidebar.add(b);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private JButton navButton(String label) {
        JButton b = new Theme.FlatButton("  " + label);
        b.setFont(Theme.FONT_BOLD);
        b.setForeground(new Color(203, 213, 225));
        b.setBackground(Theme.NAVY);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(200, 40));
        b.setPreferredSize(new Dimension(200, 40));
        b.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buildTopbar(Pengguna pengguna) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                Theme.padding(11, 18, 11, 18)));

        JLabel toko = new JLabel("Toko Sinar Mart  -  Jl. Mawar No. 12");
        toko.setFont(Theme.FONT_SMALL);
        toko.setForeground(Theme.MUTED);
        bar.add(toko, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(statusPill);
        simulasi.setOpaque(false);
        simulasi.setFont(Theme.FONT_SMALL);
        simulasi.setSelected(app.isSimulasiResponsHilang());
        simulasi.addActionListener(e -> app.setSimulasiResponsHilang(simulasi.isSelected()));
        kanan.add(simulasi);
        tombolOnline.addActionListener(e -> toggleOnline());
        kanan.add(tombolOnline);
        tombolSync.addActionListener(e -> kirimAntrean());
        kanan.add(tombolSync);
        bar.add(kanan, BorderLayout.EAST);
        return bar;
    }

    public void navigate(String key) {
        JPanel target = halaman.get(key);
        if (target == null) return;
        halamanAktif = key;
        cards.show(content, key);
        for (Map.Entry<String, JButton> e : tombolNav.entrySet()) {
            boolean aktif = e.getKey().equals(key);
            JButton b = e.getValue();
            b.setBackground(aktif ? Theme.EMERALD : Theme.NAVY);
            b.setForeground(aktif ? Color.WHITE : new Color(203, 213, 225));
        }
        if (target instanceof Refreshable r) r.refreshData();
        updateStatus();
    }

    private void toggleOnline() {
        boolean menjadiOnline = !app.isOnline();
        app.setOnline(menjadiOnline);
        if (menjadiOnline) {
            var hasil = app.kirimUlang(simulasi.isSelected());
            Ui.info(this, "Koneksi tersambung.\n" + String.join("\n", hasil.log()));
        } else {
            Ui.info(this, "Koneksi diputus. Transaksi baru akan disimpan lokal dan masuk antrean.");
        }
        updateStatus();
        refreshHalaman();
    }

    private void kirimAntrean() {
        if (!app.isOnline()) {
            Ui.error(this, "Koneksi sedang offline. Sambungkan koneksi terlebih dahulu.");
            return;
        }
        var hasil = app.kirimUlang(simulasi.isSelected());
        updateStatus();
        refreshHalaman();
        Ui.info(this, String.join("\n", hasil.log()));
    }

    private void updateStatus() {
        statusPill.setStatus(app.isOnline(), app.jumlahMenungguKirim());
        tombolOnline.setText(app.isOnline() ? "Simulasikan Offline" : "Sambungkan Online");
        tombolOnline.setBackground(app.isOnline() ? new Color(254, 242, 242) : Theme.EMERALD_LIGHT);
        tombolOnline.setForeground(app.isOnline() ? Theme.DANGER : Theme.EMERALD_DARK);
        boolean siapKirim = app.isOnline() && app.jumlahMenungguKirim() > 0;
        tombolSync.setEnabled(siapKirim);
        tombolSync.setBackground(siapKirim ? Theme.EMERALD : new Color(226, 232, 240));
        tombolSync.setForeground(siapKirim ? Color.WHITE : Theme.MUTED);
        simulasi.setSelected(app.isSimulasiResponsHilang());
    }

    private void refreshHalaman() {
        JPanel aktif = halaman.get(halamanAktif);
        if (aktif instanceof Refreshable r) r.refreshData();
    }

    private void logout() {
        if (!Ui.konfirmasi(this, "Keluar dari aplikasi?")) return;
        app.logout();
        root.removeAll();
        tampilkanLogin();
    }

    private String initial(String nama) {
        if (nama == null || nama.isBlank()) return "?";
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) return bagian[0].substring(0, 1).toUpperCase();
        return (bagian[0].substring(0, 1) + bagian[bagian.length - 1].substring(0, 1)).toUpperCase();
    }
}
