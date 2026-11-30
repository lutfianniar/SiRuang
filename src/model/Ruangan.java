package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Abstraksi sebuah ruangan yang dapat dijadwalkan.
 * Subclass menentukan jenis ruangan dan detail fasilitasnya.
 */
public abstract class Ruangan {

    private String kodeRuang;
    private String namaRuang;
    private int kapasitas;

    public Ruangan(String kodeRuang, String namaRuang, int kapasitas) {
        this.kodeRuang = kodeRuang;
        this.namaRuang = namaRuang;
        this.kapasitas = kapasitas;
    }

    public String getKodeRuang() {
        return kodeRuang;
    }

    public void setKodeRuang(String kodeRuang) {
        this.kodeRuang = kodeRuang;
    }

    public String getNamaRuang() {
        return namaRuang;
    }

    public void setNamaRuang(String namaRuang) {
        this.namaRuang = namaRuang;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    /** Apakah ruangan ini hanya boleh digunakan pada hari Rabu. */
    public boolean hanyaBolehRabu() {
        return "R5402".equals(kodeNormalisasi());
    }

    /** Apakah peminjaman ruangan ini memerlukan izin Satpam. */
    public boolean perluIzinSatpam() {
        return "LAB2UPTTIK".equals(kodeNormalisasi());
    }

    /** Ruangan yang memerlukan izin Satpam tidak dapat dipinjam melalui aplikasi. */
    public boolean bolehDipinjam() {
        return !perluIzinSatpam();
    }

    private String kodeNormalisasi() {
        return kodeRuang == null ? ""
                : kodeRuang.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    /** Memeriksa apakah ruangan boleh digunakan pada tanggal yang dipilih. */
    public boolean bolehDigunakanPada(LocalDate tanggal) {
        return !hanyaBolehRabu()
                || (tanggal != null && tanggal.getDayOfWeek() == DayOfWeek.WEDNESDAY);
    }

    /** Keterangan operasional untuk ditampilkan pada kartu dan pilihan ruangan. */
    public String getKeteranganOperasional() {
        if (perluIzinSatpam()) {
            return "Peminjaman memerlukan izin Satpam";
        }
        return hanyaBolehRabu() ? "Khusus penggunaan hari Rabu" : "";
    }

    /** Jenis ruangan: "KELAS", "LAB", atau "RAPAT". */
    public abstract String getJenisRuangan();

    /** Ringkasan fasilitas khusus ruangan. */
    public abstract String getDetailFasilitas();

    @Override
    public String toString() {
        String keterangan = perluIzinSatpam() ? " · Perlu izin Satpam"
                : (hanyaBolehRabu() ? " · Khusus hari Rabu" : "");
        return kodeRuang + " - " + namaRuang + " (Kapasitas: " + kapasitas + ")" + keterangan;
    }
}
