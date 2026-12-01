package gridwise.model;

import java.util.ArrayList;
import java.util.List;

public class PengelolaDistribusi {
    private static final double EPSILON = 1e-9;

    public CatatanSimulasi distribusikan(Microgrid mg, SkenarioCuaca sc, int jamKe) {
        int jamHari = (jamKe - 1) % 24;

        double produksi = hitungProduksiTerbarukan(mg, sc, jamHari);

        double kapasitasCadanganAktif = 0.0;
        for (SumberCadangan cadangan : mg.getSumberCadangan()) {
            kapasitasCadanganAktif += cadangan.hitungDayaTersedia(sc, jamHari);
        }
        double totalPasokanTersedia = produksi + mg.getBaterai().getEnergiTersedia() + kapasitasCadanganAktif;

        List<Beban> bebanAktif = mg.getBebanAktif(jamHari);
        List<Beban> bebanDilayani = tentukanBebanDilayani(bebanAktif, totalPasokanTersedia);

        List<String> daftarBebanDiputus = new ArrayList<>();
        double konsumsi = 0.0;
        for (Beban b : bebanAktif) {
            if (bebanDilayani.contains(b)) {
                konsumsi += b.getDaya();
            } else {
                daftarBebanDiputus.add(b.getNama());
            }
        }

        double energiCadangan = 0.0;
        double energiTerbuang = 0.0;

        if (produksi >= konsumsi) {
            double surplus = produksi - konsumsi;
            energiTerbuang = salurkanSurplus(mg.getBaterai(), surplus);
        } else {
            double defisit = konsumsi - produksi;
            energiCadangan = penuhiDefisit(mg, defisit);
        }

        boolean bateraiMin = mg.getBaterai().isMencapaiBatasMinimum();

        return new CatatanSimulasi(
                jamKe,
                produksi,
                konsumsi,
                mg.getBaterai().getLevelEnergi(),
                energiCadangan,
                energiTerbuang,
                daftarBebanDiputus,
                bateraiMin
        );
    }

    private double hitungProduksiTerbarukan(Microgrid mg, SkenarioCuaca sc, int jamHari) {
        double total = 0.0;
        for (SumberTerbarukan sumber : mg.getSumberTerbarukan()) {
            total += sumber.hitungDayaTersedia(sc, jamHari);
        }
        return total;
    }

    private List<Beban> tentukanBebanDilayani(List<Beban> bebanAktif, double pasokan) {
        List<Beban> dilayani = new ArrayList<>();
        double sisaPasokan = pasokan;
        for (Beban b : bebanAktif) {
            if (b.getDaya() <= sisaPasokan + EPSILON) {
                dilayani.add(b);
                sisaPasokan -= b.getDaya();
            }
        }
        return dilayani;
    }

    private double salurkanSurplus(Baterai baterai, double surplus) {
        double diterima = baterai.simpan(surplus);
        return Math.max(0.0, surplus - diterima);
    }

    private double penuhiDefisit(Microgrid mg, double defisit) {
        double sisaDefisit = defisit;

        double dariBaterai = mg.getBaterai().lepas(sisaDefisit);
        sisaDefisit -= dariBaterai;

        double totalCadanganDipakai = 0.0;
        if (sisaDefisit > EPSILON) {
            for (SumberCadangan cadangan : mg.getSumberCadangan()) {
                if (sisaDefisit <= EPSILON) {
                    break;
                }
                double dayaTersedia = cadangan.hitungDayaTersedia(null, 0);
                double diambil = Math.min(sisaDefisit, dayaTersedia);
                totalCadanganDipakai += diambil;
                sisaDefisit -= diambil;
            }
        }
        return totalCadanganDipakai;
    }
}