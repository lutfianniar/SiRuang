package model;

/** Ruang kelas reguler, dengan atau tanpa proyektor. */
public class RuangKelas extends Ruangan {

    private boolean adaProyektor;

    public RuangKelas(String kodeRuang, String namaRuang, int kapasitas, boolean adaProyektor) {
        super(kodeRuang, namaRuang, kapasitas);
        this.adaProyektor = adaProyektor;
    }

    public boolean isAdaProyektor() {
        return adaProyektor;
    }

    public void setAdaProyektor(boolean adaProyektor) {
        this.adaProyektor = adaProyektor;
    }

    @Override
    public String getJenisRuangan() {
        return "KELAS";
    }

    @Override
    public String getDetailFasilitas() {
        return "Proyektor: " + (adaProyektor ? "Ada" : "Tidak ada");
    }
}
