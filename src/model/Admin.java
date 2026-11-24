package model;

/** Admin/staf sarpras: maksimal 12 jam per peminjaman, pengajuan langsung "Terjadwal". */
public class Admin extends Pengguna {

    public Admin(String idPengguna, String nama, String password, String prodi) {
        super(idPengguna, nama, password, prodi);
    }

    @Override
    public String getPeran() {
        return "ADMIN";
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
