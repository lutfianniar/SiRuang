package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

/**
 * Jadwal kuliah tetap semester berjalan milik sebuah program studi.
 *
 * <p>Objek ini juga dipakai sebagai <i>template</i> baris {@code jadwal_tetap.csv}
 * (lihat {@link #buatTemplate}): hari mingguan template dibaca dari
 * {@link #getHari()}, sedangkan tanggalnya hanyalah tanggal acuan.
 */
public class JadwalTetap extends Jadwal {

    /** ID khusus template; tidak berformat JDW-nnn sehingga tidak menggeser counter ID. */
    public static final String ID_TEMPLATE = "TPL";

    /** Senin acuan untuk tanggal template. */
    private static final LocalDate SENIN_ACUAN = LocalDate.of(2001, 1, 1);

    private int semester;
    private String kelas;
    private boolean isPraktikum;
    private String prodi;

    /** Constructor jadwal tetap baru (ID otomatis, status mengikuti peran peminjam). */
    public JadwalTetap(Ruangan ruangan, Pengguna peminjam, String kegiatan,
                       LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                       int jumlahPeserta, int semester, String kelas, boolean isPraktikum,
                       String prodi) {
        super(ruangan, peminjam, kegiatan, tanggal, jamMulai, jamSelesai, jumlahPeserta, "-");
        this.semester = semester;
        this.kelas = kelas;
        this.isPraktikum = isPraktikum;
        this.prodi = normalisasiProdi(prodi);
    }

    /** Constructor lengkap untuk rekonstruksi dari file CSV. */
    public JadwalTetap(String idJadwal, Ruangan ruangan, Pengguna peminjam, String kegiatan,
                       LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                       int jumlahPeserta, String status, String catatanAdmin,
                       String idJadwalAsal, int semester, String kelas, boolean isPraktikum,
                       String prodi) {
        super(idJadwal, ruangan, peminjam, kegiatan, tanggal, jamMulai, jamSelesai,
                jumlahPeserta, status, catatanAdmin, idJadwalAsal);
        this.semester = semester;
        this.kelas = kelas;
        this.isPraktikum = isPraktikum;
        this.prodi = normalisasiProdi(prodi);
    }

    /**
     * Membuat template jadwal tetap (satu baris {@code jadwal_tetap.csv}) tanpa
     * menambah counter ID jadwal.
     */
    public static JadwalTetap buatTemplate(Ruangan ruangan, Pengguna dosen, String kegiatan,
                                           DayOfWeek hari, LocalTime jamMulai, LocalTime jamSelesai,
                                           int semester, String kelas, boolean isPraktikum,
                                           String prodi) {
        LocalDate acuan = SENIN_ACUAN.with(TemporalAdjusters.nextOrSame(hari));
        return new JadwalTetap(ID_TEMPLATE, ruangan, dosen, kegiatan, acuan, jamMulai, jamSelesai,
                0, STATUS_TERJADWAL, "-", "-", semester, kelas, isPraktikum, prodi);
    }

    private static String normalisasiProdi(String prodi) {
        return (prodi == null || prodi.trim().isEmpty()) ? "-" : prodi.trim();
    }

    /** Hari dalam pekan, dibaca dari tanggal jadwal (atau tanggal acuan pada template). */
    public DayOfWeek getHari() {
        return getTanggal().getDayOfWeek();
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = normalisasiProdi(prodi);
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
        this.prodi = normalisasiProdi(prodi);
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
