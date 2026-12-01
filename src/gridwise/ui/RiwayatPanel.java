package gridwise.ui;

import gridwise.controller.SimulasiController;
import gridwise.exception.PenyimpananException;
import gridwise.model.CatatanSimulasi;
import gridwise.model.Simulasi;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;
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
 * Antarmuka Operator untuk melihat daftar dan detail riwayat simulasi tersimpan (UC08, F10).
 */
public class RiwayatPanel extends JPanel {
    private final SimulasiController controller;
    private DefaultTableModel modelDaftar;
    private JTable tabelDaftar;
    private JLabel lblJudulDetail;
    private DefaultTableModel modelRingkasan;
    private DefaultTableModel modelDetailJam;

    public RiwayatPanel(SimulasiController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Panel Kiri: Daftar Simulasi
        JPanel panelKiri = new JPanel(new BorderLayout(8, 8));
        panelKiri.setPreferredSize(new Dimension(380, 0));
        JLabel lblDaftar = new JLabel("Daftar Simulasi");
        lblDaftar.setFont(new Font("SansSerif", Font.BOLD, 14));
        panelKiri.add(lblDaftar, BorderLayout.NORTH);

        modelDaftar = new DefaultTableModel(
                new String[]{"ID", "Waktu mulai", "Durasi", "Skenario"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelDaftar = new JTable(modelDaftar);
        tabelDaftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelDaftar.setRowHeight(24);
        panelKiri.add(new JScrollPane(tabelDaftar), BorderLayout.CENTER);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnDetail = new JButton("Lihat Detail");
        JButton btnSegarkan = new JButton("Segarkan");
        panelBtn.add(btnDetail);
        panelBtn.add(btnSegarkan);
        panelKiri.add(panelBtn, BorderLayout.SOUTH);

        // Panel Kanan: Ringkasan & Hasil per Jam
        JPanel panelKanan = new JPanel(new BorderLayout(8, 8));

        JPanel panelAtasKanan = new JPanel(new BorderLayout(6, 6));
        lblJudulDetail = new JLabel("Ringkasan Simulasi");
        lblJudulDetail.setFont(new Font("SansSerif", Font.BOLD, 14));
        panelAtasKanan.add(lblJudulDetail, BorderLayout.NORTH);

        modelRingkasan = new DefaultTableModel(
                new String[]{"Produksi (kWh)", "Konsumsi (kWh)", "Cadangan (kWh)", "Terbuang (kWh)", "Jam beban diputus"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelRingkasan = new JTable(modelRingkasan);
        tabelRingkasan.setRowHeight(24);
        JScrollPane scrollRingkasan = new JScrollPane(tabelRingkasan);
        scrollRingkasan.setPreferredSize(new Dimension(0, 55));
        panelAtasKanan.add(scrollRingkasan, BorderLayout.CENTER);

        JPanel panelBawahKanan = new JPanel(new BorderLayout(6, 6));
        JLabel lblHasilJam = new JLabel("Hasil per jam");
        lblHasilJam.setFont(new Font("SansSerif", Font.BOLD, 13));
        panelBawahKanan.add(lblHasilJam, BorderLayout.NORTH);

        modelDetailJam = new DefaultTableModel(
                new String[]{"Jam", "Produksi (kWh)", "Konsumsi (kWh)", "Baterai (kWh)", "Cadangan (kWh)", "Terbuang (kWh)", "Beban diputus"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelDetail = new JTable(modelDetailJam);
        tabelDetail.setRowHeight(23);
        panelBawahKanan.add(new JScrollPane(tabelDetail), BorderLayout.CENTER);

        panelKanan.add(panelAtasKanan, BorderLayout.NORTH);
        panelKanan.add(panelBawahKanan, BorderLayout.CENTER);

        btnDetail.addActionListener(e -> {
            int row = tabelDaftar.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih riwayat simulasi pada daftar terlebih dahulu.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int id = Integer.parseInt(modelDaftar.getValueAt(row, 0).toString());
            tampilkanDetail(id);
        });

        btnSegarkan.addActionListener(e -> tampilkanRiwayat());

        add(panelKiri, BorderLayout.WEST);
        add(panelKanan, BorderLayout.CENTER);
        tampilkanRiwayat();
    }

    public void tampilkanRiwayat() {
        try {
            List<Simulasi> daftar = controller.ambilRiwayat();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
            modelDaftar.setRowCount(0);
            for (Simulasi s : daftar) {
                modelDaftar.addRow(new Object[]{
                    s.getId(),
                    s.getWaktuMulai().format(fmt),
                    s.getDurasiJam() + " jam",
                    s.getSkenario().getNama()
                });
            }
            if (!daftar.isEmpty()) {
                tabelDaftar.setRowSelectionInterval(0, 0);
                tampilkanDetail(daftar.get(0).getId());
            }
        } catch (PenyimpananException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void tampilkanDetail(int id) {
        try {
            Simulasi s = controller.ambilDetail(id);
            if (s == null) return;

            lblJudulDetail.setText("Ringkasan Simulasi #" + s.getId() + " (" + s.getSkenario().getNama() + ")");
            modelRingkasan.setRowCount(0);
            modelRingkasan.addRow(new Object[]{
                String.format("%.1f", s.getTotalProduksi()),
                String.format("%.1f", s.getTotalKonsumsi()),
                String.format("%.1f", s.getTotalCadangan()),
                String.format("%.1f", s.getTotalTerbuang()),
                s.getJumlahJamBebanDiputus()
            });

            modelDetailJam.setRowCount(0);
            for (CatatanSimulasi c : s.getDaftarCatatan()) {
                String diputus = c.getBebanDiputus().isEmpty() ? "-" : String.join(", ", c.getBebanDiputus());
                modelDetailJam.addRow(new Object[]{
                    c.getJamKe(),
                    String.format("%.2f", c.getTotalProduksi()),
                    String.format("%.2f", c.getTotalKonsumsi()),
                    String.format("%.2f", c.getLevelBaterai()),
                    String.format("%.2f", c.getEnergiCadangan()),
                    String.format("%.2f", c.getEnergiTerbuang()),
                    diputus
                });
            }
        } catch (PenyimpananException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
}