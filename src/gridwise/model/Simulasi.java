package gridwise.model;

import gridwise.exception.ValidasiException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan satu eksekusi simulasi microgrid beserta catatan hasil per jam.
 */
public class Simulasi {
    private int id;
    private LocalDateTime waktuMulai;
    private int durasiJam;
    private SkenarioCuaca skenario;
    private double levelAwalBaterai;
    private List<CatatanSimulasi> daftarCatatan;

    public Simulasi(int durasiJam, SkenarioCuaca skenario) throws ValidasiException {
        if (skenario == null) {
            throw new ValidasiException("Skenario cuaca harus dipilih.");
        }
        this.durasiJam = durasiJam;
        validasiDurasi();
        this.skenario = skenario;
        this.waktuMulai = LocalDateTime.now();
        this.daftarCatatan = new ArrayList<>();
    }

    /**
     * Konstruktor untuk memuat kembali data riwayat simulasi dari basis data.
     */
    public Simulasi(
            int id,
            LocalDateTime waktuMulai,
            int durasiJam,
            SkenarioCuaca skenario,
            double levelAwalBaterai,
            List<CatatanSimulasi> daftarCatatan) throws ValidasiException {
        this(durasiJam, skenario);
        this.id = id;
        this.waktuMulai = waktuMulai;
        this.levelAwalBaterai = levelAwalBaterai;
        if (daftarCatatan != null) {
            this.daftarCatatan.addAll(daftarCatatan);
        }
    }

    /**
     * Menjalankan simulasi dari jam ke-1 hingga durasiJam (AD01, BR10).
     */
    public void jalankan(Microgrid mg, PengelolaDistribusi pengelola) throws ValidasiException {
        if (mg == null || pengelola == null) {
            throw new ValidasiException("Konfigurasi microgrid atau pengelola distribusi tidak valid.");
        }
        mg.getBaterai().reset();
        this.levelAwalBaterai = mg.getBaterai().getLevelEnergi();
        this.waktuMulai = LocalDateTime.now();
        this.daftarCatatan.clear();

        for (int jamKe = 1; jamKe <= durasiJam; jamKe++) {
            CatatanSimulasi catatan = pengelola.distribusikan(mg, skenario, jamKe);
            daftarCatatan.add(catatan);
        }
    }

    private void validasiDurasi() throws ValidasiException {
        if (durasiJam < 1 || durasiJam > 168) {
            throw new ValidasiException("Durasi simulasi harus berada pada rentang 1 hingga 168 jam.");
        }
    }

    public double getTotalProduksi() {
        return daftarCatatan.stream().mapToDouble(CatatanSimulasi::getTotalProduksi).sum();
    }

    public double getTotalKonsumsi() {
        return daftarCatatan.stream().mapToDouble(CatatanSimulasi::getTotalKonsumsi).sum();
    }

    public double getTotalCadangan() {
        return daftarCatatan.stream().mapToDouble(CatatanSimulasi::getEnergiCadangan).sum();
    }

    public double getTotalTerbuang() {
        return daftarCatatan.stream().mapToDouble(CatatanSimulasi::getEnergiTerbuang).sum();
    }

    public int getJumlahJamBebanDiputus() {
        int jumlah = 0;
        for (CatatanSimulasi c : daftarCatatan) {
            if (!c.getBebanDiputus().isEmpty()) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public List<CatatanSimulasi> getDaftarCatatan() {
        return Collections.unmodifiableList(daftarCatatan);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public int getDurasiJam() {
        return durasiJam;
    }

    public SkenarioCuaca getSkenario() {
        return skenario;
    }

    public double getLevelAwalBaterai() {
        return levelAwalBaterai;
    }
}