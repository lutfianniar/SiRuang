package model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Jadwal insidental hasil pengajuan peminjaman ruangan. Pilihan keperluan
 * standar: "Kuliah Pengganti", "Rapat Organisasi (BEM/HIMA)", dan
 * "Kegiatan / Seminar Organisasi".
 */
public class JadwalInsidental extends Jadwal {

    private String keperluan;

    /**
     * Constructor pengajuan baru: ID otomatis, status dari peran peminjam.
     *
     * @param idJadwalAsal ID jadwal yang digantikan; {@code null} atau kosong berarti "-"
     */
    public JadwalInsidental(Ruangan ruangan, Pengguna peminjam, String kegiatan,
                            LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                            int jumlahPeserta, String keperluan, String idJadwalAsal) {
        super(ruangan, peminjam, kegiatan, tanggal, jamMulai, jamSelesai, jumlahPeserta, idJadwalAsal);
        this.keperluan = keperluan;
    }

    /** Constructor lengkap untuk rekonstruksi dari file CSV. */
    public JadwalInsidental(String idJadwal, Ruangan ruangan, Pengguna peminjam, String kegiatan,
                            LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                            int jumlahPeserta, String status, String catatanAdmin,
                            String idJadwalAsal, String keperluan) {
        super(idJadwal, ruangan, peminjam, kegiatan, tanggal, jamMulai, jamSelesai,
                jumlahPeserta, status, catatanAdmin, idJadwalAsal);
        this.keperluan = keperluan;
    }

    public String getKeperluan() {
        return keperluan;
    }

    public void setKeperluan(String keperluan) {
        this.keperluan = keperluan;
    }

    @Override
    public String getJenisJadwal() {
        return "INSIDENTAL";
    }

    @Override
    public String getInfoTambahan() {
        String asal = getIdJadwalAsal();
        return "-".equals(asal) ? keperluan : keperluan + " (Pengganti jadwal " + asal + ")";
    }
}
