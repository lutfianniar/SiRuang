package model;

import java.time.LocalDate;
import java.time.LocalTime;

/** Jadwal kuliah tetap semester berjalan (termasuk blok ruangan S-1 Sains Data). */
public class JadwalTetap extends Jadwal {

    private int semester;
    private String kelas;
    private boolean isPraktikum;

    /** Constructor jadwal tetap baru (ID otomatis, status mengikuti peran peminjam). */
    public JadwalTetap(Ruangan ruangan, Pengguna peminjam, String kegiatan,
                       LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                       int jumlahPeserta, int semester, String kelas, boolean isPraktikum) {
        super(ruangan, peminjam, kegiatan, tanggal, jamMulai, jamSelesai, jumlahPeserta, "-");
        this.semester = semester;
        this.kelas = kelas;
        this.isPraktikum = isPraktikum;
    }

    /** Constructor lengkap untuk rekonstruksi dari file CSV. */
    public JadwalTetap(String idJadwal, Ruangan ruangan, Pengguna peminjam, String kegiatan,
                       LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                       int jumlahPeserta, String status, String catatanAdmin,
                       String idJadwalAsal, int semester, String kelas, boolean isPraktikum) {
        super(idJadwal, ruangan, peminjam, kegiatan, tanggal, jamMulai, jamSelesai,
                jumlahPeserta, status, catatanAdmin, idJadwalAsal);
        this.semester = semester;
        this.kelas = kelas;
        this.isPraktikum = isPraktikum;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public boolean isPraktikum() {
        return isPraktikum;
    }

    public void setPraktikum(boolean isPraktikum) {
        this.isPraktikum = isPraktikum;
    }

    @Override
    public String getJenisJadwal() {
        return "TETAP";
    }

    @Override
    public String getInfoTambahan() {
        String info = (semester > 0 ? "Semester " + semester + ", " : "") + "Kelas " + kelas;
        return isPraktikum ? info + " (Praktikum)" : info;
    }
}
