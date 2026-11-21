package model;

/** Laboratorium komputer dengan spesifikasi PC tertentu. */
public class LabKomputer extends Ruangan {

    private String spesifikasiPC;

    public LabKomputer(String kodeRuang, String namaRuang, int kapasitas, String spesifikasiPC) {
        super(kodeRuang, namaRuang, kapasitas);
        this.spesifikasiPC = spesifikasiPC;
    }

    public String getSpesifikasiPC() {
        return spesifikasiPC;
    }

    public void setSpesifikasiPC(String spesifikasiPC) {
        this.spesifikasiPC = spesifikasiPC;
    }

    @Override
    public String getJenisRuangan() {
        return "LAB";
    }

    @Override
    public String getDetailFasilitas() {
        return "Spesifikasi PC: " + spesifikasiPC;
    }
}
