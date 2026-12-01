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
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Polygon;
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
 * Dashboard Operator modern untuk menjalankan simulasi dan memantau distribusi energi.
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

        setLayout(new BorderLayout(12, 12));
        setBackground(ThemeUI.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        add(buatPanelKontrolDanRingkasan(), BorderLayout.NORTH);
        add(buatPanelTengah(), BorderLayout.CENTER);
        add(buatPanelTabelBawah(), BorderLayout.SOUTH);

        tampilkanStatusAwalBaterai();
    }

    private JPanel buatPanelKontrolDanRingkasan() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setOpaque(false);

        // Baris Kontrol Simulasi
        ThemeUI.RoundedPanel panelKontrol = new ThemeUI.RoundedPanel(12, Color.WHITE, ThemeUI.BORDER_LIGHT);
        panelKontrol.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        panelKontrol.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        tfDurasi = new JTextField("24", 6);
        ThemeUI.styleTextField(tfDurasi);
        cbSkenario = new JComboBox<>(SkenarioCuaca.daftarBawaan().toArray(new SkenarioCuaca[0]));
        ThemeUI.styleComboBox(cbSkenario);

        JButton btnJalankan = ThemeUI.createPrimaryButton("Jalankan Simulasi");
        JButton btnReset = ThemeUI.createSecondaryButton("Atur Ulang");

        JLabel lblDur = new JLabel("Durasi (jam):");
        lblDur.setFont(ThemeUI.FONT_BOLD);
        lblDur.setForeground(ThemeUI.TEXT_SECONDARY);

        JLabel lblSken = new JLabel("Skenario Cuaca:");
        lblSken.setFont(ThemeUI.FONT_BOLD);
        lblSken.setForeground(ThemeUI.TEXT_SECONDARY);

        panelKontrol.add(lblDur);
        panelKontrol.add(tfDurasi);
        panelKontrol.add(lblSken);
        panelKontrol.add(cbSkenario);
        panelKontrol.add(btnJalankan);
        panelKontrol.add(btnReset);

        // 5 Kartu Ringkasan KPI
        JPanel panelKartu = new JPanel(new GridLayout(1, 5, 10, 10));
        panelKartu.setOpaque(false);

        lblTotalProduksi = new JLabel("0,0 kWh");
        lblTotalKonsumsi = new JLabel("0,0 kWh");
        lblEnergiCadangan = new JLabel("0,0 kWh");
        lblEnergiTerbuang = new JLabel("0,0 kWh");

        panelKartu.add(buatKartuKPI("TOTAL PRODUKSI", lblTotalProduksi, ThemeUI.PRIMARY_EMERALD));
        panelKartu.add(buatKartuKPI("TOTAL KONSUMSI", lblTotalKonsumsi, ThemeUI.ACCENT_BLUE));
        panelKartu.add(buatKartuKPI("ENERGI CADANGAN", lblEnergiCadangan, ThemeUI.ACCENT_AMBER));
        panelKartu.add(buatKartuKPI("ENERGI TERBUANG", lblEnergiTerbuang, ThemeUI.DANGER_RED));

        ThemeUI.RoundedPanel kartuBaterai = new ThemeUI.RoundedPanel(12, Color.WHITE, ThemeUI.BORDER_LIGHT);
        kartuBaterai.setLayout(new BorderLayout(4, 6));
        kartuBaterai.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        lblJudulBaterai = new JLabel("LEVEL BATERAI");
        lblJudulBaterai.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
        lblJudulBaterai.setForeground(ThemeUI.TEXT_SECONDARY);

        barBaterai = new JProgressBar(0, 100);
        barBaterai.setForeground(ThemeUI.PRIMARY_EMERALD);
        barBaterai.setBackground(new Color(226, 232, 240));
        barBaterai.setPreferredSize(new Dimension(0, 14));

        lblDetailBaterai = new JLabel("0% (0,0 / 0,0 kWh)");
        lblDetailBaterai.setFont(ThemeUI.FONT_BOLD);
        lblDetailBaterai.setForeground(ThemeUI.TEXT_PRIMARY);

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

    private JPanel buatKartuKPI(String judul, JLabel lblNilai, Color warnaAksen) {
        ThemeUI.RoundedPanel kartu = new ThemeUI.RoundedPanel(12, Color.WHITE, ThemeUI.BORDER_LIGHT);
        kartu.setLayout(new BorderLayout(4, 4));
        kartu.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
        lblTitle.setForeground(ThemeUI.TEXT_SECONDARY);

        lblNilai.setFont(ThemeUI.FONT_KPI);
        lblNilai.setForeground(warnaAksen);

        kartu.add(lblTitle, BorderLayout.NORTH);
        kartu.add(lblNilai, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatPanelTengah() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 12));
        panel.setOpaque(false);

        ThemeUI.RoundedPanel boxGrafik = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        boxGrafik.setLayout(new BorderLayout(6, 6));
        boxGrafik.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel lblGrafik = new JLabel("Grafik Produksi vs Konsumsi per Jam (kW)");
        lblGrafik.setFont(ThemeUI.FONT_SUBTITLE);
        lblGrafik.setForeground(ThemeUI.TEXT_PRIMARY);
        boxGrafik.add(lblGrafik, BorderLayout.NORTH);

        panelGrafik = new GrafikPanel();
        panelGrafik.setOpaque(false);
        boxGrafik.add(panelGrafik, BorderLayout.CENTER);

        ThemeUI.RoundedPanel boxPeringatan = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        boxPeringatan.setLayout(new BorderLayout(8, 8));
        boxPeringatan.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel lblWarn = new JLabel("Log Peringatan & Status Sistem");
        lblWarn.setFont(ThemeUI.FONT_SUBTITLE);
        lblWarn.setForeground(ThemeUI.TEXT_PRIMARY);
        boxPeringatan.add(lblWarn, BorderLayout.NORTH);

        modelPeringatan = new DefaultListModel<>();
        JList<String> listPeringatan = new JList<>(modelPeringatan);
        listPeringatan.setFont(ThemeUI.FONT_REGULAR);
        listPeringatan.setFixedCellHeight(26);
        listPeringatan.setBackground(new Color(248, 250, 252));

        JScrollPane scrollWarn = new JScrollPane(listPeringatan);
        scrollWarn.setBorder(BorderFactory.createLineBorder(ThemeUI.BORDER_LIGHT));
        boxPeringatan.add(scrollWarn, BorderLayout.CENTER);

        panel.add(boxGrafik);
        panel.add(boxPeringatan);
        return panel;
    }

    private JPanel buatPanelTabelBawah() {
        ThemeUI.RoundedPanel panel = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        panel.setLayout(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        panel.setPreferredSize(new Dimension(0, 195));

        JLabel lblTabel = new JLabel("Rincian Distribusi Energi per Jam");
        lblTabel.setFont(ThemeUI.FONT_SUBTITLE);
        lblTabel.setForeground(ThemeUI.TEXT_PRIMARY);
        panel.add(lblTabel, BorderLayout.NORTH);

        modelTabelJam = new DefaultTableModel(
                new String[]{"Jam ke-", "Produksi (kWh)", "Konsumsi (kWh)", "Level Baterai", "Cadangan (kWh)", "Terbuang (kWh)", "Beban Diputus"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(modelTabelJam);
        ThemeUI.styleTable(tabel);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUI.BORDER_LIGHT));
        panel.add(scroll, BorderLayout.CENTER);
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
            lblJudulBaterai.setText("LEVEL BATERAI (JAM " + terakhir.getJamKe() + ")");
            barBaterai.setValue(persen);
            barBaterai.setForeground(persen <= 20 ? ThemeUI.DANGER_RED : ThemeUI.PRIMARY_EMERALD);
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
                    modelPeringatan.addElement("[!] Jam " + c.getJamKe() + ": Beban diputus (" + String.join(", ", c.getBebanDiputus()) + ")");
                }
                if (c.isBateraiMinimum()) {
                    modelPeringatan.addElement("[!] Jam " + c.getJamKe() + ": Baterai mencapai batas minimum 20%");
                }
            }
        }
        if (modelPeringatan.isEmpty()) {
            modelPeringatan.addElement("[OK] Tidak ada peringatan. Seluruh beban terlayani dengan aman.");
        }
    }

    public void tampilkanStatusAwalBaterai() {
        Baterai bat = microgridController.getMicrogrid().getBaterai();
        int persen = (int) Math.round((bat.getLevelAwal() / bat.getKapasitas()) * 100.0);
        lblJudulBaterai.setText("LEVEL BATERAI (AWAL)");
        barBaterai.setValue(persen);
        barBaterai.setForeground(ThemeUI.PRIMARY_EMERALD);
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

            int padKiri = 48;
            int padKanan = 20;
            int padAtas = 28;
            int padBawah = 26;
            int w = getWidth() - padKiri - padKanan;
            int h = getHeight() - padAtas - padBawah;

            if (w <= 20 || h <= 20) return;

            // Legenda modern
            g2.setFont(ThemeUI.FONT_SMALL);
            g2.setColor(ThemeUI.PRIMARY_EMERALD);
            g2.fillRoundRect(padKiri, 6, 14, 14, 4, 4);
            g2.setColor(ThemeUI.TEXT_PRIMARY);
            g2.drawString("Produksi Terbarukan", padKiri + 20, 17);

            g2.setColor(ThemeUI.ACCENT_BLUE);
            g2.fillRoundRect(padKiri + 155, 6, 14, 14, 4, 4);
            g2.setColor(ThemeUI.TEXT_PRIMARY);
            g2.drawString("Konsumsi Beban", padKiri + 175, 17);

            // Garis grid horizontal halus
            g2.setColor(ThemeUI.BORDER_LIGHT);
            g2.setStroke(new BasicStroke(1.0f));
            for (int i = 0; i <= 4; i++) {
                int yGrid = padAtas + (i * h) / 4;
                g2.drawLine(padKiri, yGrid, padKiri + w, yGrid);
            }

            if (data.isEmpty()) {
                g2.setColor(ThemeUI.TEXT_SECONDARY);
                g2.drawString("Klik 'Jalankan Simulasi' untuk menampilkan kurva energi", padKiri + 25, padAtas + h / 2);
                return;
            }

            double maksY = 1.0;
            for (CatatanSimulasi c : data) {
                maksY = Math.max(maksY, Math.max(c.getTotalProduksi(), c.getTotalKonsumsi()));
            }
            maksY = Math.ceil(maksY);

            g2.setColor(ThemeUI.TEXT_SECONDARY);
            g2.drawString(String.format("%.0f kW", maksY), 4, padAtas + 8);
            g2.drawString("0 kW", 12, padAtas + h);
            g2.drawString("Jam 1", padKiri, padAtas + h + 16);
            g2.drawString("Jam " + data.size(), padKiri + w - 38, padAtas + h + 16);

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

            if (n > 1) {
                // Area gradasi di bawah kurva Produksi
                Polygon areaProd = new Polygon();
                areaProd.addPoint(xPoints[0], padAtas + h);
                for (int i = 0; i < n; i++) {
                    areaProd.addPoint(xPoints[i], yProd[i]);
                }
                areaProd.addPoint(xPoints[n - 1], padAtas + h);
                g2.setPaint(new GradientPaint(
                        0, padAtas, new Color(16, 185, 129, 75),
                        0, padAtas + h, new Color(16, 185, 129, 5)));
                g2.fillPolygon(areaProd);

                // Garis Produksi
                g2.setColor(ThemeUI.PRIMARY_EMERALD);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawPolyline(xPoints, yProd, n);

                // Garis Konsumsi (putus-putus biru)
                Stroke dashed = new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{6, 4}, 0);
                g2.setColor(ThemeUI.ACCENT_BLUE);
                g2.setStroke(dashed);
                g2.drawPolyline(xPoints, yKons, n);
            }
        }
    }
}