package exception;

/**
 * Dilempar ketika sebuah pengajuan jadwal tidak dapat diterima karena
 * bertabrakan dengan jadwal lain, atau melanggar batas waktu peminjaman
 * (tanggal sudah lewat, durasi melebihi batas, jam tidak valid).
 */
public class JadwalBentrokException extends Exception {

    private static final long serialVersionUID = 1L;

    public JadwalBentrokException(String pesan) {
        super(pesan);
    }
}
