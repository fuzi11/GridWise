package gridwise.ui;

import gridwise.controller.MicrogridController;
import gridwise.controller.SimulasiController;
import gridwise.exception.PenyimpananException;
import gridwise.exception.ValidasiException;
import gridwise.model.Baterai;
import gridwise.model.CatatanSimulasi;
import gridwise.model.Simulasi;
import gridwise.model.SkenarioCuaca;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard Operator untuk menjalankan simulasi dan memantau distribusi energi (UC04, UC05, UC07).
 */
public class SimulasiPanel extends JPanel {
    private final SimulasiController simulasiController;
    private final MicrogridController microgridController;

    private JTextField tfDurasi;
    private JComboBox<SkenarioCuaca> cbSkenario;

    private JLabel lblTotalProduksi;
    private JLabel lblTotalKonsumsi;
    private JLabel lblEnergiCadangan;
    private JLabel lblEnergiTerbuang;
    private JLabel lblJudulBaterai;
    private JLabel lblDetailBaterai;
    private JProgressBar barBaterai;

    private GrafikPanel panelGrafik;
    private DefaultListModel<String> modelPeringatan;
    private DefaultTableModel modelTabelJam;
    private Simulasi simulasiTerakhir;

    public SimulasiPanel(SimulasiController simulasiController, MicrogridController microgridController) {
        this.simulasiController = simulasiController;
        this.microgridController = microgridController;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buatPanelKontrolDanRingkasan(), BorderLayout.NORTH);
        add(buatPanelTengah(), BorderLayout.CENTER);
        add(buatPanelTabelBawah(), BorderLayout.SOUTH);

        tampilkanStatusAwalBaterai();
    }

    private JPanel buatPanelKontrolDanRingkasan() {
        JPanel container = new JPanel(new BorderLayout(8, 8));

        // Baris Kontrol Simulasi
        JPanel panelKontrol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelKontrol.setBorder(BorderFactory.createEtchedBorder());

        tfDurasi = new JTextField("24", 6);
        cbSkenario = new JComboBox<>(SkenarioCuaca.daftarBawaan().toArray(new SkenarioCuaca[0]));
        JButton btnJalankan = new JButton("Jalankan");
        JButton btnReset = new JButton("Atur ulang");

        panelKontrol.add(new JLabel("Durasi (jam):"));
        panelKontrol.add(tfDurasi);
        panelKontrol.add(new JLabel("Skenario cuaca:"));
        panelKontrol.add(cbSkenario);
        panelKontrol.add(btnJalankan);
        panelKontrol.add(btnReset);

        // 5 Kartu Ringkasan Energi & Level Baterai
        JPanel panelKartu = new JPanel(new GridLayout(1, 5, 8, 8));
        lblTotalProduksi = new JLabel("0,0 kWh");
        lblTotalKonsumsi = new JLabel("0,0 kWh");
        lblEnergiCadangan = new JLabel("0,0 kWh");
        lblEnergiTerbuang = new JLabel("0,0 kWh");

        panelKartu.add(buatKartu("Total produksi", lblTotalProduksi));
        panelKartu.add(buatKartu("Total konsumsi", lblTotalKonsumsi));
        panelKartu.add(buatKartu("Energi cadangan", lblEnergiCadangan));
        panelKartu.add(buatKartu("Energi terbuang", lblEnergiTerbuang));

        JPanel kartuBaterai = new JPanel(new BorderLayout(4, 4));
        kartuBaterai.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        lblJudulBaterai = new JLabel("Level baterai");
        barBaterai = new JProgressBar(0, 100);
        lblDetailBaterai = new JLabel("0% (0,0 / 0,0 kWh)");
        lblDetailBaterai.setFont(new Font("SansSerif", Font.BOLD, 12));

        kartuBaterai.add(lblJudulBaterai, BorderLayout.NORTH);
        kartuBaterai.add(barBaterai, BorderLayout.CENTER);
        kartuBaterai.add(lblDetailBaterai, BorderLayout.SOUTH);
        panelKartu.add(kartuBaterai);

        btnJalankan.addActionListener(e -> jalankan());
        btnReset.addActionListener(e -> aturUlangTampilan());

        container.add(panelKontrol, BorderLayout.NORTH);
        container.add(panelKartu, BorderLayout.CENTER);
        return container;
    }

    private JPanel buatKartu(String judul, JLabel lblNilai) {
        JPanel kartu = new JPanel(new BorderLayout(4, 4));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        JLabel lblTitle = new JLabel(judul);
        lblNilai.setFont(new Font("SansSerif", Font.BOLD, 18));
        kartu.add(lblTitle, BorderLayout.NORTH);
        kartu.add(lblNilai, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatPanelTengah() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel boxGrafik = new JPanel(new BorderLayout());
        boxGrafik.setBorder(BorderFactory.createTitledBorder("Produksi vs konsumsi per jam (kW)"));
        panelGrafik = new GrafikPanel();
        boxGrafik.add(panelGrafik, BorderLayout.CENTER);

        JPanel boxPeringatan = new JPanel(new BorderLayout());
        boxPeringatan.setBorder(BorderFactory.createTitledBorder("Peringatan"));
        modelPeringatan = new DefaultListModel<>();
        JList<String> listPeringatan = new JList<>(modelPeringatan);
        boxPeringatan.add(new JScrollPane(listPeringatan), BorderLayout.CENTER);

        panel.add(boxGrafik);
        panel.add(boxPeringatan);
        return panel;
    }

    private JPanel buatPanelTabelBawah() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Hasil per jam"));
        panel.setPreferredSize(new Dimension(0, 180));

        modelTabelJam = new DefaultTableModel(
                new String[]{"Jam", "Produksi (kWh)", "Konsumsi (kWh)", "Level baterai", "Cadangan (kWh)", "Terbuang (kWh)", "Beban diputus"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(modelTabelJam);
        tabel.setRowHeight(22);
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return panel;
    }

    public void jalankan() {
        try {
            int durasi = Integer.parseInt(tfDurasi.getText().trim());
            SkenarioCuaca sc = (SkenarioCuaca) cbSkenario.getSelectedItem();
            simulasiTerakhir = simulasiController.jalankanSimulasi(durasi, sc);
            tampilkanRingkasan(simulasiTerakhir);
            tampilkanPeringatan();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Durasi jam harus berupa bilangan bulat (1 - 168).", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (ValidasiException | PenyimpananException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Peringatan Simulasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void tampilkanRingkasan(Simulasi s) {
        lblTotalProduksi.setText(String.format("%.1f kWh", s.getTotalProduksi()));
        lblTotalKonsumsi.setText(String.format("%.1f kWh", s.getTotalKonsumsi()));
        lblEnergiCadangan.setText(String.format("%.1f kWh", s.getTotalCadangan()));
        lblEnergiTerbuang.setText(String.format("%.1f kWh", s.getTotalTerbuang()));

        Baterai bat = microgridController.getMicrogrid().getBaterai();
        double kapasitas = bat.getKapasitas();
        List<CatatanSimulasi> catatan = s.getDaftarCatatan();
        if (!catatan.isEmpty()) {
            CatatanSimulasi terakhir = catatan.get(catatan.size() - 1);
            int persen = (int) Math.round((terakhir.getLevelBaterai() / kapasitas) * 100.0);
            lblJudulBaterai.setText("Level baterai (jam " + terakhir.getJamKe() + ")");
            barBaterai.setValue(persen);
            lblDetailBaterai.setText(String.format("%d%% (%.1f / %.1f kWh)", persen, terakhir.getLevelBaterai(), kapasitas));
        }

        modelTabelJam.setRowCount(0);
        for (CatatanSimulasi c : catatan) {
            int persenJam = (int) Math.round((c.getLevelBaterai() / kapasitas) * 100.0);
            String diputus = c.getBebanDiputus().isEmpty() ? "-" : String.join(", ", c.getBebanDiputus());
            modelTabelJam.addRow(new Object[]{
                c.getJamKe(),
                String.format("%.2f", c.getTotalProduksi()),
                String.format("%.2f", c.getTotalKonsumsi()),
                persenJam + "%",
                String.format("%.2f", c.getEnergiCadangan()),
                String.format("%.2f", c.getEnergiTerbuang()),
                diputus
            });
        }

        panelGrafik.setData(catatan);
    }

    public void tampilkanPeringatan() {
        modelPeringatan.clear();
        if (simulasiTerakhir == null) {
            return;
        }
        for (CatatanSimulasi c : simulasiTerakhir.getDaftarCatatan()) {
            if (c.adaPeringatan()) {
                if (!c.getBebanDiputus().isEmpty()) {
                    modelPeringatan.addElement("Jam " + c.getJamKe() + ": beban diputus (" + String.join(", ", c.getBebanDiputus()) + ")");
                }
                if (c.isBateraiMinimum()) {
                    modelPeringatan.addElement("Jam " + c.getJamKe() + ": baterai mencapai batas minimum 20%");
                }
            }
        }
        if (modelPeringatan.isEmpty()) {
            modelPeringatan.addElement("Tidak ada peringatan. Seluruh beban terlayani dengan aman.");
        }
    }

    public void tampilkanStatusAwalBaterai() {
        Baterai bat = microgridController.getMicrogrid().getBaterai();
        int persen = (int) Math.round((bat.getLevelAwal() / bat.getKapasitas()) * 100.0);
        lblJudulBaterai.setText("Level baterai (awal)");
        barBaterai.setValue(persen);
        lblDetailBaterai.setText(String.format("%d%% (%.1f / %.1f kWh)", persen, bat.getLevelAwal(), bat.getKapasitas()));
    }

    private void aturUlangTampilan() {
        tfDurasi.setText("24");
        cbSkenario.setSelectedIndex(0);
        lblTotalProduksi.setText("0,0 kWh");
        lblTotalKonsumsi.setText("0,0 kWh");
        lblEnergiCadangan.setText("0,0 kWh");
        lblEnergiTerbuang.setText("0,0 kWh");
        modelPeringatan.clear();
        modelTabelJam.setRowCount(0);
        panelGrafik.setData(Collections.emptyList());
        tampilkanStatusAwalBaterai();
    }

    /**
     * Panel grafik garis sederhana untuk membandingkan kurva produksi dan konsumsi per jam.
     */
    private static class GrafikPanel extends JPanel {
        private List<CatatanSimulasi> data = Collections.emptyList();

        public void setData(List<CatatanSimulasi> data) {
            this.data = data == null ? Collections.emptyList() : data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padKiri = 45;
            int padKanan = 20;
            int padAtas = 28;
            int padBawah = 28;
            int w = getWidth() - padKiri - padKanan;
            int h = getHeight() - padAtas - padBawah;

            if (w <= 20 || h <= 20) return;

            // Legenda
            g2.setColor(new Color(0, 120, 60));
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawLine(padKiri, 14, padKiri + 25, 14);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Produksi", padKiri + 30, 18);

            Stroke dashed = new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6}, 0);
            g2.setColor(new Color(200, 60, 30));
            g2.setStroke(dashed);
            g2.drawLine(padKiri + 100, 14, padKiri + 125, 14);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Konsumsi", padKiri + 130, 18);

            // Sumbu
            g2.setStroke(new BasicStroke(1.0f));
            g2.setColor(Color.GRAY);
            g2.drawLine(padKiri, padAtas, padKiri, padAtas + h);
            g2.drawLine(padKiri, padAtas + h, padKiri + w, padAtas + h);

            if (data.isEmpty()) {
                g2.drawString("Jalankan simulasi untuk melihat grafik", padKiri + 20, padAtas + h / 2);
                return;
            }

            double maksY = 1.0;
            for (CatatanSimulasi c : data) {
                maksY = Math.max(maksY, Math.max(c.getTotalProduksi(), c.getTotalKonsumsi()));
            }
            maksY = Math.ceil(maksY);

            g2.drawString(String.format("%.0f kW", maksY), 5, padAtas + 10);
            g2.drawString("0 kW", 12, padAtas + h);
            g2.drawString("Jam 1", padKiri, padAtas + h + 16);
            g2.drawString("Jam " + data.size(), padKiri + w - 35, padAtas + h + 16);

            int n = data.size();
            int[] xPoints = new int[n];
            int[] yProd = new int[n];
            int[] yKons = new int[n];

            for (int i = 0; i < n; i++) {
                CatatanSimulasi c = data.get(i);
                xPoints[i] = (n == 1) ? padKiri + w / 2 : padKiri + (i * w) / (n - 1);
                yProd[i] = padAtas + h - (int) Math.round((c.getTotalProduksi() / maksY) * h);
                yKons[i] = padAtas + h - (int) Math.round((c.getTotalKonsumsi() / maksY) * h);
            }

            g2.setColor(new Color(0, 120, 60));
            g2.setStroke(new BasicStroke(2.2f));
            if (n > 1) g2.drawPolyline(xPoints, yProd, n);

            g2.setColor(new Color(200, 60, 30));
            g2.setStroke(dashed);
            if (n > 1) g2.drawPolyline(xPoints, yKons, n);
        }
    }
}