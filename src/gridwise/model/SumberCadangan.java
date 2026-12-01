package gridwise.model;

import gridwise.exception.ValidasiException;

public abstract class SumberCadangan extends SumberEnergi {
    private int urutanPrioritas;

    public SumberCadangan(String nama, double kapasitasMaks, int urutanPrioritas) throws ValidasiException {
        super(nama, kapasitasMaks);
        setUrutanPrioritas(urutanPrioritas);
    }

    @Override
    public double hitungDayaTersedia(SkenarioCuaca sc, int jamHari) {
        return isAktif() ? getKapasitasMaks() : 0.0;
    }

    public int getUrutanPrioritas() {
        return urutanPrioritas;
    }

    public void setUrutanPrioritas(int urutan) throws ValidasiException {
        if (urutan < 1) {
            throw new ValidasiException("Urutan prioritas sumber cadangan minimal 1.");
        }
        this.urutanPrioritas = urutan;
    }
}