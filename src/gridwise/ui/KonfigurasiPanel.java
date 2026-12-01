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
import java.awt.Font;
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
 * Antarmuka Admin untuk mengelola sumber energi, baterai, dan beban (UC01, UC02, UC03).
 */
public class KonfigurasiPanel extends JPanel {
    private final MicrogridController controller;

    // Komponen Tab Sumber Energi
    private DefaultTableModel modelSumber;
    private JTable tabelSumber;
    private JComboBox<String> cbJenisSumber;
    private JTextField tfNamaSumber;
    private JTextField tfKapasitasSumber;
    private JTextField tfPrioritasSumber;
    private JLabel lblPesanSumber;
    private String namaSumberDiedit = null;

    // Komponen Tab Baterai
    private JTextField tfKapasitasBaterai;
    private JTextField tfLevelAwalBaterai;
    private JLabel lblInfoBaterai;
    private JLabel lblPesanBaterai;

    // Komponen Tab Beban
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
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Sumber Energi", buatTabSumber());
        tabbedPane.addTab("Baterai", buatTabBaterai());
        tabbedPane.addTab("Beban", buatTabBeban());

        add(tabbedPane, BorderLayout.CENTER);
        tampilkanDaftar();
    }

    private JPanel buatTabSumber() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel Kiri: Tabel Daftar Sumber
        JPanel panelKiri = new JPanel(new BorderLayout(8, 8));
        JLabel lblJudul = new JLabel("Daftar Sumber Energi");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 14));
        panelKiri.add(lblJudul, BorderLayout.NORTH);

        modelSumber = new DefaultTableModel(
                new String[]{"Jenis", "Nama", "Kapasitas (kW)", "Prioritas", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelSumber = new JTable(modelSumber);
        tabelSumber.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelSumber.setRowHeight(24);
        panelKiri.add(new JScrollPane(tabelSumber), BorderLayout.CENTER);

        JPanel panelTombolTabel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnTambah = new JButton("Tambah Baru");
        JButton btnUbah = new JButton("Ubah Terpilih");
        JButton btnHapus = new JButton("Hapus");
        panelTombolTabel.add(btnTambah);
        panelTombolTabel.add(btnUbah);
        panelTombolTabel.add(btnHapus);
        panelKiri.add(panelTombolTabel, BorderLayout.SOUTH);

        // Panel Kanan: Formulir Sumber Energi
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Formulir Sumber Energi"));
        panelForm.setPreferredSize(new Dimension(330, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        cbJenisSumber = new JComboBox<>(new String[]{"Panel Surya", "Turbin Angin", "PLN", "Genset"});
        tfNamaSumber = new JTextField();
        tfKapasitasSumber = new JTextField();
        tfPrioritasSumber = new JTextField();
        tfPrioritasSumber.setEnabled(false);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y++; panelForm.add(new JLabel("Jenis Sumber:"), gbc);
        gbc.gridy = y++; panelForm.add(cbJenisSumber, gbc);
        gbc.gridy = y++; panelForm.add(new JLabel("Nama Unik:"), gbc);
        gbc.gridy = y++; panelForm.add(tfNamaSumber, gbc);
        gbc.gridy = y++; panelForm.add(new JLabel("Kapasitas Maksimum (kW):"), gbc);
        gbc.gridy = y++; panelForm.add(tfKapasitasSumber, gbc);
        gbc.gridy = y++; panelForm.add(new JLabel("Nomor Prioritas (khusus cadangan):"), gbc);
        gbc.gridy = y++; panelForm.add(tfPrioritasSumber, gbc);

        JPanel panelBtnForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal = new JButton("Batal");
        panelBtnForm.add(btnSimpan);
        panelBtnForm.add(btnBatal);
        gbc.gridy = y++; panelForm.add(panelBtnForm, gbc);

        lblPesanSumber = new JLabel(" ");
        lblPesanSumber.setForeground(new Color(180, 0, 0));
        gbc.gridy = y; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.NORTHWEST;
        panelForm.add(lblPesanSumber, gbc);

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
            tampilkanPesan(lblPesanSumber, "Mode ubah: " + nama, false);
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

        panel.add(panelKiri, BorderLayout.CENTER);
        panel.add(panelForm, BorderLayout.EAST);
        return panel;
    }

    private JPanel buatTabBaterai() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfKapasitasBaterai = new JTextField(15);
        tfLevelAwalBaterai = new JTextField(15);
        lblInfoBaterai = new JLabel();
        lblPesanBaterai = new JLabel(" ");
        JButton btnSimpanBaterai = new JButton("Simpan Konfigurasi Baterai");

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Kapasitas Maksimum Baterai (kWh):"), gbc);
        gbc.gridx = 1;
        panel.add(tfKapasitasBaterai, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Level Awal Energi (kWh):"), gbc);
        gbc.gridx = 1;
        panel.add(tfLevelAwalBaterai, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(lblInfoBaterai, gbc);

        gbc.gridy = 3;
        panel.add(btnSimpanBaterai, gbc);

        gbc.gridy = 4;
        panel.add(lblPesanBaterai, gbc);

        btnSimpanBaterai.addActionListener(e -> simpanBaterai());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(panel, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel buatTabBeban() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelKiri = new JPanel(new BorderLayout(8, 8));
        JLabel lblJudul = new JLabel("Daftar Beban Listrik");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 14));
        panelKiri.add(lblJudul, BorderLayout.NORTH);

        modelBeban = new DefaultTableModel(
                new String[]{"Nama", "Daya (kW)", "Jam Mulai", "Jam Selesai", "Prioritas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelBeban = new JTable(modelBeban);
        tabelBeban.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelBeban.setRowHeight(24);
        panelKiri.add(new JScrollPane(tabelBeban), BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnTambah = new JButton("Tambah Baru");
        JButton btnUbah = new JButton("Ubah Terpilih");
        JButton btnHapus = new JButton("Hapus");
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelKiri.add(panelTombol, BorderLayout.SOUTH);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Formulir Beban"));
        panelForm.setPreferredSize(new Dimension(330, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        tfNamaBeban = new JTextField();
        tfDayaBeban = new JTextField();
        tfJamMulai = new JTextField();
        tfJamSelesai = new JTextField();
        tfPrioritasBeban = new JTextField();

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y++; panelForm.add(new JLabel("Nama Beban:"), gbc);
        gbc.gridy = y++; panelForm.add(tfNamaBeban, gbc);
        gbc.gridy = y++; panelForm.add(new JLabel("Daya (kW):"), gbc);
        gbc.gridy = y++; panelForm.add(tfDayaBeban, gbc);
        gbc.gridy = y++; panelForm.add(new JLabel("Jam Mulai (0 - 23):"), gbc);
        gbc.gridy = y++; panelForm.add(tfJamMulai, gbc);
        gbc.gridy = y++; panelForm.add(new JLabel("Jam Selesai (1 - 24):"), gbc);
        gbc.gridy = y++; panelForm.add(tfJamSelesai, gbc);
        gbc.gridy = y++; panelForm.add(new JLabel("Prioritas (1 = Tertinggi, 2, 3):"), gbc);
        gbc.gridy = y++; panelForm.add(tfPrioritasBeban, gbc);

        JPanel panelBtnForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal = new JButton("Batal");
        panelBtnForm.add(btnSimpan);
        panelBtnForm.add(btnBatal);
        gbc.gridy = y++; panelForm.add(panelBtnForm, gbc);

        lblPesanBeban = new JLabel(" ");
        gbc.gridy = y; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.NORTHWEST;
        panelForm.add(lblPesanBeban, gbc);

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
            tampilkanPesan(lblPesanBeban, "Mode ubah: " + namaBebanDiedit, false);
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

        panel.add(panelKiri, BorderLayout.CENTER);
        panel.add(panelForm, BorderLayout.EAST);
        return panel;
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
            tampilkanPesan(lblPesanSumber, "Kapasitas dan prioritas harus berupa angka yang valid.", true);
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
            tampilkanPesan(lblPesanBaterai, "Kapasitas dan level awal harus berupa angka yang valid.", true);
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
            tampilkanPesan(lblPesanBeban, "Daya, jam, dan prioritas harus berupa angka yang valid.", true);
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
        label.setForeground(error ? new Color(180, 0, 0) : new Color(0, 120, 40));
        label.setText("<html><body style='width: 260px'>" + pesan + "</body></html>");
    }
}