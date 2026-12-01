package gridwise.model;

import gridwise.exception.ValidasiException;

public class Genset extends SumberCadangan {
    public Genset(String nama, double kapasitasMaks, int urutanPrioritas) throws ValidasiException {
        super(nama, kapasitasMaks, urutanPrioritas);
    }

    @Override
    public String getJenis() {
        return "Genset";
    }
}