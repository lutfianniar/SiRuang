package model;

/** Ruang rapat dengan fasilitas khusus, misalnya "Smart TV & Sound System". */
public class RuangRapat extends Ruangan {

    private String fasilitasRapat;

    public RuangRapat(String kodeRuang, String namaRuang, int kapasitas, String fasilitasRapat) {
        super(kodeRuang, namaRuang, kapasitas);
        this.fasilitasRapat = fasilitasRapat;
    }

    public String getFasilitasRapat() {
        return fasilitasRapat;
    }

    public void setFasilitasRapat(String fasilitasRapat) {
        this.fasilitasRapat = fasilitasRapat;
    }

    @Override
    public String getJenisRuangan() {
        return "RAPAT";
    }

    @Override
    public String getDetailFasilitas() {
        return "Fasilitas rapat: " + fasilitasRapat;
    }
}
