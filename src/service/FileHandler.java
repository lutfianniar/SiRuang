package service;

import model.Admin;
import model.Dosen;
import model.Jadwal;
import model.JadwalInsidental;
import model.JadwalTetap;
import model.LabKomputer;
import model.Mahasiswa;
import model.Pengguna;
import model.RuangKelas;
import model.RuangRapat;
import model.Ruangan;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Penyimpanan data berbasis file CSV (pemisah titik koma) menggunakan Java IO.
 *
 * <p>Semua file berada di folder {@code data/} relatif terhadap root proyek.
 * Folder dibuat otomatis bila belum ada. Berkas:
 * <ul>
 *   <li>{@code ruangan.csv}      : JENIS;KODE;NAMA;KAPASITAS;ATRIBUT_KHUSUS</li>
 *   <li>{@code users.csv}        : ID;NAMA;PASSWORD;PERAN;PRODI (PASSWORD = hash SHA-256 hex)</li>
 *   <li>{@code jadwal_tetap.csv} : PRODI;HARI;JAM_MULAI;JAM_SELESAI;KODE_RUANG;ID_DOSEN;MATA_KULIAH;SEMESTER;KELAS;IS_PRAKTIKUM
 *       (format lama 9 kolom tanpa PRODI tetap terbaca)</li>
 *   <li>{@code jadwal.csv}       : hasil generate jadwal tetap + pengajuan insidental
 *       (kolom ke-17 PRODI; file lama 16 kolom tetap terbaca)</li>
 * </ul>
 *
 * <p>Semua kolom teks yang ditulis melewati {@link #sanitizeCsv(String)} agar
 * titik koma dan baris baru tidak merusak struktur CSV.
 *
 * <p>Baris yang rusak tidak menghentikan pemuatan: baris itu dilewati dan
 * peringatannya ditulis ke {@code System.err}.
 */
public class FileHandler {

    public static final String DELIMITER = ";";
    public static final String FOLDER_DATA = "data";

    /** Hari pertama perkuliahan semester ganjil (Selasa). */
    public static final LocalDate TANGGAL_MULAI_SEMESTER = LocalDate.of(2026, 8, 18);
    /** Batas akhir tanggal jadwal yang digenerate. */
    public static final LocalDate TANGGAL_BATAS_SEMESTER = LocalDate.of(2026, 12, 31);
    public static final int JUMLAH_PEKAN = 16;

    /** Prodi untuk baris jadwal tetap/jadwal lama yang belum memiliki kolom PRODI. */
    public static final String PRODI_DEFAULT = "Informatika";

    private static final DateTimeFormatter FORMAT_STEMPEL_ARSIP =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private static final String HEADER_RUANGAN =
            "JENIS;KODE;NAMA;KAPASITAS;ATRIBUT_KHUSUS";
    private static final String HEADER_USERS =
            "ID;NAMA;PASSWORD;PERAN;PRODI";
    private static final String HEADER_JADWAL_TETAP =
            "PRODI;HARI;JAM_MULAI;JAM_SELESAI;KODE_RUANG;ID_DOSEN;MATA_KULIAH;SEMESTER;KELAS;IS_PRAKTIKUM";
    private static final String HEADER_JADWAL =
            "ID_JADWAL;JENIS;KODE_RUANG;ID_PEMINJAM;KEGIATAN;TANGGAL;JAM_MULAI;JAM_SELESAI;"
            + "JUMLAH_PESERTA;STATUS;CATATAN_ADMIN;ID_JADWAL_ASAL;SEMESTER;KELAS;IS_PRAKTIKUM;KEPERLUAN;PRODI";

    private final File folderData;
    private final File fileRuangan;
    private final File fileUsers;
    private final File fileJadwalTetap;
    private final File fileJadwal;

    /** Memakai folder {@code data/} di root proyek. */
    public FileHandler() {
        this(FOLDER_DATA);
    }

    /** Memakai folder lain (terutama untuk pengujian). Folder dibuat bila belum ada. */
    public FileHandler(String pathFolderData) {
        this.folderData = new File(pathFolderData);
        if (!folderData.exists() && !folderData.mkdirs()) {
            System.err.println("[FileHandler] Gagal membuat folder: " + folderData.getPath());
        }
        this.fileRuangan = new File(folderData, "ruangan.csv");
        this.fileUsers = new File(folderData, "users.csv");
        this.fileJadwalTetap = new File(folderData, "jadwal_tetap.csv");
        this.fileJadwal = new File(folderData, "jadwal.csv");
    }

    // ------------------------------------------------------------------
    // RUANGAN
    // ------------------------------------------------------------------

    /** Membaca seluruh ruangan dari {@code ruangan.csv}. */
    public List<Ruangan> loadRuangan() {
        List<Ruangan> hasil = new ArrayList<>();
        for (String[] f : bacaCsv(fileRuangan, HEADER_RUANGAN)) {
            try {
                if (f.length < 5) {
                    throw new IllegalArgumentException("kolom kurang dari 5");
                }
                String jenis = f[0].toUpperCase(Locale.ROOT);
                String kode = f[1];
                String nama = f[2];
                int kapasitas = Integer.parseInt(f[3]);
                String atribut = f[4];

                switch (jenis) {
                    case "KELAS":
                        String fasilitasKelas = "true".equalsIgnoreCase(atribut) ? "Interactive Flat Panel (IFP)"
                                : ("false".equalsIgnoreCase(atribut) ? "-" : atribut);
                        hasil.add(new RuangKelas(kode, nama, kapasitas, fasilitasKelas));
                        break;
                    case "LAB":
                        hasil.add(new LabKomputer(kode, nama, kapasitas, atribut));
                        break;
                    case "RAPAT":
                        hasil.add(new RuangRapat(kode, nama, kapasitas, atribut));
                        break;
                    default:
                        throw new IllegalArgumentException("jenis ruangan tidak dikenal: " + f[0]);
                }
            } catch (RuntimeException e) {
                peringatan(fileRuangan, f, e);
            }
        }
        return hasil;
    }

    /**
     * Menimpa {@code ruangan.csv} dengan seluruh isi daftar.
     *
     * @throws UncheckedIOException bila file tidak dapat ditulis
     */
    public void saveRuangan(List<Ruangan> daftarRuangan) {
        try (BufferedWriter tulis = bukaTulis(fileRuangan)) {
            tulis.write(HEADER_RUANGAN);
            tulis.newLine();
            for (Ruangan r : daftarRuangan) {
                String atribut;
                if (r instanceof RuangKelas) {
                    atribut = ((RuangKelas) r).getFasilitasKelas();
                } else if (r instanceof LabKomputer) {
                    atribut = ((LabKomputer) r).getSpesifikasiPC();
                } else if (r instanceof RuangRapat) {
                    atribut = ((RuangRapat) r).getFasilitasRapat();
                } else {
                    atribut = "-";
                }
                String[] kolom = {
                    sanitizeCsv(r.getJenisRuangan()),
                    sanitizeCsv(r.getKodeRuang()),
                    sanitizeCsv(r.getNamaRuang()),
                    String.valueOf(r.getKapasitas()),
                    sanitizeCsv(atribut)
                };
                tulis.write(String.join(DELIMITER, kolom));
                tulis.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menyimpan " + fileRuangan.getPath(), e);
        }
    }

    // ------------------------------------------------------------------
    // PENGGUNA
    // ------------------------------------------------------------------

    /**
     * Membaca seluruh akun pengguna dari {@code users.csv}.
     *
     * <p>Password yang panjangnya bukan 64 karakter dianggap masih teks biasa dan
     * dikonversi ke hash SHA-256 di memori; setelah itu {@link #saveUsers(List)}
     * dipanggil sehingga {@code users.csv} ter-upgrade otomatis. File lama tanpa
     * kolom PRODI juga ditulis ulang dalam format baru (prodi "-").
     */
    public List<Pengguna> loadUsers() {
        List<Pengguna> hasil = new ArrayList<>();
        boolean perluTulisUlang = false;
        for (String[] f : bacaCsv(fileUsers, HEADER_USERS)) {
            try {
                if (f.length < 4) {
                    throw new IllegalArgumentException("kolom kurang dari 4");
                }
                String id = f[0];
                String nama = f[1];
                String password = f[2];
                String peran = f[3].toUpperCase(Locale.ROOT);
                String prodi = f.length >= 5 ? f[4] : "-";

                if (f.length < 5) {
                    perluTulisUlang = true;
                }
                if (password.length() != Pengguna.PANJANG_HASH) {
                    password = Pengguna.hashSha256(password);
                    perluTulisUlang = true;
                }

                switch (peran) {
                    case "ADMIN":
                        hasil.add(new Admin(id, nama, password, prodi));
                        break;
                    case "DOSEN":
                        hasil.add(new Dosen(id, nama, password, prodi));
                        break;
                    case "MAHASISWA":
                        hasil.add(new Mahasiswa(id, nama, password, prodi));
                        break;
                    default:
                        throw new IllegalArgumentException("peran tidak dikenal: " + f[3]);
                }
            } catch (RuntimeException e) {
                peringatan(fileUsers, f, e);
            }
        }
        if (perluTulisUlang) {
            try {
                saveUsers(hasil);
            } catch (UncheckedIOException e) {
                System.err.println("[FileHandler] users.csv gagal di-upgrade ke hash: " + e.getMessage());
            }
        }
        return hasil;
    }

    /**
     * Menimpa {@code users.csv} dengan seluruh isi daftar (password ditulis sebagai hash).
     *
     * @throws UncheckedIOException bila file tidak dapat ditulis
     */
    public void saveUsers(List<Pengguna> daftarUser) {
        try (BufferedWriter tulis = bukaTulis(fileUsers)) {
            tulis.write(HEADER_USERS);
            tulis.newLine();
            for (Pengguna p : daftarUser) {
                String[] kolom = {
                    sanitizeCsv(p.getIdPengguna()),
                    sanitizeCsv(p.getNama()),
                    sanitizeCsv(p.getPassword()),
                    sanitizeCsv(p.getPeran()),
                    sanitizeCsv(p.getProdi())
                };
                tulis.write(String.join(DELIMITER, kolom));
                tulis.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menyimpan " + fileUsers.getPath(), e);
        }
    }

    // ------------------------------------------------------------------
    // JADWAL
    // ------------------------------------------------------------------

    /**
     * Membaca {@code jadwal.csv}. Bila file belum ada atau belum berisi data,
     * jadwal tetap dari {@code jadwal_tetap.csv} digenerate untuk 16 pekan
     * mulai 2026-08-18 (maksimal sampai 2026-12-31) dengan status "Terjadwal",
     * lalu disimpan ke {@code jadwal.csv}.
     */
    public List<Jadwal> loadJadwal(List<Ruangan> daftarRuangan, List<Pengguna> daftarUser) {
        List<String[]> baris = fileJadwal.exists()
                ? bacaCsv(fileJadwal, HEADER_JADWAL)
                : new ArrayList<String[]>();

        if (baris.isEmpty()) {
            List<Jadwal> hasilGenerate = generateJadwalTetap(TANGGAL_MULAI_SEMESTER,
                    TANGGAL_BATAS_SEMESTER, JUMLAH_PEKAN, daftarRuangan, daftarUser);
            saveJadwal(hasilGenerate);
            return hasilGenerate;
        }

        Map<String, Ruangan> petaRuangan = petaRuangan(daftarRuangan);
        Map<String, Pengguna> petaUser = petaUser(daftarUser);
        List<Jadwal> hasil = new ArrayList<>();

        for (String[] f : baris) {
            try {
                if (f.length < 16) {
                    throw new IllegalArgumentException("kolom kurang dari 16");
                }
                String id = f[0];
                String jenis = f[1].toUpperCase(Locale.ROOT);
                Ruangan ruangan = petaRuangan.get(f[2]);
                Pengguna peminjam = petaUser.get(f[3]);
                if (ruangan == null) {
                    throw new IllegalArgumentException("ruangan tidak ditemukan: " + f[2]);
                }
                if (peminjam == null) {
                    throw new IllegalArgumentException("pengguna tidak ditemukan: " + f[3]);
                }
                String kegiatan = f[4];
                LocalDate tanggal = LocalDate.parse(f[5]);
                LocalTime jamMulai = parseJam(f[6]);
                LocalTime jamSelesai = parseJam(f[7]);
                int peserta = Integer.parseInt(f[8]);
                String status = f[9];
                String catatan = f[10];
                String idAsal = f[11];

                if (jenis.equals("TETAP")) {
                    int semester = Integer.parseInt(f[12]);
                    String kelas = f[13];
                    boolean praktikum = Boolean.parseBoolean(f[14]);
                    String prodi = f.length >= 17 ? f[16] : PRODI_DEFAULT;
                    hasil.add(new JadwalTetap(id, ruangan, peminjam, kegiatan, tanggal,
                            jamMulai, jamSelesai, peserta, status, catatan, idAsal,
                            semester, kelas, praktikum, prodi));
                } else if (jenis.equals("INSIDENTAL")) {
                    hasil.add(new JadwalInsidental(id, ruangan, peminjam, kegiatan, tanggal,
                            jamMulai, jamSelesai, peserta, status, catatan, idAsal, f[15]));
                } else {
                    throw new IllegalArgumentException("jenis jadwal tidak dikenal: " + f[1]);
                }
            } catch (RuntimeException e) {
                peringatan(fileJadwal, f, e);
            }
        }
        return hasil;
    }

    /**
     * Menimpa {@code jadwal.csv} dengan seluruh isi daftar.
     *
     * @throws UncheckedIOException bila file tidak dapat ditulis, agar kegagalan
     *                              simpan tidak lolos tanpa diketahui
     */
    public void saveJadwal(List<Jadwal> daftarJadwal) {
        try (BufferedWriter tulis = bukaTulis(fileJadwal)) {
            tulis.write(HEADER_JADWAL);
            tulis.newLine();

            for (Jadwal j : daftarJadwal) {
                String semester = "0";
                String kelas = "-";
                String praktikum = "false";
                String keperluan = "-";
                String prodi = "-";

                if (j instanceof JadwalTetap) {
                    JadwalTetap t = (JadwalTetap) j;
                    semester = String.valueOf(t.getSemester());
                    kelas = bersihkan(t.getKelas());
                    praktikum = String.valueOf(t.isPraktikum());
                    prodi = bersihkan(t.getProdi());
                } else if (j instanceof JadwalInsidental) {
                    keperluan = bersihkan(((JadwalInsidental) j).getKeperluan());
                }

                String[] kolom = {
                    sanitizeCsv(j.getIdJadwal()),
                    sanitizeCsv(j.getJenisJadwal()),
                    sanitizeCsv(j.getRuangan().getKodeRuang()),
                    sanitizeCsv(j.getPeminjam().getIdPengguna()),
                    bersihkan(j.getKegiatan()),
                    j.getTanggal().toString(),
                    j.getJamMulai().toString(),
                    j.getJamSelesai().toString(),
                    String.valueOf(j.getJumlahPeserta()),
                    sanitizeCsv(j.getStatus()),
                    bersihkan(j.getCatatanAdmin()),
                    bersihkan(j.getIdJadwalAsal()),
                    semester,
                    kelas,
                    praktikum,
                    keperluan,
                    prodi
                };
                tulis.write(String.join(DELIMITER, kolom));
                tulis.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menyimpan " + fileJadwal.getPath(), e);
        }
    }

    // ------------------------------------------------------------------
    // ARSIP DAN PERGANTIAN SEMESTER
    // ------------------------------------------------------------------

    /**
     * Menyalin {@code data/jadwal.csv} ke {@code data/arsip_jadwal_<yyyyMMdd_HHmmss>.csv}.
     * Bila nama arsip sudah ada (dua arsip dalam detik yang sama), ditambahkan akhiran
     * {@code _1}, {@code _2}, dst.
     *
     * @return file arsip, atau {@code null} bila {@code jadwal.csv} belum ada
     * @throws IOException bila penyalinan gagal
     */
    public File arsipkanJadwal() throws IOException {
        if (!fileJadwal.isFile()) {
            return null;
        }
        String stempel = LocalDateTime.now().format(FORMAT_STEMPEL_ARSIP);
        File arsip = new File(folderData, "arsip_jadwal_" + stempel + ".csv");
        for (int i = 1; arsip.exists(); i++) {
            arsip = new File(folderData, "arsip_jadwal_" + stempel + "_" + i + ".csv");
        }
        salinFile(fileJadwal, arsip);
        return arsip;
    }

    /**
     * Mengganti isi {@code data/jadwal_tetap.csv} dengan isi {@code sumber}.
     * Bila {@code sumber} adalah file yang sama dengan {@code jadwal_tetap.csv}
     * tidak ada yang dilakukan (agar file tidak terpotong menjadi kosong).
     *
     * @throws IOException bila {@code sumber} tidak dapat dibaca atau penyalinan gagal
     */
    public void gantiJadwalTetap(File sumber) throws IOException {
        if (sumber == null || !sumber.isFile()) {
            throw new IOException("File jadwal tetap tidak ditemukan: "
                    + (sumber == null ? "null" : sumber.getPath()));
        }
        if (sumber.getCanonicalFile().equals(fileJadwalTetap.getCanonicalFile())) {
            return;
        }
        salinFile(sumber, fileJadwalTetap);
    }

    /** Menyalin isi file byte per byte; file tujuan ditimpa bila sudah ada. */
    private void salinFile(File sumber, File tujuan) throws IOException {
        try (FileInputStream masuk = new FileInputStream(sumber);
             FileOutputStream keluar = new FileOutputStream(tujuan)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = masuk.read(buffer)) != -1) {
                keluar.write(buffer, 0, n);
            }
        }
    }

    // ------------------------------------------------------------------
    // GENERATE JADWAL TETAP
    // ------------------------------------------------------------------

    /** Satu kemunculan mingguan sebuah template pada tanggal tertentu. */
    private static class Kemunculan {
        final LocalDate tanggal;
        final JadwalTetap template;

        Kemunculan(LocalDate tanggal, JadwalTetap template) {
            this.tanggal = tanggal;
            this.template = template;
        }
    }

    /**
     * Membaca {@code data/jadwal_tetap.csv} menjadi daftar template (satu objek
     * {@link JadwalTetap} per baris). Baris tanpa kolom PRODI (format lama 9 kolom)
     * diberi prodi {@link #PRODI_DEFAULT}. Baris rusak dilewati dengan peringatan.
     */
    public List<JadwalTetap> loadJadwalTetap(List<Ruangan> daftarRuangan, List<Pengguna> daftarUser) {
        return bacaJadwalTetapCsv(fileJadwalTetap, PRODI_DEFAULT, daftarRuangan, daftarUser);
    }

    /**
     * Membaca file CSV jadwal tetap menjadi daftar template. Mendukung dua format:
     * 10 kolom (diawali PRODI) dan 9 kolom (tanpa PRODI; diisi {@code prodiDefault}).
     * Kolom PRODI yang kosong atau "-" juga diisi {@code prodiDefault}. Baris yang
     * rusak (kolom salah, hari/jam tidak valid, ruangan atau pengguna tidak ada)
     * dilewati dengan peringatan di {@code System.err}. Hari template disimpan pada
     * tanggal acuan, lihat {@link JadwalTetap#buatTemplate}.
     */
    public List<JadwalTetap> bacaJadwalTetapCsv(File sumberCsv, String prodiDefault,
                                                List<Ruangan> daftarRuangan,
                                                List<Pengguna> daftarUser) {
        Map<String, Ruangan> petaRuangan = petaRuangan(daftarRuangan);
        Map<String, Pengguna> petaUser = petaUser(daftarUser);
        List<JadwalTetap> hasil = new ArrayList<>();

        for (String[] f : bacaCsv(sumberCsv, HEADER_JADWAL_TETAP)) {
            try {
                if (f[0].equalsIgnoreCase("HARI")) {
                    continue; // header format 9 kolom
                }
                if (f.length < 9) {
                    throw new IllegalArgumentException("kolom kurang dari 9");
                }
                int o = 0; // offset kolom: 1 bila baris memuat PRODI
                String prodi = prodiDefault;
                if (f.length >= 10) {
                    o = 1;
                    if (!f[0].isEmpty() && !f[0].equals("-")) {
                        prodi = f[0];
                    }
                }
                DayOfWeek hari = parseHari(f[o]);
                LocalTime jamMulai = parseJam(f[o + 1]);
                LocalTime jamSelesai = parseJam(f[o + 2]);
                if (!jamSelesai.isAfter(jamMulai)) {
                    throw new IllegalArgumentException("jam selesai tidak setelah jam mulai");
                }
                Ruangan ruangan = petaRuangan.get(f[o + 3]);
                if (ruangan == null) {
                    throw new IllegalArgumentException("ruangan tidak ditemukan: " + f[o + 3]);
                }
                Pengguna dosen = petaUser.get(f[o + 4]);
                if (dosen == null) {
                    throw new IllegalArgumentException("pengguna tidak ditemukan: " + f[o + 4]);
                }
                int semester = Integer.parseInt(f[o + 6]);
                boolean praktikum = Boolean.parseBoolean(f[o + 8]);
                hasil.add(JadwalTetap.buatTemplate(ruangan, dosen, f[o + 5], hari, jamMulai,
                        jamSelesai, semester, f[o + 7], praktikum, prodi));
            } catch (RuntimeException e) {
                peringatan(sumberCsv, f, e);
            }
        }
        return hasil;
    }

    /**
     * Menimpa {@code jadwal_tetap.csv} dengan seluruh template pada daftar
     * (format 10 kolom diawali PRODI).
     *
     * @throws UncheckedIOException bila file tidak dapat ditulis
     */
    public void saveJadwalTetap(List<JadwalTetap> daftarTemplate) {
        try (BufferedWriter tulis = bukaTulis(fileJadwalTetap)) {
            tulis.write(HEADER_JADWAL_TETAP);
            tulis.newLine();
            for (JadwalTetap t : daftarTemplate) {
                String[] kolom = {
                    sanitizeCsv(t.getProdi()),
                    namaHari(t.getHari()),
                    t.getJamMulai().toString(),
                    t.getJamSelesai().toString(),
                    sanitizeCsv(t.getRuangan().getKodeRuang()),
                    sanitizeCsv(t.getPeminjam().getIdPengguna()),
                    sanitizeCsv(t.getKegiatan()),
                    String.valueOf(t.getSemester()),
                    sanitizeCsv(t.getKelas()),
                    String.valueOf(t.isPraktikum())
                };
                tulis.write(String.join(DELIMITER, kolom));
                tulis.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menyimpan " + fileJadwalTetap.getPath(), e);
        }
    }

    /**
     * Men-generate jadwal tetap dari {@code data/jadwal_tetap.csv}: setiap baris
     * diulang mingguan sebanyak {@code jumlahPekan} pekan mulai {@code tglMulai},
     * berhenti lebih awal bila melewati {@code tglSelesai}. Tanggal tiap hari dicari
     * dengan {@code TemporalAdjusters.nextOrSame(...)} dari awal setiap pekan, dan
     * status setiap jadwal adalah "Terjadwal".
     *
     * <p>Method ini hanya membangun daftar di memori (tidak menulis {@code jadwal.csv})
     * sehingga dapat dipanggil ulang kapan saja. Memanggilnya menambah {@code counter}
     * ID jadwal. Baris CSV yang rusak dilewati dengan peringatan di {@code System.err}.
     *
     * @return daftar jadwal tetap terurut kronologis; kosong bila CSV kosong/tidak ada
     * @throws IllegalArgumentException bila parameter tanggal null, {@code tglSelesai}
     *                                  sebelum {@code tglMulai}, atau {@code jumlahPekan} &lt; 1
     */
    public List<Jadwal> generateJadwalTetap(LocalDate tglMulai, LocalDate tglSelesai, int jumlahPekan,
                                            List<Ruangan> daftarRuangan, List<Pengguna> daftarUser) {
        return generateJadwalTetap(fileJadwalTetap, tglMulai, tglSelesai, jumlahPekan,
                daftarRuangan, daftarUser);
    }

    /**
     * Sama seperti {@link #generateJadwalTetap(LocalDate, LocalDate, int, List, List)}
     * tetapi membaca baris jadwal tetap dari {@code sumberCsv}, tanpa mengubah
     * {@code data/jadwal_tetap.csv}. Dipakai untuk memvalidasi CSV semester baru
     * sebelum menggantikan file yang sedang berlaku.
     */
    public List<Jadwal> generateJadwalTetap(File sumberCsv, LocalDate tglMulai, LocalDate tglSelesai,
                                            int jumlahPekan, List<Ruangan> daftarRuangan,
                                            List<Pengguna> daftarUser) {
        validasiRentang(tglMulai, tglSelesai, jumlahPekan);
        List<JadwalTetap> templates = bacaJadwalTetapCsv(sumberCsv, PRODI_DEFAULT,
                daftarRuangan, daftarUser);
        if (templates.isEmpty()) {
            System.err.println("[FileHandler] " + sumberCsv.getPath()
                    + " kosong atau tidak ditemukan; tidak ada jadwal tetap yang digenerate.");
            return new ArrayList<>();
        }
        return generateDariTemplate(templates, tglMulai, tglSelesai, jumlahPekan);
    }

    /**
     * Men-generate pertemuan mingguan dari daftar template (aturan sama seperti
     * {@link #generateJadwalTetap(LocalDate, LocalDate, int, List, List)}). Tidak
     * membaca atau menulis file apa pun.
     *
     * @return jadwal "Terjadwal" terurut kronologis, membawa prodi dari template
     * @throws IllegalArgumentException bila tanggal null, rentang terbalik, atau jumlahPekan &lt; 1
     */
    public List<Jadwal> generateDariTemplate(List<JadwalTetap> templates, LocalDate tglMulai,
                                             LocalDate tglSelesai, int jumlahPekan) {
        validasiRentang(tglMulai, tglSelesai, jumlahPekan);

        List<Kemunculan> semua = new ArrayList<>();
        for (JadwalTetap t : templates) {
            if (t.getRuangan() == null
                    || !t.getRuangan().bolehDigunakanPada(t.getTanggal())) {
                continue;
            }
            for (int pekan = 0; pekan < jumlahPekan; pekan++) {
                LocalDate tanggal = tglMulai
                        .plusWeeks(pekan)
                        .with(TemporalAdjusters.nextOrSame(t.getHari()));
                if (tanggal.isAfter(tglSelesai)) {
                    break;
                }
                semua.add(new Kemunculan(tanggal, t));
            }
        }

        // Urutkan kronologis supaya ID jadwal (JDW-001, ...) naik mengikuti tanggal.
        semua.sort(Comparator
                .comparing((Kemunculan k) -> k.tanggal)
                .thenComparing(k -> k.template.getJamMulai())
                .thenComparing(k -> k.template.getRuangan().getKodeRuang()));

        List<Jadwal> hasil = new ArrayList<>();
        for (Kemunculan k : semua) {
            JadwalTetap t = k.template;
            String kegiatan = (t.isPraktikum() && !t.getKegiatan().contains("(Praktikum)"))
                    ? t.getKegiatan() + " (Praktikum)"
                    : t.getKegiatan();
            JadwalTetap jadwal = new JadwalTetap(t.getRuangan(), t.getPeminjam(), kegiatan,
                    k.tanggal, t.getJamMulai(), t.getJamSelesai(), 0, t.getSemester(),
                    t.getKelas(), t.isPraktikum(), t.getProdi());
            jadwal.setStatus(Jadwal.STATUS_TERJADWAL);
            hasil.add(jadwal);
        }
        return hasil;
    }

    private void validasiRentang(LocalDate tglMulai, LocalDate tglSelesai, int jumlahPekan) {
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
    }

    // ------------------------------------------------------------------
    // HELPER
    // ------------------------------------------------------------------

    private Map<String, Ruangan> petaRuangan(List<Ruangan> daftar) {
        Map<String, Ruangan> peta = new HashMap<>();
        for (Ruangan r : daftar) {
            peta.put(r.getKodeRuang(), r);
        }
        return peta;
    }

    private Map<String, Pengguna> petaUser(List<Pengguna> daftar) {
        Map<String, Pengguna> peta = new HashMap<>();
        for (Pengguna p : daftar) {
            peta.put(p.getIdPengguna(), p);
        }
        return peta;
    }

    /**
     * Membaca file CSV menjadi daftar baris (kolom sudah di-trim). Baris kosong,
     * baris komentar berawalan '#', dan baris header dilewati. File yang tidak
     * ada menghasilkan daftar kosong.
     */
    private List<String[]> bacaCsv(File file, String header) {
        List<String[]> hasil = new ArrayList<>();
        if (!file.exists()) {
            System.err.println("[FileHandler] File tidak ditemukan: " + file.getPath());
            return hasil;
        }
        String kolomPertamaHeader = header.split(DELIMITER)[0];

        try (BufferedReader baca = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String baris;
            boolean barisPertama = true;
            while ((baris = baca.readLine()) != null) {
                if (barisPertama) {
                    barisPertama = false;
                    if (baris.startsWith("﻿")) { // BOM dari Excel/Notepad
                        baris = baris.substring(1);
                    }
                }
                String bersih = baris.trim();
                if (bersih.isEmpty() || bersih.startsWith("#")) {
                    continue;
                }
                String[] kolom = baris.split(DELIMITER, -1);
                for (int i = 0; i < kolom.length; i++) {
                    kolom[i] = kolom[i].trim();
                }
                if (kolom[0].equalsIgnoreCase(kolomPertamaHeader)) {
                    continue;
                }
                hasil.add(kolom);
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] Gagal membaca " + file.getPath() + ": " + e.getMessage());
        }
        return hasil;
    }

    private BufferedWriter bukaTulis(File file) throws IOException {
        File induk = file.getAbsoluteFile().getParentFile();
        if (induk != null && !induk.exists() && !induk.mkdirs()) {
            throw new IOException("Tidak dapat membuat folder " + induk.getPath());
        }
        return new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8));
    }

    /**
     * Membuat teks aman untuk CSV: titik koma diganti koma, serta {@code \r} dan
     * {@code \n} diganti spasi. {@code null} menjadi teks kosong.
     */
    private String sanitizeCsv(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace(DELIMITER, ",").replace("\r", " ").replace("\n", " ");
    }

    /** {@link #sanitizeCsv(String)} ditambah trim; hasil kosong menjadi "-". */
    private String bersihkan(String teks) {
        String bersih = sanitizeCsv(teks).trim();
        return bersih.isEmpty() ? "-" : bersih;
    }

    private String namaHari(DayOfWeek hari) {
        switch (hari) {
            case MONDAY:
                return "Senin";
            case TUESDAY:
                return "Selasa";
            case WEDNESDAY:
                return "Rabu";
            case THURSDAY:
                return "Kamis";
            case FRIDAY:
                return "Jumat";
            case SATURDAY:
                return "Sabtu";
            default:
                return "Minggu";
        }
    }

    private DayOfWeek parseHari(String teks) {
        String kunci = teks.toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
        switch (kunci) {
            case "SENIN":
            case "MONDAY":
                return DayOfWeek.MONDAY;
            case "SELASA":
            case "TUESDAY":
                return DayOfWeek.TUESDAY;
            case "RABU":
            case "WEDNESDAY":
                return DayOfWeek.WEDNESDAY;
            case "KAMIS":
            case "THURSDAY":
                return DayOfWeek.THURSDAY;
            case "JUMAT":
            case "FRIDAY":
                return DayOfWeek.FRIDAY;
            case "SABTU":
            case "SATURDAY":
                return DayOfWeek.SATURDAY;
            case "MINGGU":
            case "SUNDAY":
                return DayOfWeek.SUNDAY;
            default:
                throw new IllegalArgumentException("hari tidak dikenal: " + teks);
        }
    }

    /** Menerima "08:00", "8:00", atau "08.00". */
    private LocalTime parseJam(String teks) {
        String[] bagian = teks.trim().replace('.', ':').split(":");
        if (bagian.length != 2) {
            throw new IllegalArgumentException("format jam tidak valid: " + teks);
        }
        return LocalTime.of(Integer.parseInt(bagian[0].trim()), Integer.parseInt(bagian[1].trim()));
    }

    private void peringatan(File file, String[] baris, RuntimeException e) {
        System.err.println("[FileHandler] Baris dilewati di " + file.getName() + " ("
                + e.getMessage() + "): " + String.join(DELIMITER, baris));
    }
}
