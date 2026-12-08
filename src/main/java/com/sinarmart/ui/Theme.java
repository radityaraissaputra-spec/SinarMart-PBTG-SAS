package com.sinarmart.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

public final class Theme {
    public static final Color NAVY = new Color(15, 23, 42);
    public static final Color NAVY_SOFT = new Color(30, 41, 59);
    public static final Color EMERALD = new Color(16, 185, 129);
    public static final Color EMERALD_DARK = new Color(5, 150, 105);
    public static final Color EMERALD_LIGHT = new Color(236, 253, 245);
    public static final Color BACKGROUND = new Color(248, 250, 252);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color TEXT = new Color(15, 23, 42);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color INFO = new Color(37, 99, 235);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font MONO = new Font("Consolas", Font.PLAIN, 13);

    private Theme() {
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Label.font", FONT);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("TextField.font", FONT);
        UIManager.put("PasswordField.font", FONT);
        UIManager.put("ComboBox.font", FONT);
        UIManager.put("Table.font", FONT);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("TabbedPane.font", FONT_BOLD);
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", FONT_BOLD);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showGrid", false);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 0));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
    }

    public static JButton button(String text, Color background, Color foreground) {
        JButton b = new FlatButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(background);
        b.setForeground(foreground);
        b.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton primary(String text) {
        return button(text, EMERALD, Color.WHITE);
    }

    public static JButton secondary(String text) {
        return button(text, new Color(241, 245, 249), TEXT);
    }

    public static JButton danger(String text) {
        return button(text, new Color(254, 242, 242), DANGER);
    }

    public static JButton ghost(String text) {
        return button(text, CARD, TEXT);
    }

    public static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(FONT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 11, 9, 11)));
        f.setBackground(Color.WHITE);
        return f;
    }

    public static JComboBox<String> combo(String... items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FONT);
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createEmptyBorder(5, 7, 5, 7));
        return c;
    }

    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return p;
    }

    public static JPanel plain(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(BACKGROUND);
        return p;
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel subtitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SUBTITLE);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL);
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel bold(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BOLD);
        l.setForeground(TEXT);
        return l;
    }

    public static JTextArea textArea() {
        JTextArea a = new JTextArea();
        a.setFont(FONT);
        a.setBackground(Color.WHITE);
        a.setForeground(TEXT);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
        return a;
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane s = new JScrollPane(view);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.getViewport().setBackground(CARD);
        s.getVerticalScrollBar().setUnitIncrement(18);
        return s;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 0));
        table.setSelectionBackground(EMERALD_LIGHT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(NAVY_SOFT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
    }

    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    public static class FlatButton extends JButton {
        public FlatButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color dasar = getBackground() == null ? EMERALD : getBackground();
            if (getModel().isPressed()) {
                dasar = dasar.darker();
            } else if (getModel().isRollover()) {
                dasar = campur(dasar, Color.WHITE, 0.12);
            }
            int arc = 10;
            g2.setColor(dasar);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }

        private Color campur(Color a, Color b, double rasio) {
            int r = (int) Math.round(a.getRed() * (1 - rasio) + b.getRed() * rasio);
            int g = (int) Math.round(a.getGreen() * (1 - rasio) + b.getGreen() * rasio);
            int bl = (int) Math.round(a.getBlue() * (1 - rasio) + b.getBlue() * rasio);
            return new Color(r, g, bl);
        }
    }

    public static class GradientPanel extends JPanel {
        private final Color from;
        private final Color to;

        public GradientPanel(LayoutManager layout, Color from, Color to) {
            super(layout);
            this.from = from;
            this.to = to;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setPaint(new GradientPaint(0, 0, from, getWidth(), getHeight(), to));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class StatusPill extends JLabel {
        private Color dotColor = EMERALD;

        public StatusPill() {
            setFont(FONT_BOLD);
            setForeground(TEXT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(7, 20, 7, 12)));
            setOpaque(true);
            setBackground(CARD);
        }

        public void setStatus(boolean online, int antrean) {
            this.dotColor = online ? EMERALD : DANGER;
            setText((online ? "ONLINE" : "OFFLINE") + "  |  Antrean: " + antrean);
            setForeground(online ? EMERALD_DARK : DANGER);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(dotColor);
            g2.fillOval(8, getHeight() / 2 - 4, 8, 8);
            g2.setStroke(new BasicStroke(0));
            g2.dispose();
        }
    }
}
