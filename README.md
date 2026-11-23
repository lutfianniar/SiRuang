# SiRuang
### Sistem Manajemen Peminjaman Ruangan Kampus FATISDA

SiRuang merupakan aplikasi desktop berbasis Java dan JavaFX yang dirancang untuk membantu pengelolaan jadwal dan peminjaman ruangan di lingkungan Fakultas Teknologi Informasi dan Sains Data (FATISDA), Universitas Sebelas Maret. Aplikasi ini bertujuan menggantikan pengelolaan jadwal secara manual menggunakan spreadsheet menjadi sistem yang lebih terstruktur, praktis, dan terintegrasi.

Melalui SiRuang, mahasiswa, dosen, dan admin dapat mengajukan peminjaman ruangan, mencari ruangan kosong, mengatur perpindahan jadwal perkuliahan, serta memantau status penggunaan ruangan. Sistem dilengkapi validasi otomatis untuk mengurangi risiko bentrok jadwal.

---

## 1. Fitur Utama

1. **Autentikasi dan Hak Akses:** Terdapat tiga jenis pengguna, yaitu mahasiswa, dosen, dan admin dengan hak akses berbeda sesuai perannya.
2. **Validasi Jadwal Otomatis:** Memeriksa bentrok jadwal, kapasitas ruangan, tanggal peminjaman, dan batas durasi kegiatan.
3. **Pencarian Ruangan Kosong:** Memungkinkan pengguna mencari ruangan berdasarkan tanggal, waktu, kapasitas, dan jenis ruangan.
4. **Perpindahan Jadwal (*Reschedule*):** Memungkinkan mahasiswa dan dosen mengajukan perubahan waktu atau ruangan perkuliahan.
5. **Pelacakan Status Otomatis:** Menggunakan *multithreading* untuk memperbarui status jadwal menjadi `Terjadwal`, `Berlangsung`, atau `Selesai`.
6. **Generate Jadwal Semester:** Admin dapat membuat jadwal semester baru menggunakan template CSV serta mengarsipkan jadwal sebelumnya.

### Aturan Peminjaman

| Jenis Kegiatan | Durasi Maksimal |
|---|---:|
| Kuliah Pengganti | 4 jam |
| Rapat Organisasi | 5 jam |
| Kegiatan/Seminar Organisasi | 12 jam |

Kapasitas maksimal ruangan adalah 40 orang dan tanggal peminjaman tidak boleh melewati tanggal yang sudah berlalu.

---

## 2. Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java JDK 17/21 | Bahasa pemrograman |
| JavaFX | Antarmuka aplikasi desktop |
| Java IO | Pengelolaan file CSV |
| CSV | Penyimpanan data |
| Java Collections | Pengelolaan kumpulan objek |
| Multithreading | Pembaruan status otomatis |
| MVC | Struktur arsitektur aplikasi |

Aplikasi menggunakan penyimpanan lokal berbasis CSV sehingga tidak memerlukan database eksternal.

---

## 3. Penerapan Konsep PBO

| Konsep | Implementasi |
|---|---|
| Abstraction | Class abstrak `Ruangan`, `Pengguna`, dan `Jadwal`. |
| Inheritance | Class turunan seperti `Dosen`, `Mahasiswa`, dan `RuangKelas`. |
| Polymorphism | Penggunaan *method overriding* pada subclass. |
| Encapsulation | Atribut `private` dengan getter dan setter. |
| Exception Handling | Custom exception untuk menangani kesalahan peminjaman. |
| Collections & Generics | Penggunaan `List` untuk mengelola objek. |
| Java IO | Membaca dan menulis data CSV. |
| Multithreading | Memperbarui status jadwal secara otomatis. |

---

## 4. Struktur Direktori

```text
SiRuang/
├── README.md
├── data/
│   ├── users.csv
│   ├── ruangan.csv
│   ├── jadwal_tetap.csv
│   └── jadwal.csv
│
└── src/
    ├── Main.java
    ├── exception/
    │   ├── JadwalBentrokException.java
    │   └── KapasitasException.java
    ├── model/
    │   ├── Ruangan.java
    │   ├── RuangKelas.java
    │   ├── LabKomputer.java
    │   ├── RuangRapat.java
    │   ├── Pengguna.java
    │   ├── Dosen.java
    │   ├── Mahasiswa.java
    │   ├── Admin.java
    │   ├── Jadwal.java
    │   ├── JadwalTetap.java
    │   └── JadwalInsidental.java
    ├── service/
    │   ├── FileHandler.java
    │   ├── JadwalManager.java
    │   └── StatusUpdaterTask.java
    ├── controller/
    │   ├── AuthController.java
    │   └── JadwalController.java
    └── view/
        ├── LoginView.java
        ├── MainView.java
        ├── FormPanel.java
        └── JadwalTablePanel.java
```

**Keterangan:**
- `data/`: Menyimpan seluruh data dalam format CSV.
- `model/`: Berisi class objek utama aplikasi.
- `view/`: Mengatur tampilan aplikasi JavaFX.
- `controller/`: Mengatur interaksi pengguna.
- `service/`: Mengelola proses dan logika aplikasi.
- `exception/`: Menangani kesalahan khusus dalam aplikasi.

---

## 5. Data Pengujian

Data yang digunakan dalam SiRuang merupakan data dummy untuk keperluan percobaan dan pengujian fitur aplikasi. Data jadwal perkuliahan yang digunakan sebagai bahan pengujian mengacu pada jadwal mahasiswa FATISDA.

Seluruh data disimpan dalam folder `data/` dan dapat disesuaikan melalui file CSV berikut:

| File CSV | Fungsi |
|---|---|
| `users.csv` | Menyimpan data akun mahasiswa, dosen, dan admin. |
| `ruangan.csv` | Menyimpan data ruangan dan kapasitasnya. |
| `jadwal_tetap.csv` | Menyimpan data jadwal perkuliahan tetap. |
| `jadwal.csv` | Menyimpan jadwal aktif dan transaksi peminjaman. |

**Cara mengganti data:**
1. Buka folder `data/`.
2. Pilih file CSV yang ingin diubah.
3. Sesuaikan isi data tanpa mengubah struktur kolom.
4. Jika mengubah jadwal tetap, lakukan generate ulang melalui akun Admin agar jadwal aktif diperbarui.

**Catatan:** Sebaiknya buat salinan file sebelum mengganti data percobaan.

---

## 6. Data Ruangan

Terdapat 11 ruangan yang digunakan sebagai data percobaan aplikasi, terdiri dari:

- **Ruang Kelas:** B4-10, B4-11, B4-12, Pasca 1301, Pasca 1302, Pasca 1304, dan Pasca 1312.
- **Lab Komputer:** B.4.04, B.4.05, UPT TIK Lt 3, dan UPT TIK Lt 4.

Kapasitas maksimal setiap ruangan adalah 40 orang.

---

## 7. Akun Demo

Berikut akun yang dapat digunakan untuk pengujian aplikasi:

| Role | ID Pengguna | Password |
|---|---|---|
| Admin | ADM01 | admin123 |
| Dosen | DSN01–DSN19 | dosen123 |
| Dosen | TEAM_TEACHING | dosen123 |
| Mahasiswa | Sesuai NIM di `users.csv` | mhs123 |

Akun dan password tersebut merupakan data dummy yang tersimpan dalam `users.csv`.

---

## 8. Cara Menjalankan Aplikasi

### Persiapan
Pastikan perangkat sudah memiliki:
- JDK versi 17 atau 21.
- Visual Studio Code.
- Extension Java pada VS Code.
- JavaFX SDK.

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

Ganti `C:/javafx-sdk/lib` sesuai lokasi JavaFX SDK pada perangkat masing-masing.

### Langkah Menjalankan
1. Buka folder proyek SiRuang di VS Code.
2. Pastikan JavaFX SDK sudah dikonfigurasi.
3. Buka file `src/Main.java`.
4. Jalankan program menggunakan tombol **Run**.
5. Login menggunakan akun demo yang tersedia.

---

## 9. Periode Jadwal Percobaan

Jadwal awal menggunakan data simulasi Semester Ganjil 2026 dengan periode berikut:

| Keterangan | Data |
|---|---|
| Semester | Ganjil 2026 |
| Tanggal Mulai | 18 Agustus 2026 |
| Tanggal Selesai | 31 Desember 2026 |
| Jumlah Pekan | 16 pekan |

Jadwal aktif disimpan dalam `jadwal.csv`. Ketika admin membuat jadwal semester baru, jadwal sebelumnya akan diarsipkan menggunakan format nama `arsip_jadwal_<timestamp>.csv`.

---

## 10. Penutup

SiRuang dikembangkan sebagai solusi untuk membantu pengelolaan jadwal dan peminjaman ruangan di lingkungan FATISDA. Dengan fitur validasi otomatis, pembagian hak akses, pencarian ruangan, dan pembaruan status jadwal, aplikasi ini diharapkan dapat membuat proses pengelolaan ruangan menjadi lebih mudah, terstruktur, dan efisien.

---

**SiRuang – Sistem Manajemen Peminjaman Ruangan Kampus FATISDA**

*Proyek Pemrograman Berorientasi Objek (PBO).*
