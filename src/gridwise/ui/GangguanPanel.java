package gridwise.ui;

import gridwise.controller.MicrogridController;
import gridwise.exception.PenyimpananException;
import gridwise.exception.ValidasiException;
import gridwise.model.StatusSumber;
import gridwise.model.SumberEnergi;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Antarmuka Operator untuk mengatur status gangguan/pemulihan sumber energi (UC06, SD04).
 */
public class GangguanPanel extends JPanel {
    private final MicrogridController controller;
    private DefaultTableModel modelTabel;
    private JTable tabelSumber;

    public GangguanPanel(MicrogridController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblJudul = new JLabel("Status Sumber Energi");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(lblJudul, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new String[]{"Nama", "Jenis", "Kapasitas (kW)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelSumber = new JTable(modelTabel);
        tabelSumber.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelSumber.setRowHeight(25);
        add(new JScrollPane(tabelSumber), BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnTerganggu = new JButton("Tandai Terganggu");
        JButton btnPulihkan = new JButton("Pulihkan (Aktif)");
        panelTombol.add(btnTerganggu);
        panelTombol.add(btnPulihkan);
        add(panelTombol, BorderLayout.SOUTH);

        btnTerganggu.addActionListener(e -> prosesUbahStatus(StatusSumber.TERGANGGU));
        btnPulihkan.addActionListener(e -> prosesUbahStatus(StatusSumber.AKTIF));

        tampilkanStatusSumber();
    }

    public void tampilkanStatusSumber() {
        modelTabel.setRowCount(0);
        for (SumberEnergi s : controller.getMicrogrid().getDaftarSumber()) {
            modelTabel.addRow(new Object[]{
                s.getNama(),
                s.getJenis(),
                s.getKapasitasMaks(),
                s.isAktif() ? "Aktif" : "Terganggu"
            });
        }
    }

    public void ubahStatus() {
        int row = tabelSumber.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih sumber energi terlebih dahulu.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String statusSaatIni = modelTabel.getValueAt(row, 3).toString();
        StatusSumber target = "Aktif".equalsIgnoreCase(statusSaatIni) ? StatusSumber.TERGANGGU : StatusSumber.AKTIF;
        prosesUbahStatus(target);
    }

    private void prosesUbahStatus(StatusSumber statusBaru) {
        int row = tabelSumber.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih sumber energi pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nama = modelTabel.getValueAt(row, 0).toString();
        String labelStatus = (statusBaru == StatusSumber.TERGANGGU) ? "Terganggu" : "Aktif";

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Ubah status \"" + nama + "\" menjadi " + labelStatus + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                controller.ubahStatusSumber(nama, statusBaru);
                tampilkanStatusSumber();
            } catch (ValidasiException | PenyimpananException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}