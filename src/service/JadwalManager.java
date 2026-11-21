package service;

import exception.JadwalBentrokException;
import exception.KapasitasException;
import model.Jadwal;
import model.JadwalInsidental;
import model.Pengguna;
import model.Ruangan;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Pusat logika bisnis SiRuang: autentikasi, pengajuan dan persetujuan
 * peminjaman, pembatalan, pencarian, serta pembaruan status otomatis.
 *
 * <p><b>Thread-safety:</b> seluruh method publik bersifat {@code synchronized}
 * karena {@link #perbaruiStatusOtomatis()} dipanggil dari thread latar belakang
 * (StatusUpdaterTask) sementara GUI memakai method lain. Method pengambil daftar
 * mengembalikan salinan (snapshot), sehingga aman dilakukan iterasi di GUI.
 *
 * <p><b>Penanganan error untuk GUI:</b>
 * <ul>
 *   <li>{@code ajukanPeminjaman} melempar exception bertipe checked
 *       ({@link JadwalBentrokException}, {@link KapasitasException}) dengan pesan
 *       siap tampil;</li>
 *   <li>{@code prosesPersetujuan} dan {@code batalkanJadwal} melempar
 *       {@link IllegalArgumentException} (ID tidak ditemukan) atau
 *       {@link IllegalStateException} (tidak berhak / status tidak sesuai),
 *       juga dengan pesan siap tampil;</li>
 *   <li>kegagalan menulis file CSV dilempar sebagai {@link UncheckedIOException}.</li>
 * </ul>
 */
public class JadwalManager {

    private static final String PERAN_ADMIN = "ADMIN";
    private static final String KEPERLUAN_KULIAH_PENGGANTI = "Kuliah Pengganti";
    private static final String KATA_RAPAT = "Rapat";
    private static final int MAKS_JAM_KULIAH_PENGGANTI = 4;
    private static final int MAKS_JAM_RAPAT = 5;

    private final FileHandler fileHandler;
    private final List<Ruangan> daftarRuangan;
    private final List<Pengguna> daftarUser;
    private final List<Jadwal> daftarJadwal;

    /** Memuat ruangan, pengguna, dan jadwal (jadwal tetap digenerate bila belum ada). */
    public JadwalManager(FileHandler fileHandler) {
        this.fileHandler = Objects.requireNonNull(fileHandler, "fileHandler tidak boleh null");
        this.daftarRuangan = new ArrayList<>(fileHandler.loadRuangan());
        this.daftarUser = new ArrayList<>(fileHandler.loadUsers());
        this.daftarJadwal = new ArrayList<>(fileHandler.loadJadwal(daftarRuangan, daftarUser));
    }

    // ------------------------------------------------------------------
    // DATA DASAR
    // ------------------------------------------------------------------

    /** Salinan daftar seluruh ruangan. */
    public synchronized List<Ruangan> getDaftarRuangan() {
        return new ArrayList<>(daftarRuangan);
    }

    /** Salinan daftar seluruh jadwal (semua status). */
    public synchronized List<Jadwal> getDaftarJadwal() {
        return new ArrayList<>(daftarJadwal);
    }

    /**
     * Memeriksa ID dan password.
     *
     * @return pengguna yang cocok, atau {@code null} bila ID/password salah
     */
    public synchronized Pengguna autentikasi(String id, String password) {
        if (id == null || password == null) {
            return null;
        }
        String idBersih = id.trim();
        for (Pengguna p : daftarUser) {
            if (p.getIdPengguna().equalsIgnoreCase(idBersih) && p.cekPassword(password)) {
                return p;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // PENGAJUAN
    // ------------------------------------------------------------------

    /**
     * Memvalidasi dan menyimpan pengajuan peminjaman ruangan. Status awal
     * pengajuan mengikuti peran peminjam (dosen/admin langsung "Terjadwal",
     * mahasiswa "Menunggu Persetujuan").
     *
     * <p>Urutan validasi: jam, tanggal, kapasitas, durasi, lalu bentrok.
     * Bila pengajuan dosen/admin langsung "Terjadwal" dan merujuk
     * {@code idJadwalAsal}, jadwal asal otomatis menjadi "Dipindahkan".
     *
     * <p>Catatan: pernyataan {@code assert} hanya aktif bila JVM dijalankan dengan
     * {@code -ea}. Pemeriksaan yang sama tetap dilakukan sebagai exception biasa,
     * sehingga validasi tidak hilang saat assertion dimatikan.
     *
     * @throws JadwalBentrokException bila waktu/tanggal/durasi tidak valid atau bentrok
     * @throws KapasitasException     bila jumlah peserta melebihi kapasitas ruangan
     */
    public synchronized void ajukanPeminjaman(JadwalInsidental baru)
            throws JadwalBentrokException, KapasitasException {
        Objects.requireNonNull(baru, "Data pengajuan tidak boleh kosong.");

        assert baru.getJamSelesai().isAfter(baru.getJamMulai()) : "Jam selesai harus setelah jam mulai";
        if (!baru.getJamSelesai().isAfter(baru.getJamMulai())) {
            throw new JadwalBentrokException("Jam selesai harus setelah jam mulai.");
        }

        if (baru.getTanggal().isBefore(LocalDate.now())) {
            throw new JadwalBentrokException(
                    "Tanggal peminjaman (" + baru.getTanggal() + ") sudah lewat.");
        }

        Ruangan ruangan = baru.getRuangan();
        if (baru.getJumlahPeserta() > ruangan.getKapasitas()) {
            throw new KapasitasException("Jumlah peserta (" + baru.getJumlahPeserta()
                    + ") melebihi kapasitas ruangan " + ruangan.getKodeRuang()
                    + " (" + ruangan.getKapasitas() + ").");
        }

        validasiDurasi(baru);

        Jadwal bentrok = cariJadwalBentrok(ruangan, baru.getTanggal(),
                baru.getJamMulai(), baru.getJamSelesai());
        if (bentrok != null) {
            throw new JadwalBentrokException("Ruangan " + ruangan.getKodeRuang() + " pada "
                    + baru.getTanggal() + " bentrok dengan kegiatan \"" + bentrok.getKegiatan()
                    + "\" (" + bentrok.getJamMulai() + " - " + bentrok.getJamSelesai()
                    + ", status: " + bentrok.getStatus() + ").");
        }

        daftarJadwal.add(baru);
        if (Jadwal.STATUS_TERJADWAL.equals(baru.getStatus())) {
            tandaiJadwalAsalDipindahkan(baru.getIdJadwalAsal());
        }
        try {
            fileHandler.saveJadwal(daftarJadwal);
        } catch (UncheckedIOException e) {
            daftarJadwal.remove(baru); // jangan biarkan memori berbeda dari file
            throw e;
        }
    }

    private void validasiDurasi(JadwalInsidental baru) throws JadwalBentrokException {
        long menit = Duration.between(baru.getJamMulai(), baru.getJamSelesai()).toMinutes();
        Pengguna peminjam = baru.getPeminjam();

        int maksJam = peminjam.getMaksimalDurasiJam();
        if (menit > maksJam * 60L) {
            throw new JadwalBentrokException("Durasi peminjaman melebihi batas maksimal "
                    + maksJam + " jam untuk peran " + peminjam.getPeran() + ".");
        }

        String keperluan = baru.getKeperluan();
        if (keperluan == null) {
            return;
        }
        if (KEPERLUAN_KULIAH_PENGGANTI.equalsIgnoreCase(keperluan.trim())
                && menit > MAKS_JAM_KULIAH_PENGGANTI * 60L) {
            throw new JadwalBentrokException("Durasi Kuliah Pengganti maksimal 4 jam.");
        }
        if (keperluan.contains(KATA_RAPAT) && menit > MAKS_JAM_RAPAT * 60L) {
            throw new JadwalBentrokException("Durasi Rapat Organisasi maksimal 5 jam.");
        }
    }

    // ------------------------------------------------------------------
    // PENCARIAN
    // ------------------------------------------------------------------

    /**
     * Mencari ruangan yang kosong pada tanggal dan rentang jam tertentu.
     *
     * @param minKapasitas kapasitas minimal yang dibutuhkan
     * @param jenisRuang   "KELAS", "LAB", atau "RAPAT"; {@code null}, kosong, atau "SEMUA" = semua jenis
     */
    public synchronized List<Ruangan> cariRuanganTersedia(LocalDate tanggal, LocalTime mulai,
                                                          LocalTime selesai, int minKapasitas,
                                                          String jenisRuang) {
        List<Ruangan> hasil = new ArrayList<>();
        boolean semuaJenis = jenisRuang == null || jenisRuang.trim().isEmpty()
                || jenisRuang.trim().equalsIgnoreCase("SEMUA");

        for (Ruangan r : daftarRuangan) {
            if (r.getKapasitas() < minKapasitas) {
                continue;
            }
            if (!semuaJenis && !r.getJenisRuangan().equalsIgnoreCase(jenisRuang.trim())) {
                continue;
            }
            if (cariJadwalBentrok(r, tanggal, mulai, selesai) == null) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    /**
     * Menyaring jadwal. Parameter yang {@code null}/kosong diabaikan ("Semua" juga
     * berarti tanpa filter untuk status). Keyword dicocokkan (tanpa membedakan huruf
     * besar/kecil) dengan ID jadwal, kegiatan, kode/nama ruangan, dan nama peminjam.
     * Hasil diurutkan menurut tanggal, jam mulai, lalu ID.
     */
    public synchronized List<Jadwal> filterJadwal(String keyword, LocalDate tanggal, String status) {
        String kata = (keyword == null) ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String statusDicari = (status == null) ? "" : status.trim();
        boolean semuaStatus = statusDicari.isEmpty() || statusDicari.equalsIgnoreCase("Semua");

        List<Jadwal> hasil = new ArrayList<>();
        for (Jadwal j : daftarJadwal) {
            if (tanggal != null && !tanggal.equals(j.getTanggal())) {
                continue;
            }
            if (!semuaStatus && !statusDicari.equalsIgnoreCase(j.getStatus())) {
                continue;
            }
            if (!kata.isEmpty() && !cocokKeyword(j, kata)) {
                continue;
            }
            hasil.add(j);
        }
        hasil.sort(Comparator
                .comparing(Jadwal::getTanggal)
                .thenComparing(Jadwal::getJamMulai)
                .thenComparing(Jadwal::getIdJadwal));
        return hasil;
    }

    private boolean cocokKeyword(Jadwal j, String kata) {
        return j.getIdJadwal().toLowerCase(Locale.ROOT).contains(kata)
                || j.getKegiatan().toLowerCase(Locale.ROOT).contains(kata)
                || j.getRuangan().getKodeRuang().toLowerCase(Locale.ROOT).contains(kata)
                || j.getRuangan().getNamaRuang().toLowerCase(Locale.ROOT).contains(kata)
                || j.getPeminjam().getNama().toLowerCase(Locale.ROOT).contains(kata);
    }

    // ------------------------------------------------------------------
    // PERSETUJUAN DAN PEMBATALAN
    // ------------------------------------------------------------------

    /**
     * Memproses pengajuan yang berstatus "Menunggu Persetujuan".
     * Disetujui: status "Terjadwal" dan, bila ada {@code idJadwalAsal}, jadwal asal
     * menjadi "Dipindahkan". Ditolak: status "Ditolak" dengan catatan admin.
     *
     * @throws IllegalArgumentException bila ID jadwal tidak ditemukan
     * @throws IllegalStateException    bila jadwal tidak sedang menunggu persetujuan
     */
    public synchronized void prosesPersetujuan(String idJadwal, boolean disetujui, String catatan) {
        Jadwal j = cariById(idJadwal);
        if (j == null) {
            throw new IllegalArgumentException("Jadwal dengan ID " + idJadwal + " tidak ditemukan.");
        }
        if (!Jadwal.STATUS_MENUNGGU.equals(j.getStatus())) {
            throw new IllegalStateException("Jadwal " + idJadwal
                    + " tidak berstatus Menunggu Persetujuan (status saat ini: " + j.getStatus() + ").");
        }

        if (disetujui) {
            j.setStatus(Jadwal.STATUS_TERJADWAL);
            if (catatan != null && !catatan.trim().isEmpty()) {
                j.setCatatanAdmin(catatan.trim());
            }
            tandaiJadwalAsalDipindahkan(j.getIdJadwalAsal());
        } else {
            j.setStatus(Jadwal.STATUS_DITOLAK);
            j.setCatatanAdmin(catatan);
        }
        fileHandler.saveJadwal(daftarJadwal);
    }

    /**
     * Membatalkan jadwal. Peminjam hanya boleh membatalkan jadwal miliknya sendiri yang
     * berstatus "Menunggu Persetujuan" atau "Terjadwal". Admin boleh membatalkan jadwal
     * siapa pun yang belum berstatus akhir (Selesai, Ditolak, Dipindahkan).
     * Jadwal yang dibatalkan berstatus "Ditolak" dengan catatan "Dibatalkan oleh ...",
     * sehingga ruangannya kembali tersedia.
     *
     * @throws IllegalArgumentException bila ID jadwal atau pengguna tidak valid
     * @throws IllegalStateException    bila pengguna tidak berhak atau status tidak memungkinkan
     */
    public synchronized void batalkanJadwal(String idJadwal, Pengguna userAktif) {
        if (userAktif == null) {
            throw new IllegalArgumentException("Pengguna aktif tidak boleh kosong.");
        }
        Jadwal j = cariById(idJadwal);
        if (j == null) {
            throw new IllegalArgumentException("Jadwal dengan ID " + idJadwal + " tidak ditemukan.");
        }

        boolean admin = PERAN_ADMIN.equals(userAktif.getPeran());
        boolean milikSendiri = j.getPeminjam().getIdPengguna().equals(userAktif.getIdPengguna());
        if (!admin && !milikSendiri) {
            throw new IllegalStateException("Anda hanya dapat membatalkan jadwal milik sendiri.");
        }

        String status = j.getStatus();
        boolean bisaDibatalkan;
        if (admin) {
            bisaDibatalkan = !(Jadwal.STATUS_SELESAI.equals(status)
                    || Jadwal.STATUS_DITOLAK.equals(status)
                    || Jadwal.STATUS_DIPINDAHKAN.equals(status));
        } else {
            bisaDibatalkan = Jadwal.STATUS_MENUNGGU.equals(status)
                    || Jadwal.STATUS_TERJADWAL.equals(status);
        }
        if (!bisaDibatalkan) {
            throw new IllegalStateException("Jadwal " + idJadwal
                    + " tidak dapat dibatalkan pada status \"" + status + "\".");
        }

        j.setStatus(Jadwal.STATUS_DITOLAK);
        j.setCatatanAdmin("Dibatalkan oleh " + userAktif.getNama()
                + " (" + userAktif.getPeran() + ")");
        fileHandler.saveJadwal(daftarJadwal);
    }

    // ------------------------------------------------------------------
    // STATUS OTOMATIS
    // ------------------------------------------------------------------

    /**
     * Menyesuaikan status jadwal dengan waktu sekarang: "Terjadwal" menjadi
     * "Berlangsung" saat jam mulai tiba, dan "Terjadwal"/"Berlangsung" menjadi
     * "Selesai" saat jam selesai terlewati. Perubahan disimpan ke CSV.
     *
     * <p>Kegagalan menulis file tidak dilempar (agar tidak mematikan thread
     * pemanggil); pesannya ditulis ke {@code System.err}.
     *
     * @return {@code true} bila ada status yang berubah (GUI perlu menyegarkan tampilan)
     */
    public synchronized boolean perbaruiStatusOtomatis() {
        LocalDateTime sekarang = LocalDateTime.now();
        boolean berubah = false;

        for (Jadwal j : daftarJadwal) {
            String status = j.getStatus();
            if (!Jadwal.STATUS_TERJADWAL.equals(status) && !Jadwal.STATUS_BERLANGSUNG.equals(status)) {
                continue;
            }
            LocalDateTime mulai = LocalDateTime.of(j.getTanggal(), j.getJamMulai());
            LocalDateTime selesai = LocalDateTime.of(j.getTanggal(), j.getJamSelesai());

            String statusBaru = status;
            if (!sekarang.isBefore(selesai)) {
                statusBaru = Jadwal.STATUS_SELESAI;
            } else if (!sekarang.isBefore(mulai)) {
                statusBaru = Jadwal.STATUS_BERLANGSUNG;
            }
            if (!statusBaru.equals(status)) {
                j.setStatus(statusBaru);
                berubah = true;
            }
        }

        if (berubah) {
            try {
                fileHandler.saveJadwal(daftarJadwal);
            } catch (UncheckedIOException e) {
                System.err.println("[JadwalManager] Status berubah tetapi gagal disimpan: " + e.getMessage());
            }
        }
        return berubah;
    }

    // ------------------------------------------------------------------
    // SEMESTER BARU
    // ------------------------------------------------------------------

    /**
     * Menerapkan semester baru: jadwal tetap digenerate ulang dan menggantikan
     * seluruh {@code daftarJadwal}.
     *
     * <p>Langkah (urutan internal dibuat agar data lama tidak rusak bila data baru
     * bermasalah):
     * <ol>
     *   <li>jadwal tetap baru digenerate lebih dulu dari {@code fileCsvBaru} (atau dari
     *       {@code data/jadwal_tetap.csv} bila {@code null}); bila hasilnya kosong,
     *       proses dibatalkan dan tidak ada file yang berubah;</li>
     *   <li>{@code data/jadwal.csv} lama disalin ke {@code data/arsip_jadwal_<timestamp>.csv};</li>
     *   <li>{@code fileCsvBaru} (bila tidak {@code null}) disalin ke {@code data/jadwal_tetap.csv};</li>
     *   <li>jadwal baru disimpan ke {@code data/jadwal.csv} dan menggantikan
     *       {@code daftarJadwal} di memori.</li>
     * </ol>
     *
     * <p><b>Perhatian:</b> seluruh jadwal lama, termasuk pengajuan insidental yang
     * masih berjalan, hanya tersimpan di arsip dan tidak dibawa ke semester baru.
     * ID jadwal baru melanjutkan nomor terakhir yang sudah dipakai.
     *
     * @param fileCsvBaru CSV jadwal tetap semester baru (format {@code jadwal_tetap.csv}),
     *                    atau {@code null} untuk memakai {@code data/jadwal_tetap.csv} yang ada
     * @param tglMulai    tanggal awal perkuliahan
     * @param tglSelesai  batas akhir tanggal jadwal
     * @param jumlahPekan jumlah pekan perkuliahan
     * @throws IOException              bila file tidak ada/tidak terbaca, tidak berisi jadwal
     *                                  tetap yang valid, atau gagal disalin/disimpan
     * @throws IllegalArgumentException bila tanggal atau jumlah pekan tidak valid
     */
    public synchronized void terapkanSemesterBaru(File fileCsvBaru, LocalDate tglMulai,
                                                  LocalDate tglSelesai, int jumlahPekan)
            throws IOException {
        if (fileCsvBaru != null && (!fileCsvBaru.isFile() || !fileCsvBaru.canRead())) {
            throw new IOException("File jadwal tetap baru tidak ditemukan atau tidak dapat dibaca: "
                    + fileCsvBaru.getPath());
        }

        List<Jadwal> jadwalBaru = (fileCsvBaru != null)
                ? fileHandler.generateJadwalTetap(fileCsvBaru, tglMulai, tglSelesai, jumlahPekan,
                        daftarRuangan, daftarUser)
                : fileHandler.generateJadwalTetap(tglMulai, tglSelesai, jumlahPekan,
                        daftarRuangan, daftarUser);
        if (jadwalBaru.isEmpty()) {
            throw new IOException("Tidak ada jadwal tetap yang valid untuk digenerate. "
                    + "Periksa isi file jadwal tetap dan rentang tanggal semester.");
        }

        fileHandler.arsipkanJadwal();
        if (fileCsvBaru != null) {
            fileHandler.gantiJadwalTetap(fileCsvBaru);
        }
        try {
            fileHandler.saveJadwal(jadwalBaru);
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }

        daftarJadwal.clear();
        daftarJadwal.addAll(jadwalBaru);
    }

    // ------------------------------------------------------------------
    // HELPER INTERNAL
    // ------------------------------------------------------------------

    private Jadwal cariById(String idJadwal) {
        if (idJadwal == null) {
            return null;
        }
        String id = idJadwal.trim();
        for (Jadwal j : daftarJadwal) {
            if (j.getIdJadwal().equalsIgnoreCase(id)) {
                return j;
            }
        }
        return null;
    }

    /** Jadwal aktif pertama yang beririsan dengan rentang waktu di ruangan dan tanggal tersebut. */
    private Jadwal cariJadwalBentrok(Ruangan ruangan, LocalDate tanggal,
                                     LocalTime mulai, LocalTime selesai) {
        for (Jadwal j : daftarJadwal) {
            if (Jadwal.STATUS_DITOLAK.equals(j.getStatus())
                    || Jadwal.STATUS_DIPINDAHKAN.equals(j.getStatus())) {
                continue;
            }
            if (!j.getRuangan().getKodeRuang().equals(ruangan.getKodeRuang())
                    || !j.getTanggal().equals(tanggal)) {
                continue;
            }
            if (mulai.isBefore(j.getJamSelesai()) && j.getJamMulai().isBefore(selesai)) {
                return j;
            }
        }
        return null;
    }

    /** Mengubah jadwal asal (bila ada dan masih aktif) menjadi "Dipindahkan". */
    private void tandaiJadwalAsalDipindahkan(String idJadwalAsal) {
        if (idJadwalAsal == null || "-".equals(idJadwalAsal)) {
            return;
        }
        Jadwal asal = cariById(idJadwalAsal);
        if (asal != null && (Jadwal.STATUS_TERJADWAL.equals(asal.getStatus())
                || Jadwal.STATUS_MENUNGGU.equals(asal.getStatus()))) {
            asal.setStatus(Jadwal.STATUS_DIPINDAHKAN);
        }
    }
}
