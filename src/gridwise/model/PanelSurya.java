package gridwise.model;

import gridwise.exception.ValidasiException;

public class PanelSurya extends SumberTerbarukan {

    public PanelSurya(String nama, double kapasitasMaks) throws ValidasiException {
        super(nama, kapasitasMaks);
    }

    @Override
    protected double hitungFaktor(SkenarioCuaca sc, int jamHari) {
        return sc.getIntensitasMatahari(jamHari);
    }

    @Override
    public String getJenis() {
        return "Panel Surya";
    }
}