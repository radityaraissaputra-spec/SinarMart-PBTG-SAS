package com.sinarmart.ui;

import com.sinarmart.model.Pengguna;
import com.sinarmart.service.AplikasiKasir;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {
    private final AplikasiKasir app;
    private final Consumer<Pengguna> onLogin;
    private final JTextField username = Theme.field();
    private final JPasswordField password = new JPasswordField();
    private final JLabel pesan = new JLabel(" ");

    public LoginPanel(AplikasiKasir app, Consumer<Pengguna> onLogin) {
        this.app = app;
        this.onLogin = onLogin;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        add(brandPanel(), BorderLayout.WEST);
        add(formPanel(), BorderLayout.CENTER);
    }

    private JPanel brandPanel() {
        Theme.GradientPanel panel = new Theme.GradientPanel(new GridBagLayout(), Theme.NAVY, new Color(6, 78, 59));
        panel.setBorder(Theme.padding(44, 42, 44, 42));
        panel.setPreferredSize(new Dimension(400, 720));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("SM", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(Theme.EMERALD);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(logo);
        isi.add(Box.createVerticalStrut(28));

        JLabel kecil = new JLabel("POINT OF SALE");
        kecil.setForeground(new Color(167, 243, 208));
        kecil.setFont(new Font("Segoe UI", Font.BOLD, 12));
        kecil.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(kecil);

        JLabel judul = new JLabel("<html>Kasir modern<br>untuk Sinar Mart.</html>");
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 34));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(judul);
        isi.add(Box.createVerticalStrut(18));

        JLabel desk = new JLabel("<html>Transaksi cepat, stok terkendali, struk rapi,<br>dan sinkronisasi aman saat jaringan terputus.</html>");
        desk.setForeground(new Color(203, 213, 225));
        desk.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desk.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(desk);
        isi.add(Box.createVerticalStrut(40));

        isi.add(fitur("Transaksi & validasi aturan bisnis"));
        isi.add(Box.createVerticalStrut(12));
        isi.add(fitur("Struk pratinjau dan simpan .txt"));
        isi.add(Box.createVerticalStrut(12));
        isi.add(fitur("Offline-to-online tanpa transaksi ganda"));
        isi.add(Box.createVerticalStrut(12));
        isi.add(fitur("Laporan penjualan dan laba kotor"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(isi, gbc);
        return panel;
    }

    private JLabel fitur(String teks) {
        JLabel l = new JLabel("  +  " + teks);
        l.setForeground(new Color(226, 232, 240));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel formPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BACKGROUND);
        wrapper.setBorder(Theme.padding(24, 28, 24, 28));

        JPanel card = Theme.card(new BorderLayout(0, 20));
        
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                Theme.padding(30, 32, 28, 32)));

        JPanel atas = new JPanel(new BorderLayout(0, 6));
        atas.setOpaque(false);
        atas.add(Theme.title("Masuk ke Aplikasi"), BorderLayout.NORTH);
        atas.add(Theme.muted("Gunakan akun sesuai hak akses."), BorderLayout.CENTER);
        card.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 12, 0);

        username.setPreferredSize(new Dimension(300, 40));
        username.setToolTipText("rina / admin_gudang / pemilik");
        tengah.add(Ui.fieldGroup("Username", username), g);

        g.gridy++;
        password.setFont(Theme.FONT);
        password.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(9, 11, 9, 11)));
        tengah.add(Ui.fieldGroup("Password", password), g);

        g.gridy++;
        pesan.setForeground(Theme.DANGER);
        pesan.setFont(Theme.FONT_SMALL);
        tengah.add(pesan, g);

        g.gridy++;
        JButton masuk = Theme.primary("Masuk");
        masuk.setPreferredSize(new Dimension(300, 42));
        masuk.addActionListener(e -> login());
        tengah.add(masuk, g);

        g.gridy++;
        JPanel demo = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        demo.setOpaque(false);
        demo.add(Theme.muted("Akun demo:"));
        demo.add(akun("rina"));
        demo.add(akun("admin_gudang"));
        demo.add(akun("pemilik"));
        tengah.add(demo, g);
        card.add(tengah, BorderLayout.CENTER);

        JLabel footer = Theme.muted("Password semua akun demo: uji12345");
        card.add(footer, BorderLayout.SOUTH);

        GridBagConstraints wg = new GridBagConstraints();
        wg.gridx = 0;
        wg.gridy = 0;
        wg.weightx = 1;
        wg.weighty = 1;
        wg.fill = GridBagConstraints.BOTH;
        wrapper.add(card, wg);
        username.addActionListener(e -> password.requestFocus());
        password.addActionListener(e -> login());
        return wrapper;
    }

    private JButton akun(String nama) {
        JButton b = new JButton(nama);
        b.setFont(Theme.FONT_SMALL);
        b.setForeground(Theme.EMERALD_DARK);
        b.setBackground(Theme.EMERALD_LIGHT);
        b.setBorder(BorderFactory.createEmptyBorder(5, 9, 5, 9));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            username.setText(nama);
            password.setText("uji12345");
            pesan.setText(" ");
        });
        return b;
    }

    private void login() {
        try {
            Pengguna p = app.login(username.getText(), new String(password.getPassword()));
            onLogin.accept(p);
        } catch (RuntimeException e) {
            pesan.setText(e.getMessage());
        }
    }
}
