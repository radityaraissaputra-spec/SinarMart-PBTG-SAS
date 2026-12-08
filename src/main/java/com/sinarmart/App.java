package com.sinarmart;

import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Penyimpanan;
import com.sinarmart.ui.MainFrame;
import com.sinarmart.ui.Theme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        Theme.install();
        try {
            Path folderData = Path.of(args.length > 0 ? args[0] : "data");
            AplikasiKasir app = new AplikasiKasir(new Penyimpanan(folderData));
            SwingUtilities.invokeLater(() -> {
                MainFrame frame = new MainFrame(app);
                frame.mulai();
            });
        } catch (Throwable e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Aplikasi gagal dijalankan:\n" + e.getMessage(),
                    "SinarMart POS", JOptionPane.ERROR_MESSAGE);
        }
    }
}
