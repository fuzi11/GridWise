package gridwise.controller;

import gridwise.exception.PenyimpananException;
import gridwise.exception.ValidasiException;
import gridwise.model.Microgrid;
import gridwise.model.PengelolaDistribusi;
import gridwise.model.Simulasi;
import gridwise.model.SkenarioCuaca;
import gridwise.repository.SimulasiRepository;
import java.util.List;

/**
 * Mengoordinasikan validasi prasyarat simulasi, eksekusi simulasi,
 * serta penyimpanan dan pembacaan riwayat simulasi (UC04, UC08).
 */
public class SimulasiController {
    private final Microgrid microgrid;
    private final PengelolaDistribusi pengelola;
    private final SimulasiRepository repository;

    public SimulasiController(
            Microgrid microgrid,
            PengelolaDistribusi pengelola,
            SimulasiRepository repository) {
        this.microgrid = microgrid;
        this.pengelola = pengelola;
        this.repository = repository;
    }

    public Simulasi jalankanSimulasi(int durasiJam, SkenarioCuaca sc)
            throws ValidasiException, PenyimpananException {
        periksaKonfigurasi();
        Simulasi simulasi = new Simulasi(durasiJam, sc);
        simulasi.jalankan(microgrid, pengelola);
        repository.simpan(simulasi);
        return simulasi;
    }

    public List<Simulasi> ambilRiwayat() throws PenyimpananException {
        return repository.ambilSemua();
    }

    public Simulasi ambilDetail(int id) throws PenyimpananException {
        return repository.cariById(id);
    }

    private void periksaKonfigurasi() throws ValidasiException {
        if (microgrid.getDaftarSumber().isEmpty()) {
            throw new ValidasiException("Belum ada sumber energi yang terdaftar pada microgrid.");
        }
        if (microgrid.getDaftarBeban().isEmpty()) {
            throw new ValidasiException("Belum ada beban listrik yang terdaftar pada microgrid.");
        }
    }
}