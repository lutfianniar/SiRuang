package model;

/** Ruang kelas reguler dengan daftar fasilitas tertentu. */
public class RuangKelas extends Ruangan {

    private String fasilitasKelas;

    public RuangKelas(String kodeRuang, String namaRuang, int kapasitas, String fasilitasKelas) {
        super(kodeRuang, namaRuang, kapasitas);
        this.fasilitasKelas = fasilitasKelas;
    }

    public String getFasilitasKelas() {
        return fasilitasKelas;
    }

    public void setFasilitasKelas(String fasilitasKelas) {
        this.fasilitasKelas = fasilitasKelas;
    }

    @Override
    public String getJenisRuangan() {
        return "KELAS";
    }

    @Override
    public String getDetailFasilitas() {
        if (fasilitasKelas == null || fasilitasKelas.isBlank() || "-".equals(fasilitasKelas.trim())) {
            return "-";
        }
        return "Fasilitas: " + fasilitasKelas;
    }
}