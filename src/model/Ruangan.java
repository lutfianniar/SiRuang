package model;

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

    /** Jenis ruangan: "KELAS", "LAB", atau "RAPAT". */
    public abstract String getJenisRuangan();

    /** Ringkasan fasilitas khusus ruangan. */
    public abstract String getDetailFasilitas();

    @Override
    public String toString() {
        return kodeRuang + " - " + namaRuang + " (Kapasitas: " + kapasitas + ")";
    }
}
