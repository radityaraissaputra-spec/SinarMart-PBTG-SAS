package com.sinarmart.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Window;

public final class Ui {
    private Ui() {
    }

    public static void info(Component parent, String pesan) {
        tampilkanPesan(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void sukses(Component parent, String pesan) {
        tampilkanPesan(parent, pesan, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String pesan) {
        tampilkanPesan(parent, pesan, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private static void tampilkanPesan(Component parent, String pesan, String judul, int tipe) {
        JTextArea area = new JTextArea(pesan == null ? "" : pesan);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        area.setColumns(40);
        area.setBorder(null);
        JOptionPane.showMessageDialog(parent, area, judul, tipe);
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        Theme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    public static void lebarKolom(JTable table, int... lebar) {
        TableColumnModel cm = table.getColumnModel();
        for (int i = 0; i < lebar.length && i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    public static JPanel header(String judul, String subjudul) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.add(Theme.title(judul), BorderLayout.NORTH);
        p.add(Theme.muted(subjudul), BorderLayout.CENTER);
        return p;
    }

    public static JPanel statCard(String label, String nilai, String catatan, Color aksen) {
        JPanel p = Theme.card(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, aksen),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        Theme.padding(14, 16, 14, 16))));
        JLabel lLabel = Theme.muted(label);
        JLabel lNilai = new JLabel(nilai);
        lNilai.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lNilai.setForeground(Theme.TEXT);
        JLabel lCatatan = Theme.muted(catatan);
        p.add(lLabel, BorderLayout.NORTH);
        p.add(lNilai, BorderLayout.CENTER);
        p.add(lCatatan, BorderLayout.SOUTH);
        return p;
    }

    public static JPanel gridStat(JComponent... komponen) {
        JPanel p = new JPanel(new GridLayout(1, komponen.length, 12, 0));
        p.setOpaque(false);
        for (JComponent c : komponen) p.add(c);
        return p;
    }

    public static JPanel row(Component... komponen) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        for (Component c : komponen) p.add(c);
        return p;
    }

    public static JTextArea logArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(Theme.MONO);
        area.setBackground(new Color(15, 23, 42));
        area.setForeground(new Color(203, 213, 225));
        area.setBorder(Theme.padding(10, 11, 10, 11));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    public static void center(Window window) {
        window.setLocationRelativeTo(null);
    }

    public static JPanel fieldGroup(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(Theme.bold(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    public static JLabel badge(String text, Color warna) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SMALL);
        l.setForeground(warna);
        l.setBackground(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 24));
        l.setOpaque(true);
        l.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 90)),
                Theme.padding(3, 8, 3, 8)));
        return l;
    }

    public static Dimension size(int width, int height) {
        return new Dimension(width, height);
    }

    public static Frame frameOf(Component c) {
        Window w = javax.swing.SwingUtilities.getWindowAncestor(c);
        return w instanceof Frame f ? f : null;
    }
}
