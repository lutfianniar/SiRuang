package model;

/**
 * Mahasiswa: maksimal 12 jam per peminjaman (mendukung kegiatan BEM/HIMA
 * seharian penuh), pengajuan menunggu persetujuan admin.
 */
public class Mahasiswa extends Pengguna {

    public Mahasiswa(String idPengguna, String nama, String password, String prodi) {
        super(idPengguna, nama, password, prodi);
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
