package gridwise.ui;

import gridwise.controller.MicrogridController;
import gridwise.exception.PenyimpananException;
import gridwise.exception.ValidasiException;
import gridwise.model.Baterai;
import gridwise.model.Beban;
import gridwise.model.SumberCadangan;
import gridwise.model.SumberEnergi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Antarmuka Admin modern untuk mengelola sumber energi, baterai, dan beban.
 */
public class KonfigurasiPanel extends JPanel {
    private final MicrogridController controller;

    private DefaultTableModel modelSumber;
    private JTable tabelSumber;
    private JComboBox<String> cbJenisSumber;
    private JTextField tfNamaSumber;
    private JTextField tfKapasitasSumber;
    private JTextField tfPrioritasSumber;
    private JLabel lblPesanSumber;
    private String namaSumberDiedit = null;

    private JTextField tfKapasitasBaterai;
    private JTextField tfLevelAwalBaterai;
    private JLabel lblInfoBaterai;
    private JLabel lblPesanBaterai;

    private DefaultTableModel modelBeban;
    private JTable tabelBeban;
    private JTextField tfNamaBeban;
    private JTextField tfDayaBeban;
    private JTextField tfJamMulai;
    private JTextField tfJamSelesai;
    private JTextField tfPrioritasBeban;
    private JLabel lblPesanBeban;
    private String namaBebanDiedit = null;

    public KonfigurasiPanel(MicrogridController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(12, 12));
        setBackground(ThemeUI.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(ThemeUI.FONT_BOLD);
        tabbedPane.addTab("  Sumber Energi  ", buatTabSumber());
        tabbedPane.addTab("  Penyimpanan Baterai  ", buatTabBaterai());
        tabbedPane.addTab("  Beban Listrik  ", buatTabBeban());

        add(tabbedPane, BorderLayout.CENTER);
        tampilkanDaftar();
    }

    private JPanel buatTabSumber() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(ThemeUI.BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 6, 6, 6));

        // Kartu Kiri: Tabel Daftar Sumber
        ThemeUI.RoundedPanel cardKiri = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        cardKiri.setLayout(new BorderLayout(10, 10));
        cardKiri.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel lblJudul = new JLabel("Daftar Sumber Energi Microgrid");
        lblJudul.setFont(ThemeUI.FONT_SUBTITLE);
        lblJudul.setForeground(ThemeUI.TEXT_PRIMARY);
        cardKiri.add(lblJudul, BorderLayout.NORTH);

        modelSumber = new DefaultTableModel(
                new String[]{"Jenis", "Nama Sumber", "Kapasitas (kW)", "Prioritas", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelSumber = new JTable(modelSumber);
        ThemeUI.styleTable(tabelSumber);
        tabelSumber.getColumnModel().getColumn(4).setCellRenderer(new ThemeUI.StatusBadgeRenderer());
        tabelSumber.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabelSumber);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUI.BORDER_LIGHT));
        cardKiri.add(scroll, BorderLayout.CENTER);

        JPanel panelTombolTabel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelTombolTabel.setOpaque(false);
        JButton btnTambah = ThemeUI.createSecondaryButton("Tambah Baru");
        JButton btnUbah = ThemeUI.createBlueButton("Ubah Terpilih");
        JButton btnHapus = ThemeUI.createDangerButton("Hapus");
        panelTombolTabel.add(btnTambah);
        panelTombolTabel.add(btnUbah);
        panelTombolTabel.add(btnHapus);
        cardKiri.add(panelTombolTabel, BorderLayout.SOUTH);

        // Kartu Kanan: Formulir Sumber Energi
        ThemeUI.RoundedPanel cardForm = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        cardForm.setLayout(new GridBagLayout());
        cardForm.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        cardForm.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblFormTitle = new JLabel("Formulir Sumber Energi");
        lblFormTitle.setFont(ThemeUI.FONT_SUBTITLE);
        lblFormTitle.setForeground(ThemeUI.TEXT_PRIMARY);

        cbJenisSumber = new JComboBox<>(new String[]{"Panel Surya", "Turbin Angin", "PLN", "Genset"});
        ThemeUI.styleComboBox(cbJenisSumber);
        tfNamaSumber = new JTextField();
        ThemeUI.styleTextField(tfNamaSumber);
        tfKapasitasSumber = new JTextField();
        ThemeUI.styleTextField(tfKapasitasSumber);
        tfPrioritasSumber = new JTextField();
        ThemeUI.styleTextField(tfPrioritasSumber);
        tfPrioritasSumber.setEnabled(false);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y++; gbc.insets = new Insets(0, 2, 10, 2);
        cardForm.add(lblFormTitle, gbc);

        gbc.insets = new Insets(4, 2, 2, 2);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Jenis Sumber"), gbc);
        gbc.gridy = y++; cardForm.add(cbJenisSumber, gbc);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Nama Unik"), gbc);
        gbc.gridy = y++; cardForm.add(tfNamaSumber, gbc);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Kapasitas Maksimum (kW)"), gbc);
        gbc.gridy = y++; cardForm.add(tfKapasitasSumber, gbc);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Nomor Prioritas (khusus sumber cadangan)"), gbc);
        gbc.gridy = y++; cardForm.add(tfPrioritasSumber, gbc);

        JPanel panelBtnForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelBtnForm.setOpaque(false);
        JButton btnSimpan = ThemeUI.createPrimaryButton("Simpan Data");
        JButton btnBatal = ThemeUI.createSecondaryButton("Batal");
        panelBtnForm.add(btnSimpan);
        panelBtnForm.add(btnBatal);
        gbc.gridy = y++; cardForm.add(panelBtnForm, gbc);

        lblPesanSumber = new JLabel(" ");
        lblPesanSumber.setFont(ThemeUI.FONT_SMALL);
        gbc.gridy = y; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.NORTHWEST;
        cardForm.add(lblPesanSumber, gbc);

        cbJenisSumber.addActionListener(e -> perbaruiStatusFieldPrioritas());
        btnTambah.addActionListener(e -> resetFormSumber());

        btnUbah.addActionListener(e -> {
            int row = tabelSumber.getSelectedRow();
            if (row == -1) {
                tampilkanPesan(lblPesanSumber, "Pilih baris sumber energi yang ingin diubah.", true);
                return;
            }
            String jenis = modelSumber.getValueAt(row, 0).toString();
            String nama = modelSumber.getValueAt(row, 1).toString();
            String kap = modelSumber.getValueAt(row, 2).toString();
            String prio = modelSumber.getValueAt(row, 3).toString();

            namaSumberDiedit = nama;
            cbJenisSumber.setSelectedItem(jenis);
            tfNamaSumber.setText(nama);
            tfKapasitasSumber.setText(kap);
            tfPrioritasSumber.setText("-".equals(prio) ? "" : prio);
            perbaruiStatusFieldPrioritas();
            tampilkanPesan(lblPesanSumber, "Mode ubah aktif untuk: " + nama, false);
        });

        btnHapus.addActionListener(e -> {
            int row = tabelSumber.getSelectedRow();
            if (row == -1) {
                tampilkanPesan(lblPesanSumber, "Pilih baris sumber energi yang ingin dihapus.", true);
                return;
            }
            String nama = modelSumber.getValueAt(row, 1).toString();
            int konfirmasi = JOptionPane.showConfirmDialog(
                    this, "Hapus sumber energi '" + nama + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                try {
                    controller.hapusSumber(nama);
                    resetFormSumber();
                    tampilkanDaftar();
                    tampilkanPesan(lblPesanSumber, "Sumber '" + nama + "' berhasil dihapus.", false);
                } catch (ValidasiException | PenyimpananException ex) {
                    tampilkanPesan(lblPesanSumber, ex.getMessage(), true);
                }
            }
        });

        btnSimpan.addActionListener(e -> simpanSumber());
        btnBatal.addActionListener(e -> resetFormSumber());

        panel.add(cardKiri, BorderLayout.CENTER);
        panel.add(cardForm, BorderLayout.EAST);
        return panel;
    }

    private JPanel buatTabBaterai() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(ThemeUI.BG_CANVAS);
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 6, 6, 6));

        ThemeUI.RoundedPanel cardBaterai = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        cardBaterai.setLayout(new GridBagLayout());
        cardBaterai.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblJudul = new JLabel("Konfigurasi Unit Penyimpanan Baterai");
        lblJudul.setFont(ThemeUI.FONT_SUBTITLE);
        lblJudul.setForeground(ThemeUI.TEXT_PRIMARY);

        tfKapasitasBaterai = new JTextField(18);
        ThemeUI.styleTextField(tfKapasitasBaterai);
        tfLevelAwalBaterai = new JTextField(18);
        ThemeUI.styleTextField(tfLevelAwalBaterai);

        lblInfoBaterai = new JLabel();
        lblInfoBaterai.setFont(ThemeUI.FONT_SMALL);
        lblInfoBaterai.setForeground(ThemeUI.TEXT_SECONDARY);

        lblPesanBaterai = new JLabel(" ");
        lblPesanBaterai.setFont(ThemeUI.FONT_SMALL);

        JButton btnSimpanBaterai = ThemeUI.createPrimaryButton("Simpan Konfigurasi Baterai");

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        cardBaterai.add(lblJudul, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        cardBaterai.add(buatLabelForm("Kapasitas Maksimum Baterai (kWh)"), gbc);
        gbc.gridx = 1;
        cardBaterai.add(tfKapasitasBaterai, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        cardBaterai.add(buatLabelForm("Level Awal Energi Simulasi (kWh)"), gbc);
        gbc.gridx = 1;
        cardBaterai.add(tfLevelAwalBaterai, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        cardBaterai.add(lblInfoBaterai, gbc);

        gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        cardBaterai.add(btnSimpanBaterai, gbc);

        gbc.gridy = 5; gbc.fill = GridBagConstraints.HORIZONTAL;
        cardBaterai.add(lblPesanBaterai, gbc);

        btnSimpanBaterai.addActionListener(e -> simpanBaterai());

        wrapper.add(cardBaterai, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel buatTabBeban() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(ThemeUI.BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 6, 6, 6));

        ThemeUI.RoundedPanel cardKiri = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        cardKiri.setLayout(new BorderLayout(10, 10));
        cardKiri.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel lblJudul = new JLabel("Daftar Beban Konsumen Listrik");
        lblJudul.setFont(ThemeUI.FONT_SUBTITLE);
        lblJudul.setForeground(ThemeUI.TEXT_PRIMARY);
        cardKiri.add(lblJudul, BorderLayout.NORTH);

        modelBeban = new DefaultTableModel(
                new String[]{"Nama Beban", "Daya (kW)", "Jam Mulai", "Jam Selesai", "Prioritas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelBeban = new JTable(modelBeban);
        ThemeUI.styleTable(tabelBeban);
        tabelBeban.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabelBeban);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUI.BORDER_LIGHT));
        cardKiri.add(scroll, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelTombol.setOpaque(false);
        JButton btnTambah = ThemeUI.createSecondaryButton("Tambah Baru");
        JButton btnUbah = ThemeUI.createBlueButton("Ubah Terpilih");
        JButton btnHapus = ThemeUI.createDangerButton("Hapus");
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        cardKiri.add(panelTombol, BorderLayout.SOUTH);

        ThemeUI.RoundedPanel cardForm = new ThemeUI.RoundedPanel(14, Color.WHITE, ThemeUI.BORDER_LIGHT);
        cardForm.setLayout(new GridBagLayout());
        cardForm.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        cardForm.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 2, 3, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblFormTitle = new JLabel("Formulir Beban Listrik");
        lblFormTitle.setFont(ThemeUI.FONT_SUBTITLE);
        lblFormTitle.setForeground(ThemeUI.TEXT_PRIMARY);

        tfNamaBeban = new JTextField();
        ThemeUI.styleTextField(tfNamaBeban);
        tfDayaBeban = new JTextField();
        ThemeUI.styleTextField(tfDayaBeban);
        tfJamMulai = new JTextField();
        ThemeUI.styleTextField(tfJamMulai);
        tfJamSelesai = new JTextField();
        ThemeUI.styleTextField(tfJamSelesai);
        tfPrioritasBeban = new JTextField();
        ThemeUI.styleTextField(tfPrioritasBeban);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y++; gbc.insets = new Insets(0, 2, 8, 2);
        cardForm.add(lblFormTitle, gbc);

        gbc.insets = new Insets(3, 2, 2, 2);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Nama Beban"), gbc);
        gbc.gridy = y++; cardForm.add(tfNamaBeban, gbc);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Daya Beban (kW)"), gbc);
        gbc.gridy = y++; cardForm.add(tfDayaBeban, gbc);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Jam Mulai (0 - 23)"), gbc);
        gbc.gridy = y++; cardForm.add(tfJamMulai, gbc);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Jam Selesai (1 - 24)"), gbc);
        gbc.gridy = y++; cardForm.add(tfJamSelesai, gbc);
        gbc.gridy = y++; cardForm.add(buatLabelForm("Prioritas (1 = Tertinggi, 2, 3)"), gbc);
        gbc.gridy = y++; cardForm.add(tfPrioritasBeban, gbc);

        JPanel panelBtnForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelBtnForm.setOpaque(false);
        JButton btnSimpan = ThemeUI.createPrimaryButton("Simpan Data");
        JButton btnBatal = ThemeUI.createSecondaryButton("Batal");
        panelBtnForm.add(btnSimpan);
        panelBtnForm.add(btnBatal);
        gbc.gridy = y++; cardForm.add(panelBtnForm, gbc);

        lblPesanBeban = new JLabel(" ");
        lblPesanBeban.setFont(ThemeUI.FONT_SMALL);
        gbc.gridy = y; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.NORTHWEST;
        cardForm.add(lblPesanBeban, gbc);

        btnTambah.addActionListener(e -> resetFormBeban());

        btnUbah.addActionListener(e -> {
            int row = tabelBeban.getSelectedRow();
            if (row == -1) {
                tampilkanPesan(lblPesanBeban, "Pilih baris beban yang ingin diubah.", true);
                return;
            }
            namaBebanDiedit = modelBeban.getValueAt(row, 0).toString();
            tfNamaBeban.setText(namaBebanDiedit);
            tfDayaBeban.setText(modelBeban.getValueAt(row, 1).toString());
            tfJamMulai.setText(modelBeban.getValueAt(row, 2).toString());
            tfJamSelesai.setText(modelBeban.getValueAt(row, 3).toString());
            tfPrioritasBeban.setText(modelBeban.getValueAt(row, 4).toString());
            tampilkanPesan(lblPesanBeban, "Mode ubah aktif untuk: " + namaBebanDiedit, false);
        });

        btnHapus.addActionListener(e -> {
            int row = tabelBeban.getSelectedRow();
            if (row == -1) {
                tampilkanPesan(lblPesanBeban, "Pilih baris beban yang ingin dihapus.", true);
                return;
            }
            String nama = modelBeban.getValueAt(row, 0).toString();
            int konfirmasi = JOptionPane.showConfirmDialog(
                    this, "Hapus beban '" + nama + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                try {
                    controller.hapusBeban(nama);
                    resetFormBeban();
                    tampilkanDaftar();
                    tampilkanPesan(lblPesanBeban, "Beban '" + nama + "' berhasil dihapus.", false);
                } catch (ValidasiException | PenyimpananException ex) {
                    tampilkanPesan(lblPesanBeban, ex.getMessage(), true);
                }
            }
        });

        btnSimpan.addActionListener(e -> simpanBeban());
        btnBatal.addActionListener(e -> resetFormBeban());

        panel.add(cardKiri, BorderLayout.CENTER);
        panel.add(cardForm, BorderLayout.EAST);
        return panel;
    }

    private JLabel buatLabelForm(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(ThemeUI.FONT_BOLD);
        lbl.setForeground(ThemeUI.TEXT_SECONDARY);
        return lbl;
    }

    public void tampilkanDaftar() {
        modelSumber.setRowCount(0);
        for (SumberEnergi s : controller.getMicrogrid().getDaftarSumber()) {
            String prioritas = (s instanceof SumberCadangan)
                    ? String.valueOf(((SumberCadangan) s).getUrutanPrioritas())
                    : "-";
            String status = s.isAktif() ? "Aktif" : "Terganggu";
            modelSumber.addRow(new Object[]{
                s.getJenis(), s.getNama(), s.getKapasitasMaks(), prioritas, status
            });
        }

        Baterai bat = controller.getMicrogrid().getBaterai();
        tfKapasitasBaterai.setText(String.valueOf(bat.getKapasitas()));
        tfLevelAwalBaterai.setText(String.valueOf(bat.getLevelAwal()));
        lblInfoBaterai.setText(String.format(
                "Batas minimum pelepasan: 20%% (%.2f kWh). Rentang level awal: %.2f - %.2f kWh.",
                bat.getBatasMinimum(), bat.getBatasMinimum(), bat.getKapasitas()));

        modelBeban.setRowCount(0);
        for (Beban b : controller.getMicrogrid().getDaftarBeban()) {
            modelBeban.addRow(new Object[]{
                b.getNama(), b.getDaya(), b.getJamMulai(), b.getJamSelesai(), b.getPrioritas()
            });
        }
    }

    public void simpanSumber() {
        try {
            String jenis = cbJenisSumber.getSelectedItem().toString();
            String nama = tfNamaSumber.getText();
            double kapasitas = Double.parseDouble(tfKapasitasSumber.getText().trim());
            int urutan = 1;
            if ("PLN".equalsIgnoreCase(jenis) || "Genset".equalsIgnoreCase(jenis)) {
                urutan = Integer.parseInt(tfPrioritasSumber.getText().trim());
            }

            if (namaSumberDiedit == null) {
                controller.tambahSumber(jenis, nama, kapasitas, urutan);
                tampilkanPesan(lblPesanSumber, "Sumber energi berhasil ditambahkan.", false);
            } else {
                controller.ubahSumber(namaSumberDiedit, jenis, nama, kapasitas, urutan);
                tampilkanPesan(lblPesanSumber, "Sumber energi berhasil diperbarui.", false);
            }
            resetFormSumber();
            tampilkanDaftar();
        } catch (NumberFormatException ex) {
            tampilkanPesan(lblPesanSumber, "Kapasitas dan prioritas harus berupa angka valid.", true);
        } catch (ValidasiException | PenyimpananException ex) {
            tampilkanPesan(lblPesanSumber, ex.getMessage(), true);
        }
    }

    public void simpanBaterai() {
        try {
            double kapasitas = Double.parseDouble(tfKapasitasBaterai.getText().trim());
            double levelAwal = Double.parseDouble(tfLevelAwalBaterai.getText().trim());
            controller.aturBaterai(kapasitas, levelAwal);
            tampilkanDaftar();
            tampilkanPesan(lblPesanBaterai, "Konfigurasi baterai berhasil disimpan.", false);
        } catch (NumberFormatException ex) {
            tampilkanPesan(lblPesanBaterai, "Kapasitas dan level awal harus berupa angka valid.", true);
        } catch (ValidasiException | PenyimpananException ex) {
            tampilkanPesan(lblPesanBaterai, ex.getMessage(), true);
        }
    }

    public void simpanBeban() {
        try {
            String nama = tfNamaBeban.getText();
            double daya = Double.parseDouble(tfDayaBeban.getText().trim());
            int jamMulai = Integer.parseInt(tfJamMulai.getText().trim());
            int jamSelesai = Integer.parseInt(tfJamSelesai.getText().trim());
            int prioritas = Integer.parseInt(tfPrioritasBeban.getText().trim());

            if (namaBebanDiedit == null) {
                controller.tambahBeban(nama, daya, jamMulai, jamSelesai, prioritas);
                tampilkanPesan(lblPesanBeban, "Beban berhasil ditambahkan.", false);
            } else {
                controller.ubahBeban(namaBebanDiedit, nama, daya, jamMulai, jamSelesai, prioritas);
                tampilkanPesan(lblPesanBeban, "Beban berhasil diperbarui.", false);
            }
            resetFormBeban();
            tampilkanDaftar();
        } catch (NumberFormatException ex) {
            tampilkanPesan(lblPesanBeban, "Daya, jam, dan prioritas harus berupa angka valid.", true);
        } catch (ValidasiException | PenyimpananException ex) {
            tampilkanPesan(lblPesanBeban, ex.getMessage(), true);
        }
    }

    private void perbaruiStatusFieldPrioritas() {
        String jenis = cbJenisSumber.getSelectedItem().toString();
        boolean cadangan = "PLN".equalsIgnoreCase(jenis) || "Genset".equalsIgnoreCase(jenis);
        tfPrioritasSumber.setEnabled(cadangan);
        if (!cadangan) {
            tfPrioritasSumber.setText("");
        }
    }

    private void resetFormSumber() {
        namaSumberDiedit = null;
        cbJenisSumber.setSelectedIndex(0);
        tfNamaSumber.setText("");
        tfKapasitasSumber.setText("");
        tfPrioritasSumber.setText("");
        perbaruiStatusFieldPrioritas();
        tabelSumber.clearSelection();
    }

    private void resetFormBeban() {
        namaBebanDiedit = null;
        tfNamaBeban.setText("");
        tfDayaBeban.setText("");
        tfJamMulai.setText("");
        tfJamSelesai.setText("");
        tfPrioritasBeban.setText("");
        tabelBeban.clearSelection();
    }

    private void tampilkanPesan(JLabel label, String pesan, boolean error) {
        label.setForeground(error ? ThemeUI.DANGER_RED : ThemeUI.PRIMARY_EMERALD);
        label.setText("<html><body style='width: 270px'>" + pesan + "</body></html>");
    }
}