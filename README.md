# SiRuang
### Sistem Manajemen Peminjaman Ruangan Kampus FATISDA

SiRuang merupakan aplikasi desktop berbasis Java dan JavaFX yang dirancang untuk membantu pengelolaan jadwal dan peminjaman ruangan di lingkungan Fakultas Teknologi Informasi dan Sains Data (FATISDA), Universitas Sebelas Maret. Aplikasi ini bertujuan menggantikan pengelolaan jadwal secara manual menggunakan spreadsheet menjadi sistem yang lebih terstruktur, praktis, dan terintegrasi.

Melalui SiRuang, mahasiswa, dosen, dan admin dapat mengajukan peminjaman ruangan, mencari ruangan kosong, mengatur perpindahan jadwal perkuliahan lintas program studi, serta memantau status penggunaan ruangan secara otomatis dengan validasi anti-bentrok.

---

## 1. Fitur Utama

1. **Autentikasi dan Hak Akses:** Tiga peran pengguna (**Mahasiswa**, **Dosen**, dan **Admin**) dengan hak akses dan tampilan dashboard yang disesuaikan perannya, dilengkapi penyimpanan kata sandi berbasis hash SHA-256.
2. **Validasi Jadwal Otomatis:** Memeriksa bentrok ruangan dan waktu, kapasitas ruangan, tanggal peminjaman (menonaktifkan tanggal lampau), serta batas durasi kegiatan.
3. **Pencarian & Katalog Ruangan:** Katalog ruangan berbentuk kartu lengkap dengan informasi jenis, kapasitas, dan daftar fasilitas (*Interactive Flat Panel (IFP)*, AC, papan tulis, maupun spesifikasi PC lab), serta filter berdasarkan tanggal, waktu, kapasitas, dan tipe ruangan.
4. **Jadwal Lintas Prodi & Filter Berlapis:** Mendukung jadwal perkuliahan **Informatika** dan **Sains Data** pada ruangan bersama dengan *badge* identitas prodi serta filter dropdown berdasarkan **Prodi**, **Semester**, **Kelas**, **Status**, **Tanggal**, dan kata kunci.
5. **Perpindahan Jadwal (*Reschedule*):** Memungkinkan mahasiswa dan dosen mengajukan perubahan waktu atau ruangan perkuliahan dengan keterkaitan riwayat jadwal asal dan pengganti.
6. **Pelacakan Status Otomatis:** Menggunakan *multithreading* di latar belakang untuk memperbarui status jadwal secara berkala menjadi `Terjadwal`, `Berlangsung`, atau `Selesai`.
7. **Manajemen Master Data & Generate Semester (Admin):** Admin dapat mengelola data ruangan, akun pengguna (**Kelola Pengguna**), template jadwal kuliah per prodi (termasuk impor CSV), serta membangkitkan jadwal semester baru disertai pengarsipan jadwal sebelumnya.

### Aturan Peminjaman

| Jenis Kegiatan | Durasi Maksimal |
|---|---:|
| Kuliah Pengganti | 4 jam |
| Rapat Organisasi | 5 jam |
| Kegiatan/Seminar Organisasi | 12 jam |

Jumlah peserta tidak boleh melebihi kapasitas ruangan yang dipilih (hingga 80 orang) dan tanggal peminjaman tidak boleh melewati tanggal yang sudah berlalu.

---

## 2. Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java JDK 17/21 | Bahasa pemrograman |
| JavaFX | Antarmuka aplikasi desktop |
| Java IO | Pengelolaan pembacaan dan penulisan file CSV |
| CSV | Penyimpanan data lokal |
| Java Collections | Pengelolaan kumpulan objek (`List`, `Set`, `Map`) |
| Multithreading | Pembaruan status jadwal otomatis di latar belakang |
| SHA-256 (`MessageDigest`) | Hashing kata sandi pengguna |
| MVC | Struktur pemisahan model, tampilan, kontroler, dan layanan |

Aplikasi menggunakan penyimpanan lokal berbasis CSV sehingga tidak memerlukan instalasi database eksternal untuk dijalankan.

---

## 3. Penerapan Konsep PBO

| Konsep | Implementasi |
|---|---|
| Abstraction | Class abstrak `Ruangan`, `Pengguna`, dan `Jadwal`. |
| Inheritance | Class turunan seperti `Dosen`, `Mahasiswa`, `Admin`, `RuangKelas`, `LabKomputer`, `RuangRapat`, `JadwalTetap`, dan `JadwalInsidental`. |
| Polymorphism | Penggunaan *method overriding* pada subclass (seperti `getDetailFasilitas()`, `getJenisRuangan()`, dan detail jadwal). |
| Encapsulation | Atribut `private` dengan metode getter dan setter yang tervalidasi. |
| Exception Handling | Custom exception (`JadwalBentrokException`, `KapasitasException`) untuk menangani kesalahan peminjaman. |
| Collections & Generics | Penggunaan `List`, `ArrayList`, dan `TreeSet` untuk pengelolaan serta penyaringan data objek. |
| Java IO | Membaca, menulis, mengimpor, dan mengarsipkan data CSV. |
| Multithreading | Memperbarui status jadwal secara otomatis melalui `StatusUpdaterTask`. |

---

## 4. Struktur Direktori

## 4. Struktur Direktori
```text
SiRuang/
├── .vscode/
│   ├── launch.json
│   └── settings.json
├── data/
│   ├── jadwal_tetap.csv
│   ├── ruangan.csv
│   ├── users.csv
│   └── jadwal.csv              # otomatis dibuat saat runtime (diabaikan Git)
├── src/
│   ├── controller/
│   │   ├── AuthController.java
│   │   └── JadwalController.java
│   ├── exception/
│   │   ├── JadwalBentrokException.java
│   │   └── KapasitasException.java
│   ├── model/
│   │   ├── Admin.java
│   │   ├── Dosen.java
│   │   ├── Jadwal.java
│   │   ├── JadwalInsidental.java
│   │   ├── JadwalTetap.java
│   │   ├── LabKomputer.java
│   │   ├── Mahasiswa.java
│   │   ├── Pengguna.java
│   │   ├── Ruangan.java
│   │   ├── RuangKelas.java
│   │   └── RuangRapat.java
│   ├── service/
│   │   ├── FileHandler.java
│   │   ├── JadwalManager.java
│   │   └── StatusUpdaterTask.java
│   ├── view/
│   │   ├── AvailabilityPanel.java
│   │   ├── DashboardPanel.java
│   │   ├── FormPanel.java
│   │   ├── JadwalTablePanel.java
│   │   ├── JadwalTetapPanel.java
│   │   ├── LoginView.java
│   │   ├── MainView.java
│   │   ├── ModernDialog.java
│   │   ├── PenggunaPanel.java
│   │   ├── ProfilPanel.java
│   │   ├── RiwayatPanel.java
│   │   ├── RuanganPanel.java
│   │   ├── siruang.css
│   │   └── WindowFrame.java
│   ├── assets/
│   │   ├── logo2-siruang.jpg
│   │   └── logo3-siruang.jpg
│   └── Main.java
├── .gitignore
└── README.md

**Keterangan:**
- `data/`: Menyimpan data master dan transaksi dalam format CSV (`jadwal.csv` serta `arsip_jadwal_*.csv` dihasilkan otomatis saat aplikasi berjalan dan dikecualikan dari pelacakan Git melalui `.gitignore`).
- `model/`: Berisi class entitas utama aplikasi beserta hierarki pewarisannya.
- `view/`: Mengatur komponen antarmuka pengguna berbasis JavaFX.
- `controller/`: Menghubungkan interaksi pengguna pada tampilan dengan logika layanan.
- `service/`: Mengelola logika bisnis, validasi jadwal, penyimpanan CSV, dan pembaruan status otomatis.
- `exception/`: Menangani pengecualian khusus dalam validasi jadwal dan kapasitas.

---

## 5. Data Pengujian

Data yang digunakan dalam SiRuang merupakan data simulasi untuk keperluan pengujian fitur aplikasi. Data jadwal perkuliahan mengacu pada jadwal perkuliahan mahasiswa **Informatika** dan **Sains Data** di FATISDA UNS.

| File CSV | Fungsi |
|---|---|
| `users.csv` | Menyimpan data akun mahasiswa, dosen, dan admin beserta hash kata sandi. |
| `ruangan.csv` | Menyimpan data kode, nama, jenis, kapasitas, dan fasilitas ruangan. |
| `jadwal_tetap.csv` | Menyimpan template jadwal perkuliahan tetap per program studi. |
| `jadwal.csv` | Menyimpan jadwal aktif dan transaksi peminjaman (*auto-generated* dari `jadwal_tetap.csv` jika belum tersedia). |

**Cara menyesuaikan data:**
1. Perubahan data ruangan, pengguna, dan jadwal tetap dapat dilakukan langsung melalui menu **Daftar Ruangan**, **Kelola Pengguna**, dan **Kelola Jadwal** pada akun Admin, atau dengan mengedit file CSV terkait di folder `data/`.
2. Jika mengubah `jadwal_tetap.csv` secara manual, hapus `data/jadwal.csv` (dalam kondisi aplikasi tertutup) atau gunakan fitur **Generate Semester Baru** pada akun Admin agar jadwal aktif diperbarui.

---

## 6. Data Ruangan

Terdapat **15 ruangan** yang terdaftar pada data pengujian aplikasi, terdiri dari:

- **Ruang Kelas (10 ruangan, kapasitas 40 orang, fasilitas *Interactive Flat Panel (IFP), AC, Papan Tulis*):**
  B4-10, B4-11, B4-12, Pasca 1301, Pasca 1302, Pasca 1304, Pasca 1312, Pasca 01, Pasca 02, dan R. 5402(FT).
- **Lab Komputer (5 ruangan):**
  - `B.4.04` — Lab. Dasar Informatika 1 (kapasitas 40 orang)
  - `B.4.05` — Lab. Dasar Informatika 2 (kapasitas 40 orang)
  - `UPT TIK Lt 3` — Lab. UPT TIK Lantai 3 (kapasitas 80 orang)
  - `UPT TIK Lt 4` — Lab. UPT TIK Lantai 4 (kapasitas 80 orang)
  - `LAB 2 UPT TIK` — Lab. 2 UPT TIK Lantai 2 (kapasitas 35 orang)

---

## 7. Akun Demo

Berikut akun yang dapat digunakan untuk pengujian aplikasi (kata sandi disimpan dalam format hash SHA-256 pada `data/users.csv`):

| Role | ID Pengguna | Password Default |
|---|---|---|
| Admin | `ADM01` | `admin123` |
| Dosen | DSN01 | `dosen123` |
| Dosen (Tim) | `TEAM_TEACHING` | `dosen123` |
| Mahasiswa | MHS01 | `mhs123` |

---

## 8. Cara Menjalankan Aplikasi

### Persiapan
Pastikan perangkat sudah memiliki:
- JDK versi 17 atau 21.
- Visual Studio Code beserta Extension Pack for Java.
- JavaFX SDK (versi 17 atau 21).

### Konfigurasi JavaFX

Buka atau buat file `.vscode/launch.json`, kemudian tambahkan konfigurasi berikut:

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "Run SiRuang",
            "request": "launch",
            "mainClass": "Main",
            "vmArgs": "--module-path \"C:/javafx-sdk/lib\" --add-modules javafx.controls"
        }
    ]
}
```

Sesuaikan `C:/javafx-sdk/lib` dengan lokasi direktori `lib` JavaFX SDK pada perangkat masing-masing.

### Langkah Menjalankan
1. Buka folder proyek `SiRuang` di Visual Studio Code.
2. Pastikan konfigurasi `vmArgs` pada `.vscode/launch.json` sudah mengarah ke folder `lib` JavaFX SDK.
3. Buka file `src/Main.java` lalu jalankan program menggunakan tombol **Run**.
4. Login menggunakan salah satu akun demo pada tabel di atas.

---

## 9. Periode Jadwal Percobaan

Jadwal awal menggunakan data simulasi Semester Ganjil 2026 dengan periode berikut:

| Keterangan | Data |
|---|---|
| Semester | Ganjil 2026 |
| Tanggal Mulai | 18 Agustus 2026 |
| Tanggal Selesai | 31 Desember 2026 |
| Jumlah Pekan | 16 pekan |

Jadwal aktif disimpan dalam `data/jadwal.csv`. Ketika admin menjalankan fitur **Generate Semester Baru**, jadwal sebelumnya akan otomatis dicadangkan menggunakan format nama `arsip_jadwal_<timestamp>.csv`.

---

## 10. Catatan & Penutup

SiRuang dikembangkan sebagai proyek mata kuliah **Pemrograman Berorientasi Objek (PBO)** untuk mempermudah pengelolaan jadwal dan peminjaman ruangan di lingkungan FATISDA UNS. Karena masih menggunakan penyimpanan CSV lokal berbasis memori, aplikasi ini ditujukan untuk simulasi, presentasi, atau penggunaan pada satu komputer layanan terpusat (*kiosk*).