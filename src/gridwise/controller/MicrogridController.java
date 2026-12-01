package gridwise.controller;

import gridwise.exception.PenyimpananException;
import gridwise.exception.ValidasiException;
import gridwise.model.Beban;
import gridwise.model.Genset;
import gridwise.model.Microgrid;
import gridwise.model.PLN;
import gridwise.model.PanelSurya;
import gridwise.model.StatusSumber;
import gridwise.model.SumberEnergi;
import gridwise.model.TurbinAngin;
import gridwise.repository.MicrogridRepository;

/**
 * Mengoordinasikan pengelolaan konfigurasi sumber energi, baterai, dan beban
 * serta menyimpannya ke basis data (UC01, UC02, UC03, UC06).
 */
public class MicrogridController {
    private final Microgrid microgrid;
    private final MicrogridRepository repository;

    public MicrogridController(Microgrid microgrid, MicrogridRepository repository) {
        this.microgrid = microgrid;
        this.repository = repository;
    }

    public void tambahSumber(String jenis, String nama, double kapasitas, int urutan)
            throws ValidasiException, PenyimpananException {
        SumberEnergi sumber = buatSumber(jenis, nama, kapasitas, urutan);
        microgrid.tambahSumber(sumber);
        repository.simpan(microgrid);
    }

    public void ubahSumber(String namaLama, String jenis, String nama, double kapasitas, int urutan)
            throws ValidasiException, PenyimpananException {
        SumberEnergi lama = microgrid.cariSumber(namaLama);
        SumberEnergi baru = buatSumber(jenis, nama, kapasitas, urutan);
        baru.setStatus(lama.getStatus());
        microgrid.ubahSumber(namaLama, baru);
        repository.simpan(microgrid);
    }

    public void hapusSumber(String nama) throws ValidasiException, PenyimpananException {
        microgrid.hapusSumber(nama);
        repository.simpan(microgrid);
    }

    public void ubahStatusSumber(String nama, StatusSumber status)
            throws ValidasiException, PenyimpananException {
        SumberEnergi sumber = microgrid.cariSumber(nama);
        sumber.setStatus(status);
        repository.simpan(microgrid);
    }

    public void aturBaterai(double kapasitas, double levelAwal)
            throws ValidasiException, PenyimpananException {
        microgrid.getBaterai().aturKonfigurasi(kapasitas, levelAwal);
        repository.simpan(microgrid);
    }

    public void tambahBeban(String nama, double daya, int jamMulai, int jamSelesai, int prioritas)
            throws ValidasiException, PenyimpananException {
        Beban beban = new Beban(nama, daya, jamMulai, jamSelesai, prioritas);
        microgrid.tambahBeban(beban);
        repository.simpan(microgrid);
    }

    public void ubahBeban(String namaLama, String nama, double daya, int jamMulai, int jamSelesai, int prioritas)
            throws ValidasiException, PenyimpananException {
        Beban baru = new Beban(nama, daya, jamMulai, jamSelesai, prioritas);
        microgrid.ubahBeban(namaLama, baru);
        repository.simpan(microgrid);
    }

    public void hapusBeban(String nama) throws ValidasiException, PenyimpananException {
        microgrid.hapusBeban(nama);
        repository.simpan(microgrid);
    }

    public Microgrid getMicrogrid() {
        return microgrid;
    }

    private SumberEnergi buatSumber(String jenis, String nama, double kapasitas, int urutan)
            throws ValidasiException {
        if (jenis == null || jenis.trim().isEmpty()) {
            throw new ValidasiException("Jenis sumber energi harus dipilih.");
        }
        switch (jenis.trim().toUpperCase()) {
            case "PANEL SURYA":
            case "PANEL_SURYA":
                return new PanelSurya(nama, kapasitas);
            case "TURBIN ANGIN":
            case "TURBIN_ANGIN":
                return new TurbinAngin(nama, kapasitas);
            case "PLN":
                return new PLN(nama, kapasitas, urutan);
            case "GENSET":
                return new Genset(nama, kapasitas, urutan);
            default:
                throw new ValidasiException("Jenis sumber energi tidak dikenali: " + jenis);
        }
    }
}