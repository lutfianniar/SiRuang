package model;

/**
 * Mahasiswa: maksimal 12 jam per peminjaman (mendukung kegiatan BEM/HIMA
 * seharian penuh), pengajuan menunggu persetujuan admin.
 */
public class Mahasiswa extends Pengguna {

    public Mahasiswa(String idPengguna, String nama, String password) {
        super(idPengguna, nama, password);
    }

    @Override
    public String getPeran() {
        return "MAHASISWA";
    }

    @Override
    public int getMaksimalDurasiJam() {
        return 12;
    }

    @Override
    public String getStatusAwalPengajuan() {
        return "Menunggu Persetujuan";
    }
}
