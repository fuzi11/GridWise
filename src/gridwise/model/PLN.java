package gridwise.model;

import gridwise.exception.ValidasiException;

public class PLN extends SumberCadangan {

    public PLN(String nama, double kapasitasMaks, int urutanPrioritas) throws ValidasiException {
        super(nama, kapasitasMaks, urutanPrioritas);
    }

    @Override
    public String getJenis() {
        return "PLN";
    }
}