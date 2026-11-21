package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Abstraksi satu entri jadwal penggunaan ruangan pada tanggal tertentu.
 *
 * <p>Terdapat dua constructor:
 * <ul>
 *   <li>pengajuan baru: ID dibuat otomatis (JDW-001, JDW-002, ...), status awal
 *       diambil dari {@link Pengguna#getStatusAwalPengajuan()}, catatan admin "-";</li>
 *   <li>lengkap: untuk rekonstruksi data dari file CSV, sekaligus menggeser
 *       {@code counter} agar tidak pernah bentrok dengan nomor ID yang sudah ada.</li>
 * </ul>
 */
public abstract class Jadwal {

    public static final String STATUS_MENUNGGU = "Menunggu Persetujuan";
    public static final String STATUS_TERJADWAL = "Terjadwal";
    public static final String STATUS_BERLANGSUNG = "Berlangsung";
    public static final String STATUS_SELESAI = "Selesai";
    public static final String STATUS_DITOLAK = "Ditolak";
    public static final String STATUS_DIPINDAHKAN = "Dipindahkan";

    private static final String[] DAFTAR_STATUS = {
        STATUS_MENUNGGU, STATUS_TERJADWAL, STATUS_BERLANGSUNG,
        STATUS_SELESAI, STATUS_DITOLAK, STATUS_DIPINDAHKAN
    };

    /** Nomor urut untuk ID jadwal berikutnya. */
    private static int counter = 1;

    private String idJadwal;
    private Ruangan ruangan;
    private Pengguna peminjam;
    private String kegiatan;
    private LocalDate tanggal;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private int jumlahPeserta;
    private String status;
    private String catatanAdmin;
    private String idJadwalAsal;

    /**
     * Constructor pengajuan baru. ID dibuat otomatis, status diisi dari
     * {@code peminjam.getStatusAwalPengajuan()}, catatan admin "-". ID jadwal asal
     * bernilai "-" bila {@code idJadwalAsal} null atau kosong.
     */
    protected Jadwal(Ruangan ruangan, Pengguna peminjam, String kegiatan,
                     LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                     int jumlahPeserta, String idJadwalAsal) {
        Objects.requireNonNull(peminjam, "peminjam tidak boleh null");
        this.idJadwal = String.format("JDW-%03d", counter++);
        this.ruangan = ruangan;
        this.peminjam = peminjam;
        this.kegiatan = kegiatan;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.jumlahPeserta = jumlahPeserta;
        this.status = validasiStatus(peminjam.getStatusAwalPengajuan());
        this.catatanAdmin = "-";
        this.idJadwalAsal = kosongJadiStrip(idJadwalAsal);
    }

    /**
     * Constructor lengkap untuk membangun ulang data dari file CSV.
     * {@code counter} digeser bila nomor pada ID yang dibaca lebih besar
     * atau sama dengan counter saat ini.
     *
     * @throws IllegalArgumentException bila status bukan salah satu nilai yang diizinkan
     */
    protected Jadwal(String idJadwal, Ruangan ruangan, Pengguna peminjam, String kegiatan,
                     LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                     int jumlahPeserta, String status, String catatanAdmin,
                     String idJadwalAsal) {
        this.idJadwal = idJadwal;
        this.ruangan = ruangan;
        this.peminjam = peminjam;
        this.kegiatan = kegiatan;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.jumlahPeserta = jumlahPeserta;
        this.status = validasiStatus(status);
        this.catatanAdmin = kosongJadiStrip(catatanAdmin);
        this.idJadwalAsal = kosongJadiStrip(idJadwalAsal);
        sinkronkanCounter(idJadwal);
    }

    private static String kosongJadiStrip(String teks) {
        return (teks == null || teks.trim().isEmpty()) ? "-" : teks;
    }

    private static String validasiStatus(String status) {
        if (!isStatusValid(status)) {
            throw new IllegalArgumentException("Status jadwal tidak valid: " + status);
        }
        return status;
    }

    /** Menggeser counter agar ID berikutnya selalu lebih besar dari ID yang sudah ada. */
    private static void sinkronkanCounter(String idJadwal) {
        if (idJadwal == null) {
            return;
        }
        try {
            int nomor = Integer.parseInt(idJadwal.substring(idJadwal.lastIndexOf('-') + 1));
            if (nomor >= counter) {
                counter = nomor + 1;
            }
        } catch (NumberFormatException e) {
            // ID tidak berformat JDW-nnn: counter dibiarkan apa adanya.
        }
    }

    /** Apakah teks tersebut salah satu dari enam status yang diizinkan. */
    public static boolean isStatusValid(String status) {
        for (String s : DAFTAR_STATUS) {
            if (s.equals(status)) {
                return true;
            }
        }
        return false;
    }

    public String getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(String idJadwal) {
        this.idJadwal = idJadwal;
    }

    public Ruangan getRuangan() {
        return ruangan;
    }

    public void setRuangan(Ruangan ruangan) {
        this.ruangan = ruangan;
    }

    public Pengguna getPeminjam() {
        return peminjam;
    }

    public void setPeminjam(Pengguna peminjam) {
        this.peminjam = peminjam;
    }

    public String getKegiatan() {
        return kegiatan;
    }

    public void setKegiatan(String kegiatan) {
        this.kegiatan = kegiatan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public LocalTime getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(LocalTime jamMulai) {
        this.jamMulai = jamMulai;
    }

    public LocalTime getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(LocalTime jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public int getJumlahPeserta() {
        return jumlahPeserta;
    }

    public void setJumlahPeserta(int jumlahPeserta) {
        this.jumlahPeserta = jumlahPeserta;
    }

    public String getStatus() {
        return status;
    }

    /** @throws IllegalArgumentException bila status bukan salah satu nilai yang diizinkan */
    public void setStatus(String status) {
        this.status = validasiStatus(status);
    }

    public String getCatatanAdmin() {
        return catatanAdmin;
    }

    public void setCatatanAdmin(String catatanAdmin) {
        this.catatanAdmin = kosongJadiStrip(catatanAdmin);
    }

    public String getIdJadwalAsal() {
        return idJadwalAsal;
    }

    public void setIdJadwalAsal(String idJadwalAsal) {
        this.idJadwalAsal = kosongJadiStrip(idJadwalAsal);
    }

    /** Jenis jadwal: "TETAP" atau "INSIDENTAL". */
    public abstract String getJenisJadwal();

    /** Keterangan tambahan yang khusus untuk jenis jadwal ini. */
    public abstract String getInfoTambahan();

    @Override
    public String toString() {
        return idJadwal + " | " + getJenisJadwal() + " | "
                + (ruangan != null ? ruangan.getKodeRuang() : "-") + " | "
                + tanggal + " " + jamMulai + "-" + jamSelesai + " | "
                + kegiatan + " | " + status;
    }
}
