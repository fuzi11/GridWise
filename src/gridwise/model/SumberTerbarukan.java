package gridwise.model;

import gridwise.exception.ValidasiException;

public abstract class SumberTerbarukan extends SumberEnergi {

    public SumberTerbarukan(String nama, double kapasitasMaks) throws ValidasiException {
        super(nama, kapasitasMaks);
    }

    @Override
    public double hitungDayaTersedia(SkenarioCuaca sc, int jamHari) {
        if (!isAktif() || sc == null) {
            return 0.0;
        }
        return getKapasitasMaks() * hitungFaktor(sc, jamHari);
    }

    protected abstract double hitungFaktor(SkenarioCuaca sc, int jamHari);
}