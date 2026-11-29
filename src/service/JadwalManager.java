package service;

import exception.JadwalBentrokException;
import exception.KapasitasException;
import model.Jadwal;
import model.JadwalInsidental;
import model.JadwalTetap;
import model.LabKomputer;
import model.Pengguna;
import model.RuangKelas;
import model.RuangRapat;
import model.Ruangan;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Pusat logika bisnis SiRuang: autentikasi, pengajuan dan persetujuan
 * peminjaman, pembatalan, pencarian, serta pembaruan status otomatis.
 *
 * <p>Selain itu kelas ini mengelola data master ruangan (CRUD), jadwal tetap per
 * program studi (CRUD dan impor CSV), serta penggantian password pengguna.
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
    private static final int MIN_PANJANG_PASSWORD = 6;
    private static final String PERAN_DOSEN = "DOSEN";

    private final FileHandler fileHandler;
    private final List<Ruangan> daftarRuangan;
    private final List<Pengguna> daftarUser;
    private final List<Jadwal> daftarJadwal;
    /** Template baris {@code jadwal_tetap.csv}; hari mingguan dibaca dari {@code getHari()}. */
    private final List<JadwalTetap> daftarTemplate;

    /**
     * Memuat ruangan, pengguna, template jadwal tetap, dan jadwal (jadwal tetap
     * digenerate bila {@code jadwal.csv} belum ada).
     */
    public JadwalManager(FileHandler fileHandler) {
        this.fileHandler = Objects.requireNonNull(fileHandler, "fileHandler tidak boleh null");
        this.daftarRuangan = new ArrayList<>(fileHandler.loadRuangan());
        this.daftarUser = new ArrayList<>(fileHandler.loadUsers());
        this.daftarTemplate = new ArrayList<>(
                fileHandler.loadJadwalTetap(daftarRuangan, daftarUser));
        this.daftarJadwal = new ArrayList<>(fileHandler.loadJadwal(daftarRuangan, daftarUser));
    }

    // ------------------------------------------------------------------
    // DATA DASAR
    // ------------------------------------------------------------------

    /** Salinan daftar seluruh ruangan. */
    public synchronized List<Ruangan> getDaftarRuangan() {
        return new ArrayList<>(daftarRuangan);
    }

    /** Salinan akun dosen yang dapat dipilih sebagai pengampu jadwal tetap. */
    public synchronized List<Pengguna> getDaftarDosen() {
        List<Pengguna> hasil = new ArrayList<>();
        for (Pengguna pengguna : daftarUser) {
            if (PERAN_DOSEN.equalsIgnoreCase(pengguna.getPeran())) {
                hasil.add(pengguna);
            }
        }
        return hasil;
    }

    /** Daftar prodi unik dari data pengguna dan template, dengan fallback prodi awal. */
    public synchronized List<String> getDaftarProdi() {
        List<String> hasil = new ArrayList<>();
        for (Pengguna pengguna : daftarUser) tambahProdiUnik(hasil, pengguna.getProdi());
        for (JadwalTetap template : daftarTemplate) tambahProdiUnik(hasil, template.getProdi());
        if (hasil.isEmpty()) hasil.add("Informatika");
        return hasil;
    }

    private void tambahProdiUnik(List<String> daftar, String prodi) {
        if (prodi == null || prodi.isBlank() || "-".equals(prodi.trim())) return;
        for (String ada : daftar) if (ada.equalsIgnoreCase(prodi.trim())) return;
        daftar.add(prodi.trim());
    }

    /** Salinan daftar seluruh jadwal (semua status). */
    public synchronized List<Jadwal> getDaftarJadwal() {
        return new ArrayList<>(daftarJadwal);
    }

    /**
     * Salinan template jadwal tetap (isi {@code jadwal_tetap.csv}).
     *
     * @param filterProdi nama prodi (tanpa membedakan huruf besar/kecil); {@code null},
     *                    kosong, atau "Semua" = seluruh prodi
     */
    public synchronized List<JadwalTetap> getDaftarTemplate(String filterProdi) {
        boolean semua = filterProdi == null || filterProdi.trim().isEmpty()
                || filterProdi.trim().equalsIgnoreCase("Semua");
        List<JadwalTetap> hasil = new ArrayList<>();
        for (JadwalTetap t : daftarTemplate) {
            if (semua || t.getProdi().equalsIgnoreCase(filterProdi.trim())) {
                hasil.add(t);
            }
        }
        return hasil;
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

    /**
     * Mengganti password pengguna dan menyimpannya (sebagai hash SHA-256) ke
     * {@code users.csv}.
     *
     * @throws IllegalArgumentException bila pengguna tidak terdaftar, password lama
     *                                  tidak sesuai, atau password baru kurang dari 6 karakter
     * @throws UncheckedIOException     bila file gagal ditulis (password dikembalikan seperti semula)
     */
    public synchronized void ubahPassword(Pengguna user, String passwordLama, String passwordBaru) {
        if (user == null) {
            throw new IllegalArgumentException("Pengguna tidak boleh kosong.");
        }
        Pengguna tersimpan = null;
        for (Pengguna p : daftarUser) {
            if (p.getIdPengguna().equalsIgnoreCase(user.getIdPengguna())) {
                tersimpan = p;
                break;
            }
        }
        if (tersimpan == null) {
            throw new IllegalArgumentException("Pengguna " + user.getIdPengguna() + " tidak terdaftar.");
        }
        if (!user.cekPassword(passwordLama)) {
            throw new IllegalArgumentException("Password lama tidak sesuai.");
        }
        if (passwordBaru == null || passwordBaru.length() < MIN_PANJANG_PASSWORD) {
            throw new IllegalArgumentException(
                    "Password baru minimal " + MIN_PANJANG_PASSWORD + " karakter.");
        }

        String hashLamaUser = user.getPassword();
        String hashLamaTersimpan = tersimpan.getPassword();
        String hashBaru = Pengguna.hashSha256(passwordBaru);
        user.setPasswordHash(hashBaru);
        tersimpan.setPasswordHash(hashBaru);
        try {
            fileHandler.saveUsers(daftarUser);
        } catch (UncheckedIOException e) {
            user.setPasswordHash(hashLamaUser);
            tersimpan.setPasswordHash(hashLamaTersimpan);
            throw e;
        }
    }

    /** Salinan daftar seluruh pengguna. */
    public synchronized List<Pengguna> getDaftarUser() {
        return new ArrayList<>(daftarUser);
    }

    /**
     * Menambah pengguna baru dan menyimpannya ke {@code users.csv}.
     *
     * @throws IllegalArgumentException bila data kosong, ID sudah terdaftar, atau nama kosong
     */
    public synchronized void tambahUser(Pengguna userBaru) {
        if (userBaru == null) {
            throw new IllegalArgumentException("Data pengguna tidak boleh kosong.");
        }
        String id = userBaru.getIdPengguna();
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengguna tidak boleh kosong.");
        }
        if (userBaru.getNama() == null || userBaru.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        for (Pengguna p : daftarUser) {
            if (p.getIdPengguna().equalsIgnoreCase(id.trim())) {
                throw new IllegalArgumentException("ID Pengguna " + id.trim() + " sudah digunakan.");
            }
        }

        userBaru.setIdPengguna(id.trim());
        userBaru.setNama(userBaru.getNama().trim());
        daftarUser.add(userBaru);
        try {
            fileHandler.saveUsers(daftarUser);
        } catch (UncheckedIOException e) {
            daftarUser.remove(userBaru);
            throw e;
        }
    }

    /**
     * Mengubah nama, program studi, dan (opsional) password pengguna, lalu menyimpannya ke {@code users.csv}.
     *
     * @param passwordBaruOpsional jika kosong/null, password lama dipertahankan
     * @throws IllegalArgumentException bila pengguna tidak ditemukan, nama kosong, atau password baru &lt; 6 karakter
     */
    public synchronized void editUser(String idPengguna, String namaBaru, String prodiBaru,
                                      String passwordBaruOpsional) {
        if (idPengguna == null || idPengguna.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengguna tidak valid.");
        }
        Pengguna target = null;
        for (Pengguna p : daftarUser) {
            if (p.getIdPengguna().equalsIgnoreCase(idPengguna.trim())) {
                target = p;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Pengguna dengan ID " + idPengguna + " tidak ditemukan.");
        }
        if (namaBaru == null || namaBaru.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }

        String hashBaru = null;
        if (passwordBaruOpsional != null && !passwordBaruOpsional.isEmpty()) {
            if (passwordBaruOpsional.length() < MIN_PANJANG_PASSWORD) {
                throw new IllegalArgumentException(
                        "Password baru minimal " + MIN_PANJANG_PASSWORD + " karakter.");
            }
            hashBaru = Pengguna.hashSha256(passwordBaruOpsional);
        }

        String namaLama = target.getNama();
        String prodiLama = target.getProdi();
        String hashLama = target.getPassword();

        target.setNama(namaBaru.trim());
        target.setProdi(prodiBaru);
        if (hashBaru != null) {
            target.setPasswordHash(hashBaru);
        }

        try {
            fileHandler.saveUsers(daftarUser);
        } catch (UncheckedIOException e) {
            target.setNama(namaLama);
            target.setProdi(prodiLama);
            target.setPasswordHash(hashLama);
            throw e;
        }
    }

    // ------------------------------------------------------------------
    // PENGAJUAN
    // ------------------------------------------------------------------

    /**
     * Memvalidasi dan menyimpan pengajuan peminjaman ruangan. Status awal
     * pengajuan mengikuti peran peminjam (dosen/admin langsung "Terjadwal",
     * mahasiswa "Menunggu Persetujuan").
     *
     * <p>Urutan validasi: jam, tanggal, kapasitas, durasi, jadwal asal (bila
     * memindahkan jadwal), lalu bentrok. Bila pengajuan dosen/admin langsung
     * "Terjadwal" dan merujuk {@code idJadwalAsal}, jadwal asal otomatis menjadi
     * "Dipindahkan".
     *
     * <p>Aturan pindah jadwal ({@code idJadwalAsal} bukan "-"): jadwal asal harus ada
     * dan berstatus "Terjadwal" atau "Menunggu Persetujuan"; selain ADMIN, peminjam
     * tidak boleh memindahkan jadwal kuliah tetap milik prodi lain; DOSEN hanya boleh
     * memindahkan jadwal miliknya sendiri.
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
        if (!ruangan.bolehDipinjam()) {
            throw new JadwalBentrokException("Peminjaman ruang " + ruangan.getKodeRuang()
                    + " tidak dapat diajukan melalui aplikasi karena memerlukan izin Satpam.");
        }
        if (!ruangan.bolehDigunakanPada(baru.getTanggal())) {
            throw new JadwalBentrokException("Ruang " + ruangan.getKodeRuang()
                    + " hanya dapat digunakan pada hari Rabu.");
        }
        if (baru.getJumlahPeserta() > ruangan.getKapasitas()) {
            throw new KapasitasException("Jumlah peserta (" + baru.getJumlahPeserta()
                    + ") melebihi kapasitas ruangan " + ruangan.getKodeRuang()
                    + " (" + ruangan.getKapasitas() + ").");
        }

        validasiDurasi(baru);
        validasiPindahJadwal(baru);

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

    private void validasiPindahJadwal(JadwalInsidental baru) throws JadwalBentrokException {
        String idAsal = baru.getIdJadwalAsal();
        if (idAsal == null || "-".equals(idAsal)) {
            return;
        }
        Jadwal asal = cariById(idAsal);
        if (asal == null) {
            throw new JadwalBentrokException("Jadwal asal dengan ID " + idAsal + " tidak ditemukan.");
        }
        if (!Jadwal.STATUS_TERJADWAL.equals(asal.getStatus())
                && !Jadwal.STATUS_MENUNGGU.equals(asal.getStatus())) {
            throw new JadwalBentrokException("Jadwal asal " + idAsal + " berstatus \""
                    + asal.getStatus() + "\" sehingga tidak dapat dipindahkan.");
        }

        Pengguna peminjam = baru.getPeminjam();
        if (asal instanceof JadwalTetap && !PERAN_ADMIN.equals(peminjam.getPeran())
                && !peminjam.getProdi().equalsIgnoreCase(((JadwalTetap) asal).getProdi())) {
            throw new JadwalBentrokException(
                    "Tidak dapat memindahkan jadwal kuliah milik program studi lain.");
        }
        if (PERAN_DOSEN.equals(peminjam.getPeran())
                && !asal.getPeminjam().getIdPengguna().equalsIgnoreCase(peminjam.getIdPengguna())) {
            throw new JadwalBentrokException(
                    "Dosen hanya dapat memindahkan jadwal kuliah atau peminjaman miliknya sendiri.");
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
            if (!r.bolehDipinjam()) {
                continue;
            }
            if (!r.bolehDigunakanPada(tanggal)) {
                continue;
            }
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
     * besar/kecil) dengan ID jadwal, kegiatan, semester/kelas jadwal tetap,
     * kode/nama ruangan, dan nama peminjam.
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
        boolean cocokInformasiSemesterKelas = j instanceof JadwalTetap tetap
                && tetap.getInfoTambahan().toLowerCase(Locale.ROOT).contains(kata);
        return cocokInformasiSemesterKelas
                || j.getIdJadwal().toLowerCase(Locale.ROOT).contains(kata)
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
            if (!j.getRuangan().bolehDipinjam()) {
                throw new IllegalStateException("Peminjaman ruang " + j.getRuangan().getKodeRuang()
                        + " tidak dapat disetujui melalui aplikasi karena memerlukan izin Satpam.");
            }
            if (!j.getRuangan().bolehDigunakanPada(j.getTanggal())) {
                throw new IllegalStateException("Ruang " + j.getRuangan().getKodeRuang()
                        + " hanya dapat digunakan pada hari Rabu.");
            }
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
        if (fileCsvBaru != null) {
            daftarTemplate.clear();
            daftarTemplate.addAll(fileHandler.loadJadwalTetap(daftarRuangan, daftarUser));
        }
    }

    // ------------------------------------------------------------------
    // DATA MASTER RUANGAN (CRUD)
    // ------------------------------------------------------------------

    /**
     * Menambah ruangan baru dan menyimpannya ke {@code ruangan.csv}.
     *
     * @throws IllegalArgumentException bila data kosong, kode ruang kosong atau sudah
     *                                  ada (tanpa membedakan huruf besar/kecil), atau kapasitas &lt;= 0
     */
    public synchronized void tambahRuangan(Ruangan ruanganBaru) {
        if (ruanganBaru == null) {
            throw new IllegalArgumentException("Data ruangan tidak boleh kosong.");
        }
        String kode = ruanganBaru.getKodeRuang();
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode ruang tidak boleh kosong.");
        }
        if (cariRuangan(kode) != null) {
            throw new IllegalArgumentException("Kode ruang " + kode.trim() + " sudah digunakan.");
        }
        if (ruanganBaru.getKapasitas() <= 0) {
            throw new IllegalArgumentException("Kapasitas ruangan harus lebih dari 0.");
        }

        ruanganBaru.setKodeRuang(kode.trim());
        daftarRuangan.add(ruanganBaru);
        try {
            fileHandler.saveRuangan(daftarRuangan);
        } catch (UncheckedIOException e) {
            daftarRuangan.remove(ruanganBaru);
            throw e;
        }
    }

    /**
     * Mengubah nama, kapasitas, dan atribut khusus ruangan, lalu menyimpannya.
     * Makna {@code atributKhususBaru} mengikuti jenis ruangan: "true"/"false" untuk
     * {@code adaProyektor} ({@link RuangKelas}), {@code spesifikasiPC}
     * ({@link LabKomputer}), atau {@code fasilitasRapat} ({@link RuangRapat}).
     *
     * @throws IllegalArgumentException bila ruangan tidak ditemukan, nama kosong,
     *                                  kapasitas &lt;= 0, atau atribut proyektor bukan true/false
     */
    public synchronized void editRuangan(String kodeRuang, String namaBaru, int kapasitasBaru,
                                         String atributKhususBaru) {
        Ruangan r = cariRuangan(kodeRuang);
        if (r == null) {
            throw new IllegalArgumentException("Ruangan dengan kode " + kodeRuang + " tidak ditemukan.");
        }
        if (namaBaru == null || namaBaru.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama ruangan tidak boleh kosong.");
        }
        if (kapasitasBaru <= 0) {
            throw new IllegalArgumentException("Kapasitas ruangan harus lebih dari 0.");
        }
        String atribut = (atributKhususBaru == null || atributKhususBaru.trim().isEmpty())
                ? "-" : atributKhususBaru.trim();

        String namaLama = r.getNamaRuang();
        int kapasitasLama = r.getKapasitas();
        String atributLama = atributSaatIni(r);
        terapkanEditRuangan(r, namaBaru.trim(), kapasitasBaru, atribut);
        try {
            fileHandler.saveRuangan(daftarRuangan);
        } catch (UncheckedIOException e) {
            terapkanEditRuangan(r, namaLama, kapasitasLama, atributLama);
            throw e;
        }
    }

    private String atributSaatIni(Ruangan r) {
        if (r instanceof RuangKelas) {
            return ((RuangKelas) r).getFasilitasKelas();
        }
        if (r instanceof LabKomputer) {
            return ((LabKomputer) r).getSpesifikasiPC();
        }
        if (r instanceof RuangRapat) {
            return ((RuangRapat) r).getFasilitasRapat();
        }
        return "-";
    }

    private void terapkanEditRuangan(Ruangan r, String nama, int kapasitas, String atribut) {
        r.setNamaRuang(nama);
        r.setKapasitas(kapasitas);
        if (r instanceof RuangKelas) {
            ((RuangKelas) r).setFasilitasKelas(atribut);
        } else if (r instanceof LabKomputer) {
            ((LabKomputer) r).setSpesifikasiPC(atribut);
        } else if (r instanceof RuangRapat) {
            ((RuangRapat) r).setFasilitasRapat(atribut);
        }
    }

    /**
     * Menghapus ruangan dan menyimpannya ke {@code ruangan.csv}.
     *
     * @throws IllegalArgumentException bila ruangan tidak ditemukan
     * @throws IllegalStateException    bila ruangan masih dipakai pada jadwal yang belum
     *                                  "Ditolak"/"Dipindahkan" atau masih tercantum pada template jadwal tetap
     */
    public synchronized void hapusRuangan(String kodeRuang) {
        Ruangan r = cariRuangan(kodeRuang);
        if (r == null) {
            throw new IllegalArgumentException("Ruangan dengan kode " + kodeRuang + " tidak ditemukan.");
        }
        String kode = r.getKodeRuang();

        int jumlahJadwal = 0;
        for (Jadwal j : daftarJadwal) {
            if (j.getRuangan().getKodeRuang().equals(kode)
                    && !Jadwal.STATUS_DITOLAK.equals(j.getStatus())
                    && !Jadwal.STATUS_DIPINDAHKAN.equals(j.getStatus())) {
                jumlahJadwal++;
            }
        }
        if (jumlahJadwal > 0) {
            throw new IllegalStateException("Ruangan " + kode + " masih dipakai pada "
                    + jumlahJadwal + " jadwal dan tidak dapat dihapus.");
        }
        int jumlahTemplate = 0;
        for (JadwalTetap t : daftarTemplate) {
            if (t.getRuangan().getKodeRuang().equals(kode)) {
                jumlahTemplate++;
            }
        }
        if (jumlahTemplate > 0) {
            throw new IllegalStateException("Ruangan " + kode + " masih tercantum pada "
                    + jumlahTemplate + " jadwal tetap (jadwal_tetap.csv) dan tidak dapat dihapus.");
        }

        int indeks = daftarRuangan.indexOf(r);
        daftarRuangan.remove(indeks);
        try {
            fileHandler.saveRuangan(daftarRuangan);
        } catch (UncheckedIOException e) {
            daftarRuangan.add(indeks, r);
            throw e;
        }
    }

    // ------------------------------------------------------------------
    // JADWAL TETAP PER PRODI (CRUD DAN IMPOR)
    // ------------------------------------------------------------------

    /**
     * Menambah satu template jadwal tetap (hari dibaca dari {@code templateBaru.getHari()};
     * gunakan {@link JadwalTetap#buatTemplate}) dan menyimpannya ke {@code jadwal_tetap.csv}.
     *
     * <p>Bila {@code terapkanKeSemesterAktif}, pertemuan mingguannya digenerate pada
     * {@code tglMulai} s.d. {@code tglSelesai} (maksimal {@code jumlahPekan}) dan
     * disimpan ke {@code jadwal.csv}. Seluruh validasi dilakukan sebelum ada yang
     * disimpan: bila salah satu tanggal bentrok dengan jadwal aktif lain di ruangan
     * yang sama, dilempar {@link JadwalBentrokException} dan tidak ada data yang berubah.
     *
     * @throws JadwalBentrokException   bila jam tidak valid, bentrok dengan template lain
     *                                  di ruangan yang sama, atau (saat diterapkan) bentrok dengan jadwal aktif
     * @throws IllegalArgumentException bila data template/rentang tanggal tidak valid atau ruangan tidak terdaftar
     */
    public synchronized void tambahJadwalTetap(JadwalTetap templateBaru, boolean terapkanKeSemesterAktif,
                                               LocalDate tglMulai, LocalDate tglSelesai, int jumlahPekan)
            throws JadwalBentrokException {
        if (templateBaru == null) {
            throw new IllegalArgumentException("Data jadwal tetap tidak boleh kosong.");
        }
        if (templateBaru.getProdi() == null || "-".equals(templateBaru.getProdi())) {
            throw new IllegalArgumentException("Program studi jadwal tetap harus diisi.");
        }
        if (templateBaru.getKegiatan() == null || templateBaru.getKegiatan().trim().isEmpty()) {
            throw new IllegalArgumentException("Mata kuliah tidak boleh kosong.");
        }
        if (templateBaru.getPeminjam() == null) {
            throw new IllegalArgumentException("Dosen pengampu tidak boleh kosong.");
        }
        Ruangan ruangan = templateBaru.getRuangan() == null
                ? null : cariRuangan(templateBaru.getRuangan().getKodeRuang());
        if (ruangan == null) {
            throw new IllegalArgumentException("Ruangan jadwal tetap tidak terdaftar.");
        }
        if (!ruangan.bolehDigunakanPada(templateBaru.getTanggal())) {
            throw new IllegalArgumentException("Ruang " + ruangan.getKodeRuang()
                    + " hanya dapat digunakan pada hari Rabu.");
        }
        if (!templateBaru.getJamSelesai().isAfter(templateBaru.getJamMulai())) {
            throw new JadwalBentrokException("Jam selesai harus setelah jam mulai.");
        }

        JadwalTetap tabrakan = cariTemplateBentrok(daftarTemplate, templateBaru);
        if (tabrakan != null) {
            throw new JadwalBentrokException("Jadwal tetap bentrok dengan "
                    + deskripsiTemplate(tabrakan) + ".");
        }

        List<Jadwal> pertemuan = new ArrayList<>();
        if (terapkanKeSemesterAktif) {
            pertemuan = fileHandler.generateDariTemplate(
                    Collections.singletonList(templateBaru), tglMulai, tglSelesai, jumlahPekan);
            for (Jadwal j : pertemuan) {
                Jadwal bentrok = cariJadwalBentrok(ruangan, j.getTanggal(),
                        j.getJamMulai(), j.getJamSelesai());
                if (bentrok != null) {
                    throw new JadwalBentrokException("Pertemuan pada " + j.getTanggal()
                            + " bentrok dengan kegiatan \"" + bentrok.getKegiatan() + "\" ("
                            + bentrok.getJamMulai() + " - " + bentrok.getJamSelesai()
                            + ", status: " + bentrok.getStatus() + ") di ruangan "
                            + ruangan.getKodeRuang() + ".");
                }
            }
        }

        templateBaru.setRuangan(ruangan);
        for (Jadwal j : pertemuan) {
            j.setRuangan(ruangan);
        }
        List<JadwalTetap> templateSebelum = new ArrayList<>(daftarTemplate);
        int jumlahJadwalSebelum = daftarJadwal.size();
        daftarTemplate.add(templateBaru);
        daftarJadwal.addAll(pertemuan);
        try {
            fileHandler.saveJadwalTetap(daftarTemplate);
            if (!pertemuan.isEmpty()) {
                fileHandler.saveJadwal(daftarJadwal);
            }
        } catch (UncheckedIOException e) {
            daftarTemplate.clear();
            daftarTemplate.addAll(templateSebelum);
            daftarJadwal.subList(jumlahJadwalSebelum, daftarJadwal.size()).clear();
            pulihkanFileJadwalTetap();
            throw e;
        }
    }

    /**
     * Menghapus satu template jadwal tetap dari daftar dan {@code jadwal_tetap.csv}.
     * Pertemuan yang sudah digenerate ke {@code jadwal.csv} tidak diubah (batalkan
     * lewat {@link #batalkanJadwal}).
     *
     * @throws IllegalArgumentException bila target kosong atau tidak ditemukan
     */
    public synchronized void hapusJadwalTetap(JadwalTetap target) {
        if (target == null) {
            throw new IllegalArgumentException("Jadwal tetap yang dihapus tidak boleh kosong.");
        }
        int indeks = -1;
        for (int i = 0; i < daftarTemplate.size(); i++) {
            JadwalTetap t = daftarTemplate.get(i);
            if (t == target || samaTemplate(t, target)) {
                indeks = i;
                break;
            }
        }
        if (indeks < 0) {
            throw new IllegalArgumentException("Jadwal tetap tidak ditemukan.");
        }
        JadwalTetap dihapus = daftarTemplate.remove(indeks);
        try {
            fileHandler.saveJadwalTetap(daftarTemplate);
        } catch (UncheckedIOException e) {
            daftarTemplate.add(indeks, dihapus);
            throw e;
        }
    }

    /**
     * Mengimpor jadwal tetap satu prodi dari file CSV. Format yang didukung: 10 kolom
     * (diawali PRODI) dan 9 kolom (tanpa PRODI, otomatis diisi {@code namaProdi}).
     *
     * <ul>
     *   <li>Baris rusak, baris milik prodi lain, dan baris yang bentrok (ruangan, hari,
     *       jam) dengan template lain atau baris sebelumnya dilewati dengan peringatan di
     *       {@code System.err}. Bila tidak ada satu pun baris yang dapat diimpor, dilempar
     *       {@link IOException} dan tidak ada data yang berubah.</li>
     *   <li>{@code timpaProdiIni}: template milik {@code namaProdi} dan jadwal TETAP milik
     *       {@code namaProdi} yang tanggalnya &gt;= hari ini dihapus lebih dulu. Prodi
     *       lain, {@link JadwalInsidental}, dan jadwal tetap yang sudah lewat tidak
     *       disentuh. Pada mode timpa, pertemuan baru hanya digenerate mulai hari ini.</li>
     *   <li>Pertemuan digenerate pada {@code tglMulai} s.d. {@code tglSelesai} (maksimal
     *       {@code jumlahPekan}); tanggal yang bentrok dengan jadwal aktif dilewati.</li>
     * </ul>
     *
     * @return jumlah baris template yang berhasil diimpor
     * @throws IOException              bila file tidak dapat dibaca, tidak ada baris yang dapat
     *                                  diimpor, atau penyimpanan gagal (data memori dikembalikan seperti semula)
     * @throws IllegalArgumentException bila nama prodi kosong atau rentang tanggal tidak valid
     */
    public synchronized int imporJadwalTetapProdi(File fileCsvProdi, String namaProdi,
                                                  boolean timpaProdiIni, LocalDate tglMulai,
                                                  LocalDate tglSelesai, int jumlahPekan)
            throws IOException {
        if (namaProdi == null || namaProdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama program studi tidak boleh kosong.");
        }
        String prodi = namaProdi.trim();
        if (tglMulai == null || tglSelesai == null) {
            throw new IllegalArgumentException("Tanggal mulai dan selesai tidak boleh kosong.");
        }
        if (tglSelesai.isBefore(tglMulai)) {
            throw new IllegalArgumentException("Tanggal selesai (" + tglSelesai
                    + ") tidak boleh sebelum tanggal mulai (" + tglMulai + ").");
        }
        if (jumlahPekan < 1) {
            throw new IllegalArgumentException("Jumlah pekan minimal 1.");
        }
        if (fileCsvProdi == null || !fileCsvProdi.isFile() || !fileCsvProdi.canRead()) {
            throw new IOException("File jadwal tetap prodi tidak ditemukan atau tidak dapat dibaca: "
                    + (fileCsvProdi == null ? "null" : fileCsvProdi.getPath()));
        }

        // Template yang tetap berlaku setelah (opsional) penimpaan.
        List<JadwalTetap> dasar = new ArrayList<>();
        for (JadwalTetap t : daftarTemplate) {
            if (!(timpaProdiIni && t.getProdi().equalsIgnoreCase(prodi))) {
                dasar.add(t);
            }
        }

        List<JadwalTetap> diterima = new ArrayList<>();
        for (JadwalTetap t : fileHandler.bacaJadwalTetapCsv(fileCsvProdi, prodi,
                daftarRuangan, daftarUser)) {
            if (!t.getProdi().equalsIgnoreCase(prodi)) {
                System.err.println("[JadwalManager] Baris impor dilewati (prodi " + t.getProdi()
                        + " bukan " + prodi + "): " + deskripsiTemplate(t));
                continue;
            }
            if (!t.getRuangan().bolehDigunakanPada(t.getTanggal())) {
                System.err.println("[JadwalManager] Baris impor dilewati (ruangan "
                        + t.getRuangan().getKodeRuang() + " hanya dapat digunakan pada hari Rabu): "
                        + deskripsiTemplate(t));
                continue;
            }
            JadwalTetap tabrakan = cariTemplateBentrok(dasar, t);
            if (tabrakan == null) {
                tabrakan = cariTemplateBentrok(diterima, t);
            }
            if (tabrakan != null) {
                System.err.println("[JadwalManager] Baris impor dilewati (bentrok dengan "
                        + deskripsiTemplate(tabrakan) + "): " + deskripsiTemplate(t));
                continue;
            }
            t.setProdi(prodi);
            diterima.add(t);
        }
        if (diterima.isEmpty()) {
            throw new IOException("Tidak ada baris jadwal tetap yang dapat diimpor untuk prodi "
                    + prodi + " (baris tidak valid, milik prodi lain, atau bentrok).");
        }

        List<JadwalTetap> templateSebelum = new ArrayList<>(daftarTemplate);
        List<Jadwal> jadwalSebelum = new ArrayList<>(daftarJadwal);
        LocalDate hariIni = LocalDate.now();
        try {
            daftarTemplate.clear();
            daftarTemplate.addAll(dasar);
            daftarTemplate.addAll(diterima);

            if (timpaProdiIni) {
                daftarJadwal.removeIf(j -> j instanceof JadwalTetap
                        && ((JadwalTetap) j).getProdi().equalsIgnoreCase(prodi)
                        && !j.getTanggal().isBefore(hariIni));
            }
            for (Jadwal j : fileHandler.generateDariTemplate(diterima, tglMulai, tglSelesai,
                    jumlahPekan)) {
                if (timpaProdiIni && j.getTanggal().isBefore(hariIni)) {
                    continue;
                }
                if (cariJadwalBentrok(j.getRuangan(), j.getTanggal(),
                        j.getJamMulai(), j.getJamSelesai()) != null) {
                    continue;
                }
                daftarJadwal.add(j);
            }
            fileHandler.saveJadwalTetap(daftarTemplate);
            fileHandler.saveJadwal(daftarJadwal);
        } catch (UncheckedIOException e) {
            daftarTemplate.clear();
            daftarTemplate.addAll(templateSebelum);
            daftarJadwal.clear();
            daftarJadwal.addAll(jadwalSebelum);
            pulihkanFileJadwalTetap();
            throw e.getCause();
        }
        return diterima.size();
    }

    /** Upaya terbaik menyamakan {@code jadwal_tetap.csv} dengan memori setelah penyimpanan gagal. */
    private void pulihkanFileJadwalTetap() {
        try {
            fileHandler.saveJadwalTetap(daftarTemplate);
        } catch (UncheckedIOException e) {
            System.err.println("[JadwalManager] jadwal_tetap.csv gagal dipulihkan: " + e.getMessage());
        }
    }

    /** Template pertama pada {@code daftar} yang ruangan, hari, dan jamnya beririsan dengan {@code t}. */
    private JadwalTetap cariTemplateBentrok(List<JadwalTetap> daftar, JadwalTetap t) {
        for (JadwalTetap lain : daftar) {
            if (lain != t
                    && lain.getRuangan().getKodeRuang().equals(t.getRuangan().getKodeRuang())
                    && lain.getHari() == t.getHari()
                    && t.getJamMulai().isBefore(lain.getJamSelesai())
                    && lain.getJamMulai().isBefore(t.getJamSelesai())) {
                return lain;
            }
        }
        return null;
    }

    private boolean samaTemplate(JadwalTetap a, JadwalTetap b) {
        return a.getProdi().equalsIgnoreCase(b.getProdi())
                && a.getHari() == b.getHari()
                && a.getJamMulai().equals(b.getJamMulai())
                && a.getJamSelesai().equals(b.getJamSelesai())
                && a.getRuangan().getKodeRuang().equals(b.getRuangan().getKodeRuang())
                && a.getPeminjam().getIdPengguna().equals(b.getPeminjam().getIdPengguna())
                && a.getKegiatan().equals(b.getKegiatan())
                && a.getSemester() == b.getSemester()
                && a.getKelas().equals(b.getKelas());
    }

    private String deskripsiTemplate(JadwalTetap t) {
        return "\"" + t.getKegiatan() + "\" kelas " + t.getKelas() + " (" + t.getProdi() + ", "
                + t.getHari() + " " + t.getJamMulai() + "-" + t.getJamSelesai() + ", "
                + t.getRuangan().getKodeRuang() + ")";
    }

    // ------------------------------------------------------------------
    // HELPER INTERNAL
    // ------------------------------------------------------------------

    private Ruangan cariRuangan(String kodeRuang) {
        if (kodeRuang == null) {
            return null;
        }
        String kode = kodeRuang.trim();
        for (Ruangan r : daftarRuangan) {
            if (r.getKodeRuang().equalsIgnoreCase(kode)) {
                return r;
            }
        }
        return null;
    }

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
