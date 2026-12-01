package gridwise.ui;

import gridwise.controller.MicrogridController;
import gridwise.exception.PenyimpananException;
import gridwise.exception.ValidasiException;
import gridwise.model.StatusSumber;
import gridwise.model.SumberEnergi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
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
 * Antarmuka Operator modern untuk mengatur gangguan/pemulihan sumber energi.
 */
public class GangguanPanel extends JPanel {
    private final MicrogridController controller;
    private DefaultTableModel modelTabel;
    private JTable tabelSumber;

    public GangguanPanel(MicrogridController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(12, 12));
        setBackground(ThemeUI.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        ThemeUI.RoundedPanel card = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.setOpaque(false);
        JLabel lblJudul = new JLabel("Manajemen Status Operasional & Gangguan Sumber Energi");
        lblJudul.setFont(ThemeUI.FONT_SUBTITLE);
        lblJudul.setForeground(ThemeUI.TEXT_PRIMARY);
        JLabel lblSub = new JLabel("Sumber yang ditandai 'Terganggu' tidak akan menyuplai daya pada simulasi berikutnya (BR06).");
        lblSub.setFont(ThemeUI.FONT_SMALL);
        lblSub.setForeground(ThemeUI.TEXT_SECONDARY);
        header.add(lblJudul, BorderLayout.NORTH);
        header.add(lblSub, BorderLayout.SOUTH);
        card.add(header, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new String[]{"Nama Sumber", "Jenis", "Kapasitas (kW)", "Status Operasional"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelSumber = new JTable(modelTabel);
        ThemeUI.styleTable(tabelSumber);
        tabelSumber.getColumnModel().getColumn(3).setCellRenderer(new ThemeUI.StatusBadgeRenderer());
        tabelSumber.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabelSumber);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUI.BORDER_LIGHT));
        card.add(scroll, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panelTombol.setOpaque(false);
        JButton btnTerganggu = ThemeUI.createDangerButton("Tandai Terganggu");
        JButton btnPulihkan = ThemeUI.createPrimaryButton("Pulihkan (Aktif)");
        panelTombol.add(btnTerganggu);
        panelTombol.add(btnPulihkan);
        card.add(panelTombol, BorderLayout.SOUTH);

        btnTerganggu.addActionListener(e -> prosesUbahStatus(StatusSumber.TERGANGGU));
        btnPulihkan.addActionListener(e -> prosesUbahStatus(StatusSumber.AKTIF));

        add(card, BorderLayout.CENTER);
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
                "Konfirmasi Perubahan Status",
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