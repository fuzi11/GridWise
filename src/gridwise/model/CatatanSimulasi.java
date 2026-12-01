package gridwise.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menyimpan hasil simulasi distribusi energi pada satu jam tertentu (bersifat immutable).
 */
public class CatatanSimulasi {
    private final int jamKe;
    private final double totalProduksi;
    private final double totalKonsumsi;
    private final double levelBaterai;
    private final double energiCadangan;
    private final double energiTerbuang;
    private final List<String> bebanDiputus;
    private final boolean bateraiMinimum;

    public CatatanSimulasi(
            int jamKe,
            double totalProduksi,
            double totalKonsumsi,
            double levelBaterai,
            double energiCadangan,
            double energiTerbuang,
            List<String> bebanDiputus,
            boolean bateraiMinimum) {
        this.jamKe = jamKe;
        this.totalProduksi = totalProduksi;
        this.totalKonsumsi = totalKonsumsi;
        this.levelBaterai = levelBaterai;
        this.energiCadangan = energiCadangan;
        this.energiTerbuang = energiTerbuang;
        this.bebanDiputus = bebanDiputus == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(bebanDiputus));
        this.bateraiMinimum = bateraiMinimum;
    }

    /**
     * Menandakan apakah terdapat peringatan beban diputus atau baterai mencapai batas minimum (F09).
     */
    public boolean adaPeringatan() {
        return !bebanDiputus.isEmpty() || bateraiMinimum;
    }

    public int getJamKe() {
        return jamKe;
    }

    public double getTotalProduksi() {
        return totalProduksi;
    }

    public double getTotalKonsumsi() {
        return totalKonsumsi;
    }

    public double getLevelBaterai() {
        return levelBaterai;
    }

    public double getEnergiCadangan() {
        return energiCadangan;
    }

    public double getEnergiTerbuang() {
        return energiTerbuang;
    }

    public List<String> getBebanDiputus() {
        return bebanDiputus;
    }

    public boolean isBateraiMinimum() {
        return bateraiMinimum;
    }
}