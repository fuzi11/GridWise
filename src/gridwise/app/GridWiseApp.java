package gridwise.app;

import gridwise.controller.MicrogridController;
import gridwise.controller.SimulasiController;
import gridwise.exception.PenyimpananException;
import gridwise.model.Microgrid;
import gridwise.model.PengelolaDistribusi;
import gridwise.repository.KoneksiDatabase;
import gridwise.repository.MicrogridRepository;
import gridwise.repository.MySQLMicrogridRepository;
import gridwise.repository.MySQLSimulasiRepository;
import gridwise.repository.SimulasiRepository;
import gridwise.ui.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk utama aplikasi desktop GridWise.
 */
public class GridWiseApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            try {
                KoneksiDatabase koneksi = KoneksiDatabase.getInstance();
                koneksi.inisialisasiSkema();

                MicrogridRepository microgridRepo = new MySQLMicrogridRepository(koneksi);
                SimulasiRepository simulasiRepo = new MySQLSimulasiRepository(koneksi);

                Microgrid microgrid = microgridRepo.muat();
                PengelolaDistribusi pengelola = new PengelolaDistribusi();

                MicrogridController mgController = new MicrogridController(microgrid, microgridRepo);
                SimulasiController simController = new SimulasiController(microgrid, pengelola, simulasiRepo);

                MainFrame frame = new MainFrame(mgController, simController);
                frame.setVisible(true);
            } catch (PenyimpananException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal memulai aplikasi:\n" + ex.getMessage(),
                        "Kesalahan Basis Data",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}