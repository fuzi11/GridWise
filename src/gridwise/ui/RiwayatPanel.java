package gridwise.ui;

import gridwise.controller.SimulasiController;
import gridwise.exception.PenyimpananException;
import gridwise.model.CatatanSimulasi;
import gridwise.model.Simulasi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
 * Antarmuka Operator modern untuk melihat daftar dan detail riwayat simulasi tersimpan.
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
        setLayout(new BorderLayout(14, 14));
        setBackground(ThemeUI.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        // Kartu Kiri: Daftar Simulasi
        ThemeUI.RoundedPanel cardKiri = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        cardKiri.setLayout(new BorderLayout(10, 10));
        cardKiri.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        cardKiri.setPreferredSize(new Dimension(390, 0));

        JLabel lblDaftar = new JLabel("Daftar Riwayat Simulasi");
        lblDaftar.setFont(ThemeUI.FONT_SUBTITLE);
        lblDaftar.setForeground(ThemeUI.TEXT_PRIMARY);
        cardKiri.add(lblDaftar, BorderLayout.NORTH);

        modelDaftar = new DefaultTableModel(
                new String[]{"ID", "Waktu Mulai", "Durasi", "Skenario"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelDaftar = new JTable(modelDaftar);
        ThemeUI.styleTable(tabelDaftar);
        tabelDaftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollDaftar = new JScrollPane(tabelDaftar);
        scrollDaftar.setBorder(BorderFactory.createLineBorder(ThemeUI.BORDER_LIGHT));
        cardKiri.add(scrollDaftar, BorderLayout.CENTER);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelBtn.setOpaque(false);
        JButton btnDetail = ThemeUI.createBlueButton("Lihat Detail");
        JButton btnSegarkan = ThemeUI.createSecondaryButton("Segarkan");
        panelBtn.add(btnDetail);
        panelBtn.add(btnSegarkan);
        cardKiri.add(panelBtn, BorderLayout.SOUTH);

        // Kartu Kanan: Ringkasan & Hasil per Jam
        ThemeUI.RoundedPanel cardKanan = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        cardKanan.setLayout(new BorderLayout(10, 10));
        cardKanan.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel panelAtasKanan = new JPanel(new BorderLayout(6, 6));
        panelAtasKanan.setOpaque(false);
        lblJudulDetail = new JLabel("Ringkasan Simulasi");
        lblJudulDetail.setFont(ThemeUI.FONT_SUBTITLE);
        lblJudulDetail.setForeground(ThemeUI.TEXT_PRIMARY);
        panelAtasKanan.add(lblJudulDetail, BorderLayout.NORTH);

        modelRingkasan = new DefaultTableModel(
                new String[]{"Produksi (kWh)", "Konsumsi (kWh)", "Cadangan (kWh)", "Terbuang (kWh)", "Jam Beban Diputus"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelRingkasan = new JTable(modelRingkasan);
        ThemeUI.styleTable(tabelRingkasan);
        JScrollPane scrollRingkasan = new JScrollPane(tabelRingkasan);
        scrollRingkasan.setBorder(BorderFactory.createLineBorder(ThemeUI.BORDER_LIGHT));
        scrollRingkasan.setPreferredSize(new Dimension(0, 72));
        panelAtasKanan.add(scrollRingkasan, BorderLayout.CENTER);

        JPanel panelBawahKanan = new JPanel(new BorderLayout(6, 6));
        panelBawahKanan.setOpaque(false);
        JLabel lblHasilJam = new JLabel("Catatan Hasil per Jam");
        lblHasilJam.setFont(ThemeUI.FONT_BOLD);
        lblHasilJam.setForeground(ThemeUI.TEXT_SECONDARY);
        panelBawahKanan.add(lblHasilJam, BorderLayout.NORTH);

        modelDetailJam = new DefaultTableModel(
                new String[]{"Jam", "Produksi (kWh)", "Konsumsi (kWh)", "Baterai (kWh)", "Cadangan (kWh)", "Terbuang (kWh)", "Beban Diputus"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelDetail = new JTable(modelDetailJam);
        ThemeUI.styleTable(tabelDetail);
        JScrollPane scrollDetail = new JScrollPane(tabelDetail);
        scrollDetail.setBorder(BorderFactory.createLineBorder(ThemeUI.BORDER_LIGHT));
        panelBawahKanan.add(scrollDetail, BorderLayout.CENTER);

        cardKanan.add(panelAtasKanan, BorderLayout.NORTH);
        cardKanan.add(panelBawahKanan, BorderLayout.CENTER);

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

        add(cardKiri, BorderLayout.WEST);
        add(cardKanan, BorderLayout.CENTER);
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

            lblJudulDetail.setText("Ringkasan Simulasi #" + s.getId() + " — Skenario " + s.getSkenario().getNama());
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