package model;

/**
 * Abstraksi pengguna aplikasi. Peran (dosen, mahasiswa, admin) menentukan
 * batas durasi peminjaman dan status awal sebuah pengajuan.
 */
public abstract class Pengguna {

    private String idPengguna;
    private String nama;
    private String password;

    public Pengguna(String idPengguna, String nama, String password) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.password = password;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /** Membandingkan password yang diketik dengan password tersimpan. */
    public boolean cekPassword(String inputPassword) {
        return password != null && password.equals(inputPassword);
    }

    /** Nama peran: "DOSEN", "MAHASISWA", atau "ADMIN". */
    public abstract String getPeran();

    /** Batas maksimal durasi satu peminjaman, dalam jam. */
    public abstract int getMaksimalDurasiJam();

    /** Status awal pengajuan peminjaman milik pengguna ini. */
    public abstract String getStatusAwalPengajuan();

    @Override
    public String toString() {
        return idPengguna + " - " + nama + " (" + getPeran() + ")";
    }
}
