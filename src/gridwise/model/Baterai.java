package gridwise.model;

import gridwise.exception.ValidasiException;

/**
 * Representasi unit penyimpanan energi baterai pada microgrid.
 * Menerapkan batas minimum pelepasan 20% (BR05) dan reset level awal (BR10).
 */
public class Baterai {
    private static final double BATAS_MINIMUM = 0.20;
    private static final double EPSILON = 1e-9;

    private double kapasitas;
    private double levelAwal;
    private double levelEnergi;

    public Baterai(double kapasitas, double levelAwal) throws ValidasiException {
        aturKonfigurasi(kapasitas, levelAwal);
    }

    /**
     * Menyimpan surplus energi hingga kapasitas maksimum (BR03).
     *
     * @param energi jumlah energi surplus (kWh)
     * @return energi yang berhasil diterima baterai (kWh)
     */
    public double simpan(double energi) {
        if (energi <= 0) {
            return 0.0;
        }
        double diterima = Math.min(energi, getRuangKosong());
        levelEnergi += diterima;
        return diterima;
    }

    /**
     * Melepas energi untuk menutup defisit tanpa melewati batas 20% (BR05).
     *
     * @param energi kebutuhan energi defisit (kWh)
     * @return energi yang berhasil dilepas baterai (kWh)
     */
    public double lepas(double energi) {
        if (energi <= 0) {
            return 0.0;
        }
        double dilepas = Math.min(energi, getEnergiTersedia());
        levelEnergi -= dilepas;
        return dilepas;
    }

    /**
     * Mengembalikan level energi baterai ke level awal konfigurasi (BR10).
     */
    public void reset() {
        this.levelEnergi = this.levelAwal;
    }

    /**
     * Mengatur kapasitas dan level awal baterai dengan validasi BR09.
     */
    public void aturKonfigurasi(double kapasitas, double levelAwal) throws ValidasiException {
        if (kapasitas <= 0) {
            throw new ValidasiException("Kapasitas baterai harus lebih dari 0 kWh.");
        }
        double minLevel = BATAS_MINIMUM * kapasitas;
        if (levelAwal < minLevel - EPSILON || levelAwal > kapasitas + EPSILON) {
            throw new ValidasiException("Level awal baterai harus berada pada rentang 20% hingga 100% kapasitas.");
        }
        this.kapasitas = kapasitas;
        this.levelAwal = Math.max(minLevel, Math.min(kapasitas, levelAwal));
        reset();
    }

    public double getBatasMinimum() {
        return BATAS_MINIMUM * kapasitas;
    }

    public double getEnergiTersedia() {
        return Math.max(0.0, levelEnergi - getBatasMinimum());
    }

    public double getRuangKosong() {
        return Math.max(0.0, kapasitas - levelEnergi);
    }

    public double getPersentase() {
        return (levelEnergi / kapasitas) * 100.0;
    }

    public boolean isMencapaiBatasMinimum() {
        return levelEnergi <= getBatasMinimum() + EPSILON;
    }

    public double getKapasitas() {
        return kapasitas;
    }

    public double getLevelAwal() {
        return levelAwal;
    }

    public double getLevelEnergi() {
        return levelEnergi;
    }
}