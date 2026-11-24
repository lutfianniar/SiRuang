package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Abstraksi pengguna aplikasi. Peran (dosen, mahasiswa, admin) menentukan
 * batas durasi peminjaman dan status awal sebuah pengajuan. Program studi
 * ({@code prodi}) menentukan jadwal kuliah tetap mana yang boleh dipindahkan.
 *
 * <p>Password tidak pernah disimpan sebagai teks biasa: atribut {@code password}
 * berisi hash SHA-256 dalam heksadesimal (64 karakter).
 */
public abstract class Pengguna {

    /** Panjang hash SHA-256 dalam heksadesimal. */
    public static final int PANJANG_HASH = 64;

    private String idPengguna;
    private String nama;
    private String password; // hash SHA-256 (hex, 64 karakter)
    private String prodi;

    /**
     * @param password hash SHA-256 heksadesimal (gunakan {@link #hashSha256(String)}
     *                 untuk membuatnya dari teks biasa)
     * @param prodi    program studi; {@code null} atau kosong menjadi "-"
     */
    public Pengguna(String idPengguna, String nama, String password, String prodi) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.password = password;
        this.prodi = normalisasiProdi(prodi);
    }

    private static String normalisasiProdi(String prodi) {
        return (prodi == null || prodi.trim().isEmpty()) ? "-" : prodi.trim();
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

    /** Hash SHA-256 (hex) password, bukan teks biasa. */
    public String getPassword() {
        return password;
    }

    /** Mengganti hash password (hasil {@link #hashSha256(String)}). */
    public void setPasswordHash(String hash) {
        this.password = hash;
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = normalisasiProdi(prodi);
    }

    /** Menghitung SHA-256 dari teks (UTF-8) sebagai 64 karakter heksadesimal huruf kecil. */
    public static String hashSha256(String plain) {
        if (plain == null) {
            throw new IllegalArgumentException("Teks yang di-hash tidak boleh null.");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hasil = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hasil);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 wajib ada di setiap JVM; kegagalan di sini berarti JVM rusak.
            throw new IllegalStateException("SHA-256 tidak tersedia pada JVM ini.", e);
        }
    }

    /** Menghash {@code inputPlain} lalu membandingkannya dengan hash tersimpan. */
    public boolean cekPassword(String inputPlain) {
        if (password == null || inputPlain == null) {
            return false;
        }
        return password.equalsIgnoreCase(hashSha256(inputPlain));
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
