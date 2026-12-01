package gridwise.model;

import gridwise.exception.ValidasiException;

public abstract class SumberEnergi {
    private String nama;
    private double kapasitasMaks;
    private StatusSumber status;

    public SumberEnergi(String nama, double kapasitasMaks) throws ValidasiException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new ValidasiException("Nama sumber energi tidak boleh kosong.");
        }
        validasiPositif(kapasitasMaks, "Kapasitas maksimum");
        this.nama = nama.trim();
        this.kapasitasMaks = kapasitasMaks;
        this.status = StatusSumber.AKTIF;
    }

    public abstract double hitungDayaTersedia(SkenarioCuaca sc, int jamHari);

    public abstract String getJenis();

    public boolean isAktif() {
        return this.status == StatusSumber.AKTIF;
    }

    public void setStatus(StatusSumber status) throws ValidasiException {
        if (status == null) {
            throw new ValidasiException("Status sumber tidak boleh kosong.");
        }
        this.status = status;
    }

    public void setKapasitasMaks(double kapasitas) throws ValidasiException {
        validasiPositif(kapasitas, "Kapasitas maksimum");
        this.kapasitasMaks = kapasitas;
    }

    public String getNama() {
        return nama;
    }

    public double getKapasitasMaks() {
        return kapasitasMaks;
    }

    public StatusSumber getStatus() {
        return status;
    }

    protected void validasiPositif(double nilai, String label) throws ValidasiException {
        if (nilai <= 0) {
            throw new ValidasiException(label + " harus lebih dari 0.");
        }
    }
}