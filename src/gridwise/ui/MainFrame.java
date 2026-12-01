package gridwise.ui;

import gridwise.controller.MicrogridController;
import gridwise.controller.SimulasiController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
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
 * Jendela utama aplikasi GridWise dengan tampilan modern.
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
        setTitle("GridWise - Renewable Energy Microgrid Simulator");
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JPanel latarGelap = new JPanel(new GridBagLayout());
        latarGelap.setBackground(ThemeUI.BG_DARK);

        ThemeUI.RoundedPanel kartuLogin = new ThemeUI.RoundedPanel(18, Color.WHITE, null);
        kartuLogin.setLayout(new BorderLayout(16, 16));
        kartuLogin.setBorder(BorderFactory.createEmptyBorder(28, 34, 28, 34));

        // Header Kartu
        JPanel headerKartu = new JPanel(new GridLayout(3, 1, 2, 4));
        headerKartu.setOpaque(false);

        JLabel lblBadge = new JLabel("RENEWABLE ENERGY MICROGRID SIMULATOR");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(ThemeUI.PRIMARY_EMERALD);

        JLabel lblJudul = new JLabel("Selamat Datang di GridWise");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setForeground(ThemeUI.TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Pilih peran pengguna untuk masuk ke ruang kerja simulasi:");
        lblSub.setFont(ThemeUI.FONT_REGULAR);
        lblSub.setForeground(ThemeUI.TEXT_SECONDARY);

        headerKartu.add(lblBadge);
        headerKartu.add(lblJudul);
        headerKartu.add(lblSub);

        // Pilihan Peran dalam Kotak Kartu
        JPanel panelOpsi = new JPanel(new GridLayout(2, 1, 10, 10));
        panelOpsi.setOpaque(false);

        JRadioButton rbAdmin = new JRadioButton("Administrator Microgrid");
        rbAdmin.setFont(ThemeUI.FONT_BOLD);
        rbAdmin.setForeground(ThemeUI.TEXT_PRIMARY);
        rbAdmin.setOpaque(false);
        rbAdmin.setSelected(true);

        JLabel descAdmin = new JLabel("     Konfigurasi sumber energi terbarukan/cadangan, baterai, dan daftar beban.");
        descAdmin.setFont(ThemeUI.FONT_SMALL);
        descAdmin.setForeground(ThemeUI.TEXT_SECONDARY);

        ThemeUI.RoundedPanel boxAdmin = new ThemeUI.RoundedPanel(12, new Color(248, 250, 252), ThemeUI.BORDER_LIGHT);
        boxAdmin.setLayout(new GridLayout(2, 1, 2, 2));
        boxAdmin.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        boxAdmin.add(rbAdmin);
        boxAdmin.add(descAdmin);

        JRadioButton rbOperator = new JRadioButton("Operator Simulasi");
        rbOperator.setFont(ThemeUI.FONT_BOLD);
        rbOperator.setForeground(ThemeUI.TEXT_PRIMARY);
        rbOperator.setOpaque(false);

        JLabel descOperator = new JLabel("     Jalankan simulasi cuaca, pantau dashboard distribusi, uji gangguan, & lihat riwayat.");
        descOperator.setFont(ThemeUI.FONT_SMALL);
        descOperator.setForeground(ThemeUI.TEXT_SECONDARY);

        ThemeUI.RoundedPanel boxOperator = new ThemeUI.RoundedPanel(12, new Color(248, 250, 252), ThemeUI.BORDER_LIGHT);
        boxOperator.setLayout(new GridLayout(2, 1, 2, 2));
        boxOperator.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        boxOperator.add(rbOperator);
        boxOperator.add(descOperator);

        ButtonGroup grup = new ButtonGroup();
        grup.add(rbAdmin);
        grup.add(rbOperator);

        panelOpsi.add(boxAdmin);
        panelOpsi.add(boxOperator);

        // Tombol Aksi
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelTombol.setOpaque(false);
        JButton btnKeluar = ThemeUI.createSecondaryButton("Keluar");
        JButton btnMasuk = ThemeUI.createPrimaryButton("Masuk ke Aplikasi");
        panelTombol.add(btnKeluar);
        panelTombol.add(btnMasuk);

        kartuLogin.add(headerKartu, BorderLayout.NORTH);
        kartuLogin.add(panelOpsi, BorderLayout.CENTER);
        kartuLogin.add(panelTombol, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        latarGelap.add(kartuLogin, gbc);

        btnMasuk.addActionListener(e -> {
            if (rbAdmin.isSelected()) {
                tampilkanWorkspaceAdmin();
            } else {
                tampilkanWorkspaceOperator();
            }
        });
        btnKeluar.addActionListener(e -> System.exit(0));

        add(latarGelap, BorderLayout.CENTER);
        setSize(620, 420);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private void tampilkanWorkspaceAdmin() {
        setTitle("GridWise - Konfigurasi Microgrid (Admin)");
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeUI.BG_CANVAS);

        add(buatHeaderPeran("ADMIN", microgridController.getMicrogrid().getNama()), BorderLayout.NORTH);
        add(new KonfigurasiPanel(microgridController), BorderLayout.CENTER);

        setSize(1080, 660);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private void tampilkanWorkspaceOperator() {
        setTitle("GridWise - Simulasi dan Dashboard (Operator)");
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeUI.BG_CANVAS);

        SimulasiPanel simulasiPanel = new SimulasiPanel(simulasiController, microgridController);
        GangguanPanel gangguanPanel = new GangguanPanel(microgridController);
        RiwayatPanel riwayatPanel = new RiwayatPanel(simulasiController);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(ThemeUI.FONT_BOLD);
        tabs.setBackground(ThemeUI.BG_CANVAS);
        tabs.addTab("  Dashboard & Simulasi  ", simulasiPanel);
        tabs.addTab("  Gangguan Sumber  ", gangguanPanel);
        tabs.addTab("  Riwayat Simulasi  ", riwayatPanel);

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

        add(buatHeaderPeran("OPERATOR", microgridController.getMicrogrid().getNama()), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setSize(1140, 750);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private JPanel buatHeaderPeran(String peran, String namaMicrogrid) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ThemeUI.BG_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiri.setOpaque(false);

        JLabel lblBrand = new JLabel("GridWise");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(ThemeUI.PRIMARY_EMERALD);

        JLabel lblUnit = new JLabel("|  " + namaMicrogrid);
        lblUnit.setFont(ThemeUI.FONT_REGULAR);
        lblUnit.setForeground(new Color(203, 213, 225));

        JLabel lblPeran = new JLabel("  " + peran + "  ");
        lblPeran.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblPeran.setOpaque(true);
        lblPeran.setBackground("ADMIN".equals(peran) ? ThemeUI.ACCENT_BLUE : ThemeUI.PRIMARY_EMERALD);
        lblPeran.setForeground(Color.WHITE);

        kiri.add(lblBrand);
        kiri.add(lblUnit);
        kiri.add(lblPeran);

        JButton btnGantiPeran = new ThemeUI.StyledButton(
                "Ganti Peran", ThemeUI.BG_DARK_CARD, new Color(51, 65, 85), Color.WHITE);
        btnGantiPeran.addActionListener(e -> tampilkanLayarPilihPeran());

        header.add(kiri, BorderLayout.WEST);
        header.add(btnGantiPeran, BorderLayout.EAST);
        return header;
    }
}