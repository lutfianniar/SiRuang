package exception;

/**
 * Dilempar ketika jumlah peserta kegiatan melebihi kapasitas ruangan
 * yang dipilih.
 */
public class KapasitasException extends Exception {

    private static final long serialVersionUID = 1L;

    public KapasitasException(String pesan) {
        super(pesan);
    }
}
