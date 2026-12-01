package gridwise.model;

import java.util.Arrays;
import java.util.List;

/**
 * Menyediakan profil faktor intensitas matahari dan kecepatan angin 24 jam (Tabel 3.11).
 */
public class SkenarioCuaca {
    private String nama;
    private double[] profilMatahari;
    private double[] profilAngin;

    public SkenarioCuaca(String nama, double[] profilMatahari, double[] profilAngin) {
        this.nama = nama;
        this.profilMatahari = Arrays.copyOf(profilMatahari, 24);
        this.profilAngin = Arrays.copyOf(profilAngin, 24);
    }

    public double getIntensitasMatahari(int jamHari) {
        return profilMatahari[Math.floorMod(jamHari, 24)];
    }

    public double getFaktorAngin(int jamHari) {
        return profilAngin[Math.floorMod(jamHari, 24)];
    }

    public String getNama() {
        return nama;
    }

    /**
     * Mengembalikan tiga skenario cuaca bawaan: Cerah, Berawan, dan Hujan.
     */
    public static List<SkenarioCuaca> daftarBawaan() {
        double[] matahariCerah = {
            0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
            0.10, 0.25, 0.45, 0.70, 0.85, 0.95,
            1.00, 0.95, 0.85, 0.65, 0.40, 0.15,
            0.0, 0.0, 0.0, 0.0, 0.0, 0.0
        };
        double[] anginCerah = {
            0.25, 0.25, 0.20, 0.20, 0.25, 0.25,
            0.30, 0.30, 0.35, 0.35, 0.35, 0.40,
            0.40, 0.35, 0.35, 0.30, 0.30, 0.25,
            0.25, 0.25, 0.30, 0.30, 0.25, 0.25
        };

        double[] matahariBerawan = {
            0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
            0.05, 0.12, 0.22, 0.35, 0.42, 0.48,
            0.50, 0.48, 0.40, 0.32, 0.20, 0.08,
            0.0, 0.0, 0.0, 0.0, 0.0, 0.0
        };
        double[] anginBerawan = {
            0.45, 0.45, 0.40, 0.45, 0.50, 0.50,
            0.55, 0.55, 0.50, 0.50, 0.55, 0.60,
            0.60, 0.55, 0.50, 0.50, 0.45, 0.45,
            0.50, 0.50, 0.45, 0.45, 0.45, 0.45
        };

        double[] matahariHujan = {
            0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
            0.02, 0.05, 0.10, 0.14, 0.18, 0.20,
            0.20, 0.18, 0.15, 0.10, 0.05, 0.02,
            0.0, 0.0, 0.0, 0.0, 0.0, 0.0
        };
        double[] anginHujan = {
            0.65, 0.65, 0.70, 0.70, 0.75, 0.75,
            0.70, 0.70, 0.65, 0.65, 0.70, 0.75,
            0.80, 0.75, 0.70, 0.70, 0.65, 0.65,
            0.70, 0.70, 0.70, 0.65, 0.65, 0.65
        };

        return List.of(
            new SkenarioCuaca("Cerah", matahariCerah, anginCerah),
            new SkenarioCuaca("Berawan", matahariBerawan, anginBerawan),
            new SkenarioCuaca("Hujan", matahariHujan, anginHujan)
        );
    }

    /**
     * Mencari skenario bawaan berdasarkan nama untuk pemuatan riwayat dari basis data.
     */
    public static SkenarioCuaca cariByNama(String nama) {
        for (SkenarioCuaca sc : daftarBawaan()) {
            if (sc.getNama().equalsIgnoreCase(nama)) {
                return sc;
            }
        }
        return daftarBawaan().get(0);
    }

    @Override
    public String toString() {
        return nama;
    }
}