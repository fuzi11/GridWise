package gridwise.model;

import gridwise.exception.ValidasiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Microgrid {
    private String nama;
    private List<SumberEnergi> daftarSumber;
    private Baterai baterai;
    private List<Beban> daftarBeban;

    public Microgrid(String nama, Baterai baterai) throws ValidasiException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new ValidasiException("Nama microgrid tidak boleh kosong.");
        }
        if (baterai == null) {
            throw new ValidasiException("Microgrid harus memiliki satu unit baterai.");
        }
        this.nama = nama.trim();
        this.baterai = baterai;
        this.daftarSumber = new ArrayList<>();
        this.daftarBeban = new ArrayList<>();
    }

    public void tambahSumber(SumberEnergi sumber) throws ValidasiException {
        if (sumber == null) {
            throw new ValidasiException("Objek sumber energi tidak valid.");
        }
        if (adaNamaSumber(sumber.getNama(), null)) {
            throw new ValidasiException("Nama sumber energi '" + sumber.getNama() + "' sudah digunakan (BR09).");
        }
        daftarSumber.add(sumber);
    }

    public void ubahSumber(String namaLama, SumberEnergi baru) throws ValidasiException {
        if (baru == null) {
            throw new ValidasiException("Data sumber energi baru tidak valid.");
        }
        int indeks = cariIndeksSumber(namaLama);
        if (indeks == -1) {
            throw new ValidasiException("Sumber energi '" + namaLama + "' tidak ditemukan.");
        }
        if (adaNamaSumber(baru.getNama(), namaLama)) {
            throw new ValidasiException("Nama sumber energi '" + baru.getNama() + "' sudah digunakan (BR09).");
        }
        daftarSumber.set(indeks, baru);
    }

    public void hapusSumber(String nama) throws ValidasiException {
        int indeks = cariIndeksSumber(nama);
        if (indeks == -1) {
            throw new ValidasiException("Sumber energi '" + nama + "' tidak ditemukan.");
        }
        daftarSumber.remove(indeks);
    }

    public SumberEnergi cariSumber(String nama) throws ValidasiException {
        int indeks = cariIndeksSumber(nama);
        if (indeks == -1) {
            throw new ValidasiException("Sumber energi '" + nama + "' tidak ditemukan.");
        }
        return daftarSumber.get(indeks);
    }

    public void tambahBeban(Beban beban) throws ValidasiException {
        if (beban == null) {
            throw new ValidasiException("Objek beban tidak valid.");
        }
        if (adaNamaBeban(beban.getNama(), null)) {
            throw new ValidasiException("Nama beban '" + beban.getNama() + "' sudah digunakan (BR09).");
        }
        daftarBeban.add(beban);
    }

    public void ubahBeban(String namaLama, Beban baru) throws ValidasiException {
        if (baru == null) {
            throw new ValidasiException("Data beban baru tidak valid.");
        }
        int indeks = cariIndeksBeban(namaLama);
        if (indeks == -1) {
            throw new ValidasiException("Beban '" + namaLama + "' tidak ditemukan.");
        }
        if (adaNamaBeban(baru.getNama(), namaLama)) {
            throw new ValidasiException("Nama beban '" + baru.getNama() + "' sudah digunakan (BR09).");
        }
        daftarBeban.set(indeks, baru);
    }

    public void hapusBeban(String nama) throws ValidasiException {
        int indeks = cariIndeksBeban(nama);
        if (indeks == -1) {
            throw new ValidasiException("Beban '" + nama + "' tidak ditemukan.");
        }
        daftarBeban.remove(indeks);
    }

    public List<SumberTerbarukan> getSumberTerbarukan() {
        List<SumberTerbarukan> hasil = new ArrayList<>();
        for (SumberEnergi s : daftarSumber) {
            if (s instanceof SumberTerbarukan) {
                hasil.add((SumberTerbarukan) s);
            }
        }
        return hasil;
    }

    public List<SumberCadangan> getSumberCadangan() {
        List<SumberCadangan> hasil = new ArrayList<>();
        for (SumberEnergi s : daftarSumber) {
            if (s instanceof SumberCadangan) {
                hasil.add((SumberCadangan) s);
            }
        }
        hasil.sort(Comparator.comparingInt(SumberCadangan::getUrutanPrioritas));
        return hasil;
    }

    public List<Beban> getBebanAktif(int jamHari) {
        List<Beban> hasil = new ArrayList<>();
        for (Beban b : daftarBeban) {
            if (b.isAktifPada(jamHari)) {
                hasil.add(b);
            }
        }
        hasil.sort(Comparator.comparingInt(Beban::getPrioritas));
        return hasil;
    }

    public List<SumberEnergi> getDaftarSumber() {
        return Collections.unmodifiableList(daftarSumber);
    }

    public List<Beban> getDaftarBeban() {
        return Collections.unmodifiableList(daftarBeban);
    }

    public Baterai getBaterai() {
        return baterai;
    }

    public String getNama() {
        return nama;
    }

    private int cariIndeksSumber(String nama) {
        if (nama == null) return -1;
        for (int i = 0; i < daftarSumber.size(); i++) {
            if (daftarSumber.get(i).getNama().equalsIgnoreCase(nama.trim())) {
                return i;
            }
        }
        return -1;
    }

    private boolean adaNamaSumber(String namaBaru, String kecualikanNama) {
        for (SumberEnergi s : daftarSumber) {
            if (kecualikanNama != null && s.getNama().equalsIgnoreCase(kecualikanNama.trim())) {
                continue;
            }
            if (s.getNama().equalsIgnoreCase(namaBaru.trim())) {
                return true;
            }
        }
        return false;
    }

    private int cariIndeksBeban(String nama) {
        if (nama == null) return -1;
        for (int i = 0; i < daftarBeban.size(); i++) {
            if (daftarBeban.get(i).getNama().equalsIgnoreCase(nama.trim())) {
                return i;
            }
        }
        return -1;
    }

    private boolean adaNamaBeban(String namaBaru, String kecualikanNama) {
        for (Beban b : daftarBeban) {
            if (kecualikanNama != null && b.getNama().equalsIgnoreCase(kecualikanNama.trim())) {
                continue;
            }
            if (b.getNama().equalsIgnoreCase(namaBaru.trim())) {
                return true;
            }
        }
        return false;
    }
}