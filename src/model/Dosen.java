package model;

/** Dosen: maksimal 12 jam per peminjaman, pengajuan langsung "Terjadwal". */
public class Dosen extends Pengguna {

    public Dosen(String idPengguna, String nama, String password, String prodi) {
        super(idPengguna, nama, password, prodi);
    }

    @Override
    public String getPeran() {
        return "DOSEN";
    }

    @Override
    public int getMaksimalDurasiJam() {
        return 12;
    }

    @Override
    public String getStatusAwalPengajuan() {
        return "Terjadwal";
    }
}
