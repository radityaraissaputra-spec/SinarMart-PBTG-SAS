package com.sinarmart.ui;

import com.sinarmart.model.JejakPerubahan;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Format;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Lihat jejak perubahan data. Padanan tabel {@code jejak_perubahan} di basis data.
 * Hanya pemilik yang dapat membuka halaman ini.
 */
public class JejakPanel extends JPanel implements Refreshable {
    private final AplikasiKasir app;
    private final DefaultTableModel model = Ui.model("Waktu", "Pengguna", "Tabel", "Aksi",
            "Nilai Lama", "Nilai Baru", "Alasan");
    private final JTable tabel = Ui.table(model);
    private final JTextField cari = Theme.field();
    private final JComboBox<String> tabelFilter = Theme.combo("Semua tabel", "barang", "transaksi",
            "shift", "retur", "penerimaan", "pemasok");

    public JejakPanel(AplikasiKasir app) {
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 14));
        setBorder(Theme.padding(22, 24, 22, 24));

        add(Ui.header("Jejak Perubahan",
                "Audit trail aksi penting: tambah/ubah barang, transaksi, shift, retur, penerimaan, dan pemasok."),
                BorderLayout.NORTH);

        JPanel card = Theme.card(new BorderLayout(0, 10));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);
        cari.setPreferredSize(Ui.size(260, 36));
        cari.setToolTipText("Cari pengguna, aksi, nilai, atau alasan");
        filter.add(Theme.muted("Cari"));
        filter.add(cari);
        filter.add(Theme.muted("Tabel"));
        filter.add(tabelFilter);
        card.add(filter, BorderLayout.NORTH);

        Ui.lebarKolom(tabel, 150, 110, 100, 150, 220, 220, 260);
        card.add(Theme.scroll(tabel), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });
        tabelFilter.addActionListener(e -> terapkanFilter());
        refreshData();
    }

    @Override
    public void refreshData() {
        terapkanFilter();
    }

    private void terapkanFilter() {
        String kata = cari.getText() == null ? "" : cari.getText().trim().toLowerCase();
        String tabelDipilih = String.valueOf(tabelFilter.getSelectedItem());
        List<JejakPerubahan> data = app.semuaJejak().stream()
                .filter(j -> "Semua tabel".equals(tabelDipilih) || j.tabel().equalsIgnoreCase(tabelDipilih))
                .filter(j -> kata.isEmpty() || (j.pengguna() + " " + j.aksi() + " " + j.nilaiLama() + " "
                        + j.nilaiBaru() + " " + j.alasan()).toLowerCase().contains(kata))
                .sorted(java.util.Comparator.comparing(JejakPerubahan::waktu).reversed())
                .toList();
        model.setRowCount(0);
        for (JejakPerubahan j : data) {
            model.addRow(new Object[]{
                    Format.tanggalJam(j.waktu()), j.pengguna(), j.tabel(), j.aksi(),
                    j.nilaiLama(), j.nilaiBaru(), j.alasan()
            });
        }
    }
}
