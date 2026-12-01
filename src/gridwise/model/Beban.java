package gridwise.model;

import gridwise.exception.ValidasiException;

/**
 * Representasi konsumen listrik (beban) dengan jadwal aktif dan tingkat prioritas (BR08).
 */
public class Beban {
    private String nama;
    private double daya;
    private int jamMulai;
    private int jamSelesai;
    private int prioritas;

    public Beban(String nama, double daya, int jamMulai, int jamSelesai, int prioritas) throws ValidasiException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new ValidasiException("Nama beban tidak boleh kosong.");
        }
        this.nama = nama.trim();
        this.daya = daya;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.prioritas = prioritas;
        validasi();
    }

    /**
     * Memeriksa apakah beban aktif pada jam harian tertentu (0-23).
     * Batas jamSelesai bersifat eksklusif.
     */
    public boolean isAktifPada(int jamHari) {
        return jamHari >= jamMulai && jamHari < jamSelesai;
    }

    private void validasi() throws ValidasiException {
        if (daya <= 0) {
            throw new ValidasiException("Daya beban harus lebih dari 0 kW.");
        }
        if (jamMulai < 0 || jamMulai > 23) {
            throw new ValidasiException("Jam mulai harus berada pada rentang 0 sampai 23.");
        }
        if (jamSelesai < 1 || jamSelesai > 24) {
            throw new ValidasiException("Jam selesai harus berada pada rentang 1 sampai 24.");
        }
        if (jamMulai >= jamSelesai) {
            throw new ValidasiException("Jam mulai harus lebih kecil dari jam selesai.");
        }
        if (prioritas < 1 || prioritas > 3) {
            throw new ValidasiException("Prioritas beban harus bernilai 1 (tertinggi), 2, atau 3.");
        }
    }

    public String getNama() {
        return nama;
    }

    public double getDaya() {
        return daya;
    }

    public int getJamMulai() {
        return jamMulai;
    }

    public int getJamSelesai() {
        return jamSelesai;
    }

    public int getPrioritas() {
        return prioritas;
    }
}