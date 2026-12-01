package gridwise.ui;

import gridwise.controller.MicrogridController;
import gridwise.controller.SimulasiController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTabbedPane;

/**
 * Jendela utama aplikasi GridWise dengan layar pemilihan peran Admin dan Operator.
 */
public class MainFrame extends JFrame {
    private final MicrogridController microgridController;
    private final SimulasiController simulasiController;

    public MainFrame(MicrogridController microgridController, SimulasiController simulasiController) {
        this.microgridController = microgridController;
        this.simulasiController = simulasiController;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        tampilkanLayarPilihPeran();
    }

    private void tampilkanLayarPilihPeran() {
        setTitle("GridWise - Pilih Peran");
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblJudul = new JLabel("Selamat datang di GridWise");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel lblSub = new JLabel("Pilih peran untuk melanjutkan:");
        JRadioButton rbAdmin = new JRadioButton("Admin  - kelola sumber energi, baterai, dan beban", true);
        JRadioButton rbOperator = new JRadioButton("Operator - jalankan simulasi, atur gangguan, lihat riwayat");

        ButtonGroup grup = new ButtonGroup();
        grup.add(rbAdmin);
        grup.add(rbOperator);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnMasuk = new JButton("Masuk");
        JButton btnKeluar = new JButton("Keluar");
        panelTombol.add(btnMasuk);
        panelTombol.add(btnKeluar);

        gbc.gridx = 0; gbc.gridy = 0; panel.add(lblJudul, gbc);
        gbc.gridy = 1; panel.add(lblSub, gbc);
        gbc.gridy = 2; panel.add(rbAdmin, gbc);
        gbc.gridy = 3; panel.add(rbOperator, gbc);
        gbc.gridy = 4; gbc.anchor = GridBagConstraints.EAST; panel.add(panelTombol, gbc);

        btnMasuk.addActionListener(e -> {
            if (rbAdmin.isSelected()) {
                tampilkanWorkspaceAdmin();
            } else {
                tampilkanWorkspaceOperator();
            }
        });
        btnKeluar.addActionListener(e -> System.exit(0));

        add(panel, BorderLayout.CENTER);
        setSize(520, 300);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private void tampilkanWorkspaceAdmin() {
        setTitle("GridWise - Konfigurasi Microgrid (Admin)");
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        add(buatHeaderPeran("Peran Aktif: Admin (" + microgridController.getMicrogrid().getNama() + ")"), BorderLayout.NORTH);
        add(new KonfigurasiPanel(microgridController), BorderLayout.CENTER);

        setSize(1020, 620);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private void tampilkanWorkspaceOperator() {
        setTitle("GridWise - Simulasi dan Dashboard (Operator)");
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        SimulasiPanel simulasiPanel = new SimulasiPanel(simulasiController, microgridController);
        GangguanPanel gangguanPanel = new GangguanPanel(microgridController);
        RiwayatPanel riwayatPanel = new RiwayatPanel(simulasiController);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Simulasi", simulasiPanel);
        tabs.addTab("Gangguan Sumber", gangguanPanel);
        tabs.addTab("Riwayat", riwayatPanel);

        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 0) {
                simulasiPanel.tampilkanStatusAwalBaterai();
            } else if (idx == 1) {
                gangguanPanel.tampilkanStatusSumber();
            } else if (idx == 2) {
                riwayatPanel.tampilkanRiwayat();
            }
        });

        add(buatHeaderPeran("Peran Aktif: Operator (" + microgridController.getMicrogrid().getNama() + ")"), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setSize(1080, 720);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private JPanel buatHeaderPeran(String teksPeran) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        JLabel lbl = new JLabel(teksPeran);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnGantiPeran = new JButton("Ganti Peran");
        btnGantiPeran.addActionListener(e -> tampilkanLayarPilihPeran());

        header.add(lbl, BorderLayout.WEST);
        header.add(btnGantiPeran, BorderLayout.EAST);
        return header;
    }
}