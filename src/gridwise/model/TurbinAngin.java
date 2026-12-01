package gridwise.model;

import gridwise.exception.ValidasiException;

public class TurbinAngin extends SumberTerbarukan {

    public TurbinAngin(String nama, double kapasitasMaks) throws ValidasiException {
        super(nama, kapasitasMaks);
    }

    @Override
    protected double hitungFaktor(SkenarioCuaca sc, int jamHari) {
        return sc.getFaktorAngin(jamHari);
    }

    @Override
    public String getJenis() {
        return "Turbin Angin";
    }
}