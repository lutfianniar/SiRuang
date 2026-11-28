package controller;

import exception.JadwalBentrokException;
import exception.KapasitasException;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.scene.control.PasswordField;
import model.Jadwal;
import model.JadwalInsidental;
import model.JadwalTetap;
import model.LabKomputer;
import model.Pengguna;
import model.RuangKelas;
import model.RuangRapat;
import model.Ruangan;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;
import service.FileHandler;
import service.JadwalManager;
import view.FormPanel;
import view.JadwalTetapPanel;
import view.JadwalTablePanel;
import view.MainView;
import view.ModernDialog;
import view.ProfilPanel;
import view.PenggunaPanel;

public class JadwalController {
    private final JadwalManager manager;
    private final Pengguna userLogin;
    private final FormPanel formPanel;
    private final JadwalTablePanel tablePanel;
    private final MainView mainView;

    public JadwalController(JadwalManager manager, Pengguna userLogin, MainView mainView) {
        this.manager = manager;
        this.userLogin = userLogin;
        this.mainView = mainView;
        this.formPanel = mainView.getFormPanel();
        this.tablePanel = mainView.getTablePanel();

        inisialisasiData();
        pasangEventHandlers();
    }

    private void inisialisasiData() {
        formPanel.setDaftarRuangan(manager.getDaftarRuangan());
        mainView.getRuanganPanel().setDaftarRuangan(manager.getDaftarRuangan());
        tablePanel.setDaftarProdi(manager.getDaftarProdi());
        manager.perbaruiStatusOtomatis();
        muatUlangTabelSesuaiFilter();
    }

    private void pasangEventHandlers() {
        tablePanel.getBtnCari().setOnAction(e -> muatUlangTabelSesuaiFilter());
        tablePanel.getTxtKeyword().setOnAction(e -> muatUlangTabelSesuaiFilter());
        tablePanel.getCbFilterStatus().setOnAction(e -> muatUlangTabelSesuaiFilter());
        tablePanel.getDpFilterTanggal().setOnAction(e -> muatUlangTabelSesuaiFilter());
        tablePanel.getBtnResetFilter().setOnAction(e -> {
            tablePanel.resetFilter();
            muatUlangTabelSesuaiFilter();
        });

        formPanel.getBtnCekRuangKosong().setOnAction(e -> tanganiCekRuangKosong());
        formPanel.getBtnAjukan().setOnAction(e -> tanganiAjukanPeminjaman());

        tablePanel.getBtnBatalkan().setOnAction(e -> tanganiBatalkanJadwal());

        if (tablePanel.getBtnPindahJadwal() != null) {
            tablePanel.getBtnPindahJadwal().setOnAction(e -> tanganiPilihPindahJadwal());
        }
        if (tablePanel.getBtnSetujui() != null) {
            tablePanel.getBtnSetujui().setOnAction(e -> tanganiPersetujuan(true));
        }
        if (tablePanel.getBtnTolak() != null) {
            tablePanel.getBtnTolak().setOnAction(e -> tanganiPersetujuan(false));
        }
        if (tablePanel.getBtnGenerateSemester() != null) {
            tablePanel.getBtnGenerateSemester().setOnAction(e -> tanganiGenerateSemesterBaru());
        }
        if ("ADMIN".equalsIgnoreCase(userLogin.getPeran())) {
            mainView.getRuanganPanel().setAksiAdmin(this::tanganiTambahRuangan,
                    this::tanganiEditRuangan, this::tanganiHapusRuangan);
            mainView.getJadwalTetapPanel().getBtnTambah().setOnAction(e -> tanganiTambahTemplate());
            mainView.getJadwalTetapPanel().getBtnHapus().setOnAction(e -> tanganiHapusTemplate());
            mainView.getJadwalTetapPanel().getBtnImpor().setOnAction(e -> tanganiImporTemplate());
            mainView.getPenggunaPanel().getBtnTambah().setOnAction(e -> tampilkanDialogPengguna(null));
            mainView.getPenggunaPanel().getBtnEdit().setOnAction(e -> {
                Pengguna terpilih = mainView.getPenggunaPanel().getPenggunaTerpilih();
                if (terpilih == null) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Belum Memilih Pengguna",
                            "Pilih satu baris pengguna pada tabel terlebih dahulu.");
                    return;
                }
                tampilkanDialogPengguna(terpilih);
            });
            muatDataPengguna();
            muatDataTemplate();
            
        }
        mainView.getProfilPanel().getBtnUbahPassword().setOnAction(e -> tanganiUbahPassword());
        mainView.getDashboardPanel().getBtnBukaJadwal().setOnAction(e -> mainView.bukaTabJadwal());
        mainView.getDashboardPanel().getBtnAjukanPeminjaman().setOnAction(e -> mainView.bukaTabPeminjaman());
        mainView.getDashboardPanel().getBtnBukaRiwayat().setOnAction(e -> mainView.bukaTabRiwayat());
        mainView.getRiwayatPanel().getBtnDetail().setOnAction(e -> tanganiDetailRiwayat());
    }

    public void muatUlangTabelSesuaiFilter() {
        String keyword = tablePanel.getKeywordPencarian();
        LocalDate tanggal = tablePanel.getFilterTanggal();
        String status = tablePanel.getFilterStatus();

        List<Jadwal> hasilFilter = manager.filterJadwal(keyword, tanggal, status);
        tablePanel.updateTabel(hasilFilter);
        List<Jadwal> semuaJadwal = manager.getDaftarJadwal();
        mainView.getDashboardPanel().setData(semuaJadwal);
        mainView.getRiwayatPanel().setData(semuaJadwal, userLogin);
    }

    private void muatDataTemplate() {
        JadwalTetapPanel panel = mainView.getJadwalTetapPanel();
        panel.setPilihan(manager.getDaftarProdi(), manager.getDaftarRuangan(), manager.getDaftarDosen());
        panel.setTemplates(manager.getDaftarTemplate(null));
    }

    private void tanganiTambahTemplate() {
        try {
            JadwalTetap template = mainView.getJadwalTetapPanel().buatTemplateDariForm();
            JadwalTetapPanel panel = mainView.getJadwalTetapPanel();
            manager.tambahJadwalTetap(template, panel.isTerapkanKeSemesterAktif(),
                    FileHandler.TANGGAL_MULAI_SEMESTER, FileHandler.TANGGAL_BATAS_SEMESTER,
                    FileHandler.JUMLAH_PEKAN);
            muatDataTemplate();
            tablePanel.resetFilter();
            muatUlangTabelSesuaiFilter();
            tampilkanAlert(Alert.AlertType.INFORMATION, "Template Tersimpan",
                    panel.isTerapkanKeSemesterAktif()
                            ? "Template tersimpan dan pertemuan semester aktif berhasil dibuat."
                            : "Template jadwal berhasil disimpan.");
        } catch (JadwalBentrokException | IllegalArgumentException | IllegalStateException | UncheckedIOException ex) {
            tampilkanAlert(Alert.AlertType.WARNING, "Template Belum Disimpan", ex.getMessage());
        }
    }

    private void tanganiHapusTemplate() {
        JadwalTetap terpilih = mainView.getJadwalTetapPanel().getTemplateTerpilih();
        if (terpilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Pilih Template", "Pilih satu template pada tabel terlebih dahulu.");
            return;
        }
        if (!konfirmasi("Hapus template jadwal?",
                terpilih.getKegiatan() + " · " + terpilih.getProdi()
                + "\nPertemuan yang sudah tercatat di jadwal akan tetap ada.",
                "Hapus Template", true)) return;
        try {
            manager.hapusJadwalTetap(terpilih);
            muatDataTemplate();
            tampilkanAlert(Alert.AlertType.INFORMATION, "Template Dihapus",
                    "Template dihapus. Pertemuan yang sudah dibuat pada jadwal tetap dipertahankan.");
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Menghapus Template", ex.getMessage());
        }
    }

    private void tanganiImporTemplate() {
        JadwalTetapPanel panel = mainView.getJadwalTetapPanel();
        String prodi = panel.getProdiTerpilih();
        if (prodi == null || prodi.isBlank()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Pilih Program Studi", "Pilih prodi tujuan impor terlebih dahulu.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih CSV Jadwal Tetap Prodi");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = chooser.showOpenDialog(mainView.getScene() == null ? null : mainView.getScene().getWindow());
        if (file == null) return;
        VBox isiKonfirmasi = new VBox(8);
        Label infoImpor = new Label("Pilih cara mengimpor template untuk " + prodi + ".");
        infoImpor.setWrapText(true);
        infoImpor.setStyle("-fx-text-fill: #334155; -fx-font-size: 13px;");
        Label catatanImpor = new Label("Mengganti template tidak menghapus jadwal yang sudah terjadi.");
        catatanImpor.setWrapText(true);
        catatanImpor.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        isiKonfirmasi.getChildren().addAll(infoImpor, catatanImpor);
        ModernDialog dialogImpor = new ModernDialog(pemilikDialog(), "Impor template jadwal",
                "PENGELOLAAN JADWAL · " + prodi, isiKonfirmasi, ModernDialog.Tone.CONFIRMATION, 520,
                ModernDialog.Action.secondary("batal", "Batal"),
                ModernDialog.Action.primary("tambah", "Tambah Jadwal"),
                ModernDialog.Action.danger("timpa", "Ganti Template Prodi"));
        String pilihan = dialogImpor.open();
        if (pilihan == null || "batal".equals(pilihan)) return;
        boolean timpaProdi = "timpa".equals(pilihan);
        try {
            int jumlah = manager.imporJadwalTetapProdi(file, prodi, timpaProdi,
                    FileHandler.TANGGAL_MULAI_SEMESTER, FileHandler.TANGGAL_BATAS_SEMESTER,
                    FileHandler.JUMLAH_PEKAN);
            muatDataTemplate();
            tablePanel.resetFilter();
            muatUlangTabelSesuaiFilter();
            tampilkanAlert(Alert.AlertType.INFORMATION, "Impor Berhasil",
                    jumlah + " template berhasil diproses. Baris yang bentrok dapat dilewati oleh sistem.");
        } catch (IOException | IllegalArgumentException | IllegalStateException | UncheckedIOException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Impor Gagal", ex.getMessage());
        }
    }

    private void tanganiUbahPassword() {
        ProfilPanel panel = mainView.getProfilPanel();
        String lama = panel.getPasswordLama().getText();
        String baru = panel.getPasswordBaru().getText();
        String ulang = panel.getKonfirmasiPassword().getText();
        if (!baru.equals(ulang)) {
            panel.tampilkanPesanPassword("Konfirmasi kata sandi baru belum sama.", false);
            return;
        }
        try {
            manager.ubahPassword(userLogin, lama, baru);
            panel.bersihkanFormPassword();
            panel.tampilkanPesanPassword("Kata sandi berhasil diperbarui.", true);
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException ex) {
            panel.tampilkanPesanPassword(ex.getMessage(), false);
        }
    }

    private void tanganiTambahRuangan() {
        tampilkanDialogRuangan(null);
    }

    private void tanganiEditRuangan(Ruangan ruang) {
        tampilkanDialogRuangan(ruang);
    }

    private void tanganiHapusRuangan(Ruangan ruang) {
        if (!konfirmasi("Hapus ruangan?", ruang.getKodeRuang() + " · " + ruang.getNamaRuang(),
                "Hapus Ruangan", true)) return;
        try {
            manager.hapusRuangan(ruang.getKodeRuang());
            perbaruiDataRuangan();
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException ex) {
            tampilkanAlert(Alert.AlertType.WARNING, "Ruangan Tidak Dapat Dihapus", ex.getMessage());
        }
    }

    private void tampilkanDialogRuangan(Ruangan ruang) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(4, 0, 4, 0));
        aturKolomGrid(grid, 116);
        TextField kode = new TextField(ruang == null ? "" : ruang.getKodeRuang());
        TextField nama = new TextField(ruang == null ? "" : ruang.getNamaRuang());
        ComboBox<String> jenis = new ComboBox<>();
        jenis.getItems().addAll("KELAS", "LAB");
        jenis.setValue(ruang == null ? "KELAS" : ruang.getJenisRuangan());
        TextField kapasitas = new TextField(ruang == null ? "40" : String.valueOf(ruang.getKapasitas()));
        TextField atribut = new TextField(ruang == null ? "" : atributRuangan(ruang));
        jenis.setDisable(ruang != null);
        kode.setDisable(ruang != null);
        atribut.setPromptText("Proyektor true/false atau fasilitas/spesifikasi");
        grid.addRow(0, new Label("Kode ruang"), kode);
        grid.addRow(1, new Label("Nama ruang"), nama);
        grid.addRow(2, new Label("Jenis"), jenis);
        grid.addRow(3, new Label("Kapasitas"), kapasitas);
        grid.addRow(4, new Label("Fasilitas"), atribut);
        for (int i = 0; i < grid.getChildren().size(); i++) {
            javafx.scene.Node node = grid.getChildren().get(i);
            if (node instanceof Label label) {
                label.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-font-weight: bold;");
            }
        }
        ModernDialog dialog = new ModernDialog(pemilikDialog(),
                ruang == null ? "Tambah ruangan" : "Ubah ruangan",
                "DATA MASTER · RUANGAN", grid, ModernDialog.Tone.NEUTRAL, 540,
                ModernDialog.Action.secondary("batal", "Batal"),
                ModernDialog.Action.primary("simpan", "Simpan Ruangan"));
        if (!"simpan".equals(dialog.open())) return;
        String[] data = {kode.getText().trim(), nama.getText().trim(), jenis.getValue(),
                kapasitas.getText().trim(), atribut.getText().trim()};
        try {
            int jumlah = Integer.parseInt(data[3]);
            String atributNilai = data[4];
            if ("KELAS".equals(data[2])) {
                if (ruang == null && atributNilai.isBlank()) atributNilai = "false";
                if ("ada".equalsIgnoreCase(atributNilai)) atributNilai = "true";
                if ("tidak ada".equalsIgnoreCase(atributNilai)) atributNilai = "false";
            }
            if (ruang == null) {
                Ruangan baru = switch (data[2]) {
                    case "LAB" -> new LabKomputer(data[0], data[1], jumlah, atributNilai.isBlank() ? "-" : atributNilai);
                    default -> new RuangKelas(data[0], data[1], jumlah, Boolean.parseBoolean(atributNilai));
                };
                manager.tambahRuangan(baru);
            } else {
                manager.editRuangan(data[0], data[1], jumlah, atributNilai);
            }
            perbaruiDataRuangan();
        } catch (NumberFormatException ex) {
            tampilkanAlert(Alert.AlertType.WARNING, "Kapasitas Tidak Valid", "Kapasitas harus berupa angka bulat.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            tampilkanAlert(Alert.AlertType.WARNING, "Data Ruangan Tidak Valid", ex.getMessage());
        }
    }

    private String atributRuangan(Ruangan ruang) {
        if (ruang instanceof RuangKelas kelas) return kelas.isAdaProyektor() ? "true" : "false";
        if (ruang instanceof LabKomputer lab) return lab.getSpesifikasiPC();
        if (ruang instanceof RuangRapat rapat) return rapat.getFasilitasRapat();
        return "-";
    }

    private void perbaruiDataRuangan() {
        List<Ruangan> ruangan = manager.getDaftarRuangan();
        mainView.getRuanganPanel().setDaftarRuangan(ruangan);
        formPanel.setDaftarRuangan(ruangan);
        muatDataTemplate();
    }

    private void muatDataPengguna() {
    mainView.getPenggunaPanel().setDaftarPengguna(manager.getDaftarUser());
    muatDataTemplate(); // Memperbarui dropdown dosen & prodi di Kelola Jadwal
    }

    private void tampilkanDialogPengguna(Pengguna target) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(4, 0, 4, 0));
        aturKolomGrid(grid, 130);

        TextField txtId = new TextField(target == null ? "" : target.getIdPengguna());
        txtId.setPromptText("Contoh: DSN005 atau MHS010");
        txtId.setDisable(target != null);

        TextField txtNama = new TextField(target == null ? "" : target.getNama());
        txtNama.setPromptText("Nama lengkap beserta gelar");

        ComboBox<String> cbPeran = new ComboBox<>();
        cbPeran.getItems().addAll("DOSEN", "MAHASISWA", "ADMIN");
        cbPeran.setValue(target == null ? "DOSEN" : target.getPeran());
        cbPeran.setDisable(target != null);
        cbPeran.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> cbProdi = new ComboBox<>();
        cbProdi.setEditable(true);
        cbProdi.getItems().addAll("Informatika", "Sains Data", "-");
        cbProdi.setValue(target == null ? "Sains Data" : target.getProdi());
        cbProdi.setMaxWidth(Double.MAX_VALUE);

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText(target == null
                ? "Minimal 6 karakter"
                : "Kosongkan jika tidak mengubah kata sandi");

        grid.addRow(0, new Label("ID Pengguna"), txtId);
        grid.addRow(1, new Label("Nama Lengkap"), txtNama);
        grid.addRow(2, new Label("Peran"), cbPeran);
        grid.addRow(3, new Label("Program Studi"), cbProdi);
        grid.addRow(4, new Label(target == null ? "Kata Sandi" : "Kata Sandi Baru"), txtPassword);

        for (int i = 0; i < grid.getChildren().size(); i++) {
            javafx.scene.Node node = grid.getChildren().get(i);
            if (node instanceof Label label) {
                label.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-font-weight: bold;");
            }
        }

        ModernDialog dialog = new ModernDialog(
                pemilikDialog(),
                target == null ? "Tambah pengguna" : "Ubah pengguna",
                "DATA MASTER · PENGGUNA",
                grid,
                ModernDialog.Tone.NEUTRAL,
                540,
                ModernDialog.Action.secondary("batal", "Batal"),
                ModernDialog.Action.primary("simpan", "Simpan Pengguna")
        );

        if (!"simpan".equals(dialog.open())) return;

        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        String peran = cbPeran.getValue();
        String prodi = cbProdi.getEditor().getText() == null ? "-" : cbProdi.getEditor().getText().trim();
        String sandi = txtPassword.getText();

        try {
            if (target == null) {
                if (sandi == null || sandi.length() < 6) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Kata Sandi Tidak Valid",
                            "Kata sandi pengguna baru minimal 6 karakter.");
                    return;
                }
                String hash = Pengguna.hashSha256(sandi);
                Pengguna baru = switch (peran) {
                    case "ADMIN" -> new Admin(id, nama, hash, prodi);
                    case "MAHASISWA" -> new Mahasiswa(id, nama, hash, prodi);
                    default -> new Dosen(id, nama, hash, prodi);
                };
                manager.tambahUser(baru);
                muatDataPengguna();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Pengguna Berhasil Ditambahkan",
                        "Akun " + id + " (" + nama + ") telah disimpan ke data/users.csv.");
            } else {
                manager.editUser(target.getIdPengguna(), nama, prodi, sandi);
                muatDataPengguna();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Pengguna Berhasil Diperbarui",
                        "Perubahan data untuk " + target.getIdPengguna() + " telah disimpan.");
            }
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException ex) {
            tampilkanAlert(Alert.AlertType.WARNING, "Data Pengguna Tidak Valid", ex.getMessage());
        }
    }

    private void tanganiDetailRiwayat() {
        Jadwal jadwal = mainView.getRiwayatPanel().getJadwalTerpilih();
        if (jadwal == null) {
            tampilkanAlert(Alert.AlertType.INFORMATION, "Pilih Pengajuan",
                    "Pilih satu baris pada riwayat untuk melihat detailnya.");
            return;
        }
        VBox detail = new VBox(14);
        HBox identitas = new HBox(8);
        Label id = new Label(jadwal.getIdJadwal());
        id.setStyle("-fx-background-color: #EFF6FF; -fx-text-fill: #1D4ED8; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 6 9; -fx-background-radius: 7;");
        Label status = new Label(jadwal.getStatus());
        status.setStyle(gayaStatusDetail(jadwal.getStatus()));
        identitas.getChildren().addAll(id, status);

        GridPane informasi = new GridPane();
        informasi.setHgap(14);
        informasi.setVgap(11);
        aturKolomGrid(informasi, 112);
        tambahkanBarisDetail(informasi, 0, "Tanggal", String.valueOf(jadwal.getTanggal()));
        tambahkanBarisDetail(informasi, 1, "Waktu", jadwal.getJamMulai() + "–" + jadwal.getJamSelesai());
        tambahkanBarisDetail(informasi, 2, "Ruangan", jadwal.getRuangan().getKodeRuang()
                + " · " + jadwal.getRuangan().getNamaRuang());
        tambahkanBarisDetail(informasi, 3, "Peserta", jadwal.getJumlahPeserta() + " dari "
                + jadwal.getRuangan().getKapasitas() + " orang");
        tambahkanBarisDetail(informasi, 4, "Peminjam", jadwal.getPeminjam().getNama());
        tambahkanBarisDetail(informasi, 5, "Catatan admin", "-".equals(jadwal.getCatatanAdmin())
                ? "Belum ada catatan" : jadwal.getCatatanAdmin());
        if (!"-".equals(jadwal.getIdJadwalAsal())) {
            tambahkanBarisDetail(informasi, 6, "Jadwal asal", jadwal.getIdJadwalAsal());
        }
        detail.getChildren().addAll(identitas, informasi);
        ModernDialog dialog = new ModernDialog(pemilikDialog(), jadwal.getKegiatan(),
                "DETAIL PENGAJUAN", detail, ModernDialog.Tone.INFO, 560,
                ModernDialog.Action.primary("tutup", "Tutup"));
        dialog.open();
    }

    private void tambahkanBarisDetail(GridPane grid, int baris, String judul, String nilai) {
        Label label = new Label(judul);
        label.setMinWidth(112);
        label.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label isi = new Label(nilai == null || nilai.isBlank() ? "—" : nilai);
        isi.setWrapText(true);
        isi.setMaxWidth(Double.MAX_VALUE);
        isi.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 12px;");
        GridPane.setHgrow(isi, Priority.ALWAYS);
        grid.add(label, 0, baris);
        grid.add(isi, 1, baris);
    }

    private String gayaStatusDetail(String status) {
        if (status == null) return "-fx-background-color: #E2E8F0; -fx-text-fill: #334155; -fx-padding: 6 9; -fx-background-radius: 10; -fx-font-size: 10px; -fx-font-weight: bold;";
        if (status.toLowerCase().contains("setuju") || status.toLowerCase().contains("terjadwal")) {
            return "-fx-background-color: #DCFCE7; -fx-text-fill: #15803D; -fx-padding: 6 9; -fx-background-radius: 10; -fx-font-size: 10px; -fx-font-weight: bold;";
        }
        if (status.toLowerCase().contains("tolak")) {
            return "-fx-background-color: #FEE2E2; -fx-text-fill: #B91C1C; -fx-padding: 6 9; -fx-background-radius: 10; -fx-font-size: 10px; -fx-font-weight: bold;";
        }
        return "-fx-background-color: #FEF3C7; -fx-text-fill: #B45309; -fx-padding: 6 9; -fx-background-radius: 10; -fx-font-size: 10px; -fx-font-weight: bold;";
    }

    private void tanganiCekRuangKosong() {
        LocalDate tanggal = formPanel.getTanggal();
        LocalTime mulai = formPanel.getJamMulai();
        LocalTime selesai = formPanel.getJamSelesai();

        if (tanggal == null || mulai == null || selesai == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Input Belum Lengkap",
                    "Pilih tanggal, jam mulai, dan jam selesai terlebih dahulu.");
            return;
        }
        if (!selesai.isAfter(mulai)) {
            tampilkanAlert(Alert.AlertType.WARNING, "Waktu Tidak Valid",
                    "Jam selesai harus lebih akhir daripada jam mulai.");
            return;
        }

        int minKapasitas = 1;
        String teksPeserta = formPanel.getJumlahPesertaText();
        if (!teksPeserta.isEmpty()) {
            try {
                minKapasitas = Integer.parseInt(teksPeserta);
                if (minKapasitas <= 0) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Jumlah Peserta Tidak Valid",
                            "Jumlah peserta harus lebih dari 0.");
                    return;
                }
            } catch (NumberFormatException ex) {
                tampilkanAlert(Alert.AlertType.WARNING, "Format Angka Salah",
                        "Jumlah peserta harus berupa angka bulat.");
                return;
            }
        }

        List<Ruangan> ruanganTersedia = manager.cariRuanganTersedia(
                tanggal, mulai, selesai, minKapasitas, "SEMUA"
        );

        if (ruanganTersedia.isEmpty()) {
            mainView.tampilkanHasilKetersediaan(ruanganTersedia, tanggal,
                    mulai, selesai, minKapasitas, null);
            return;
        }

        Ruangan ruanganAwal = ruanganTersedia.get(0);
        formPanel.setRuanganTerpilih(ruanganAwal);
        mainView.tampilkanHasilKetersediaan(ruanganTersedia, tanggal,
                mulai, selesai, minKapasitas, ruanganAwal);
    }

    private void tanganiAjukanPeminjaman() {
        Ruangan ruangan = formPanel.getRuanganTerpilih();
        String keperluan = formPanel.getKeperluan();
        String kegiatan = formPanel.getKegiatan();
        LocalDate tanggal = formPanel.getTanggal();
        LocalTime mulai = formPanel.getJamMulai();
        LocalTime selesai = formPanel.getJamSelesai();
        String teksPeserta = formPanel.getJumlahPesertaText();

        if (ruangan == null || keperluan == null || kegiatan.isEmpty() ||
                tanggal == null || mulai == null || selesai == null || teksPeserta.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Data Belum Lengkap",
                    "Semua kolom pada formulir peminjaman wajib diisi.");
            return;
        }

        if (kegiatan.contains(";")) {
            tampilkanAlert(Alert.AlertType.WARNING, "Karakter Tidak Diizinkan",
                    "Nama kegiatan tidak boleh mengandung karakter titik koma (;).");
            return;
        }

        if (!selesai.isAfter(mulai)) {
            tampilkanAlert(Alert.AlertType.WARNING, "Rentang Jam Tidak Valid",
                    "Jam selesai harus lebih besar daripada jam mulai.");
            return;
        }

        int jumlahPeserta;
        try {
            jumlahPeserta = Integer.parseInt(teksPeserta);
            if (jumlahPeserta <= 0) {
                tampilkanAlert(Alert.AlertType.WARNING, "Jumlah Peserta Tidak Valid",
                        "Jumlah peserta minimal 1 orang.");
                return;
            }
        } catch (NumberFormatException ex) {
            tampilkanAlert(Alert.AlertType.WARNING, "Format Angka Salah",
                    "Kolom jumlah peserta harus diisi dengan angka.");
            return;
        }

        try {
            JadwalInsidental pengajuanBaru = new JadwalInsidental(
                    ruangan,
                    userLogin,
                    kegiatan,
                    tanggal,
                    mulai,
                    selesai,
                    jumlahPeserta,
                    keperluan,
                    formPanel.getIdJadwalAsal()
            );

            manager.ajukanPeminjaman(pengajuanBaru);
            formPanel.resetForm();
            mainView.getAvailabilityPanel().tampilkanPanduan();
            muatUlangTabelSesuaiFilter();

            tampilkanAlert(Alert.AlertType.INFORMATION, "Pengajuan Berhasil",
                    "Jadwal berhasil dicatat dengan ID: " + pengajuanBaru.getIdJadwal() +
                    "\nStatus saat ini: " + pengajuanBaru.getStatus());

        } catch (JadwalBentrokException | KapasitasException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Pengajuan Ditolak Sistem", ex.getMessage());
        }
    }

    private void tanganiPilihPindahJadwal() {
        Jadwal terpilih = tablePanel.getSelectedJadwal();
        if (terpilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Belum Memilih Jadwal",
                    "Pilih baris jadwal kuliah pada tabel yang ingin diajukan pindah terlebih dahulu.");
            return;
        }

        if (terpilih.getKegiatan().toLowerCase().contains("sains data")) {
            tampilkanAlert(Alert.AlertType.ERROR, "Akses Ditolak",
                    "Jadwal milik program studi S-1 Sains Data terkunci dan tidak dapat dipindahkan.");
            return;
        }

        String status = terpilih.getStatus();
        if ("Ditolak".equalsIgnoreCase(status) ||
                "Dipindahkan".equalsIgnoreCase(status) ||
                "Selesai".equalsIgnoreCase(status)) {
            tampilkanAlert(Alert.AlertType.WARNING, "Status Tidak Memenuhi Syarat",
                    "Hanya jadwal aktif yang dapat diajukan perpindahan.");
            return;
        }

        formPanel.isiFormPindahJadwal(terpilih);
        tampilkanAlert(Alert.AlertType.INFORMATION, "Mode Pindah Jadwal Aktif",
                "Data jadwal " + terpilih.getIdJadwal() + " telah dimuat ke formulir.\n" +
                "Silakan tentukan tanggal, jam, atau ruangan pengganti lalu klik 'Ajukan Peminjaman'.");
    }

    private void tanganiPersetujuan(boolean disetujui) {
        Jadwal terpilih = tablePanel.getSelectedJadwal();
        if (terpilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Belum Memilih Pengajuan",
                    "Pilih baris jadwal pada tabel terlebih dahulu.");
            return;
        }

        try {
            if (disetujui) {
                boolean setuju = konfirmasi("Setujui pengajuan?", terpilih.getIdJadwal() + " · "
                        + terpilih.getKegiatan() + "\n" + terpilih.getRuangan().getKodeRuang()
                        + " · " + terpilih.getTanggal(), "Setujui", false);
                if (setuju) {
                    manager.prosesPersetujuan(terpilih.getIdJadwal(), true, "Disetujui oleh Admin");
                    muatUlangTabelSesuaiFilter();
                    tampilkanAlert(Alert.AlertType.INFORMATION, "Pengajuan Disetujui",
                            "Jadwal " + terpilih.getIdJadwal() + " telah berstatus Terjadwal.");
                }
            } else {
                VBox kontenAlasan = new VBox(8);
                Label labelAlasan = new Label("Alasan penolakan");
                labelAlasan.setStyle("-fx-text-fill: #0F172A; -fx-font-weight: bold;");
                Label petunjuk = new Label("Alasan ini akan tersimpan pada riwayat peminjaman.");
                petunjuk.setWrapText(true);
                petunjuk.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
                TextArea areaAlasan = new TextArea();
                areaAlasan.setPromptText("Contoh: Ruangan digunakan untuk agenda fakultas pada waktu tersebut.");
                areaAlasan.setWrapText(true);
                areaAlasan.setPrefRowCount(4);
                kontenAlasan.getChildren().addAll(labelAlasan, petunjuk, areaAlasan);
                ModernDialog dialogAlasan = new ModernDialog(pemilikDialog(),
                        "Tolak pengajuan " + terpilih.getIdJadwal(), "TINDAKAN ADMIN", kontenAlasan,
                        ModernDialog.Tone.WARNING, 540,
                        ModernDialog.Action.secondary("batal", "Kembali"),
                        ModernDialog.Action.danger("tolak", "Tolak Pengajuan"));
                if ("tolak".equals(dialogAlasan.open())) {
                    String alasan = areaAlasan.getText().trim();
                    if (alasan.isEmpty()) {
                        tampilkanAlert(Alert.AlertType.WARNING, "Alasan Belum Diisi",
                                "Tuliskan alasan agar pemohon mengetahui mengapa pengajuannya ditolak.");
                        return;
                    }
                    manager.prosesPersetujuan(terpilih.getIdJadwal(), false, alasan);
                    muatUlangTabelSesuaiFilter();
                    tampilkanAlert(Alert.AlertType.INFORMATION, "Pengajuan Ditolak",
                            "Pengajuan " + terpilih.getIdJadwal() + " telah ditolak.");
                }
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Memproses Pengajuan", ex.getMessage());
        }
    }

    private void tanganiBatalkanJadwal() {
        Jadwal terpilih = tablePanel.getSelectedJadwal();
        if (terpilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Belum Memilih Jadwal",
                    "Pilih baris jadwal pada tabel yang akan dibatalkan.");
            return;
        }

        boolean batal = konfirmasi("Batalkan jadwal?", terpilih.getIdJadwal() + " · "
                + terpilih.getRuangan().getKodeRuang()
                + "\nRuangan akan kembali tersedia setelah jadwal dibatalkan.", "Batalkan Jadwal", true);
        if (batal) {
            try {
                manager.batalkanJadwal(terpilih.getIdJadwal(), userLogin);
                muatUlangTabelSesuaiFilter();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Jadwal Dibatalkan",
                        "Jadwal " + terpilih.getIdJadwal() + " berhasil dibatalkan.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                tampilkanAlert(Alert.AlertType.ERROR, "Pembatalan Gagal", ex.getMessage());
            }
        }
    }

    private void tanganiGenerateSemesterBaru() {
        final File[] fileCsvTerpilih = new File[1];
        Button btnPilihCsv = new Button("Pilih file CSV…");
        Label lblNamaFile = new Label("Template aktif: data/jadwal_tetap.csv (bawaan)");
        lblNamaFile.setStyle("-fx-text-fill: #475569; -fx-font-size: 11px;");
        DatePicker dpMulai = new DatePicker(LocalDate.now());
        DatePicker dpSelesai = new DatePicker(LocalDate.now().plusWeeks(16));
        TextField txtJumlahPekan = new TextField("16");
        dpMulai.setMaxWidth(Double.MAX_VALUE);
        dpSelesai.setMaxWidth(Double.MAX_VALUE);
        txtJumlahPekan.setMaxWidth(Double.MAX_VALUE);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(4, 0, 4, 0));
        aturKolomGrid(grid, 165);

        grid.add(new Label("File Template CSV:"), 0, 0);
        grid.add(new VBox(4, btnPilihCsv, lblNamaFile), 1, 0);
        grid.add(new Label("Tanggal Mulai Semester:"), 0, 1);
        grid.add(dpMulai, 1, 1);
        grid.add(new Label("Tanggal Akhir Semester:"), 0, 2);
        grid.add(dpSelesai, 1, 2);
        grid.add(new Label("Jumlah Pekan:"), 0, 3);
        grid.add(txtJumlahPekan, 1, 3);

        for (int i = 0; i < grid.getChildren().size(); i++) {
            javafx.scene.Node node = grid.getChildren().get(i);
            if (node instanceof Label label) {
                label.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-font-weight: bold;");
            }
        }
        ModernDialog dialog = new ModernDialog(pemilikDialog(), "Generate semester baru",
                "JADWAL KULIAH · SEMESTER", grid, ModernDialog.Tone.NEUTRAL, 600,
                ModernDialog.Action.secondary("batal", "Batal"),
                ModernDialog.Action.primary("generate", "Proses Generate"));
        btnPilihCsv.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Pilih File CSV Jadwal Tetap");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("File CSV (*.csv)", "*.csv")
            );
            File dipilih = chooser.showOpenDialog(dialog);
            if (dipilih != null) {
                fileCsvTerpilih[0] = dipilih;
                lblNamaFile.setText("File dipilih: " + dipilih.getName());
            }
        });

        if (!"generate".equals(dialog.open())) return;
        try {
            LocalDate tglMulai = dpMulai.getValue();
            LocalDate tglSelesai = dpSelesai.getValue();
            int jumlahPekan = Integer.parseInt(txtJumlahPekan.getText().trim());

            manager.terapkanSemesterBaru(fileCsvTerpilih[0], tglMulai, tglSelesai, jumlahPekan);
            tablePanel.resetFilter();
            muatUlangTabelSesuaiFilter();

            tampilkanAlert(Alert.AlertType.INFORMATION, "Semester Baru Berhasil Diterapkan",
                    "Jadwal semester sebelumnya telah diarsipkan di folder data/ " +
                    "dan jadwal kuliah semester baru berhasil dibangkitkan.");
        } catch (NumberFormatException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Input Tidak Valid",
                    "Jumlah pekan harus berupa angka bulat positif.");
        } catch (IllegalArgumentException | IOException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Generate Semester Baru", ex.getMessage());
        }
    }

    private void tampilkanAlert(Alert.AlertType tipe, String judul, String pesan) {
        ModernDialog.Tone tone;
        if (tipe == Alert.AlertType.ERROR) tone = ModernDialog.Tone.ERROR;
        else if (tipe == Alert.AlertType.WARNING) tone = ModernDialog.Tone.WARNING;
        else if (tipe == Alert.AlertType.CONFIRMATION) tone = ModernDialog.Tone.CONFIRMATION;
        else if (tipe == Alert.AlertType.INFORMATION && judul != null
                && (judul.toLowerCase().contains("berhasil") || judul.toLowerCase().contains("disetujui")
                || judul.toLowerCase().contains("dihapus") || judul.toLowerCase().contains("dibatalkan"))) {
            tone = ModernDialog.Tone.SUCCESS;
        } else tone = ModernDialog.Tone.INFO;

        Label isi = new Label(pesan == null ? "" : pesan);
        isi.setWrapText(true);
        isi.setStyle("-fx-text-fill: #334155; -fx-font-size: 13px; -fx-line-spacing: 3px;");
        VBox konten = new VBox(8, isi);
        ModernDialog dialog = new ModernDialog(pemilikDialog(), judul, "SIRUANG · PEMBERITAHUAN",
                konten, tone, 500, ModernDialog.Action.primary("tutup", "Tutup"));
        dialog.open();
    }

    private boolean konfirmasi(String judul, String pesan, String labelAksi, boolean berbahaya) {
        Label isi = new Label(pesan == null ? "" : pesan);
        isi.setWrapText(true);
        isi.setStyle("-fx-text-fill: #334155; -fx-font-size: 13px; -fx-line-spacing: 3px;");
        VBox konten = new VBox(8, isi);
        ModernDialog.Action aksi = berbahaya
                ? ModernDialog.Action.danger("konfirmasi", labelAksi)
                : ModernDialog.Action.primary("konfirmasi", labelAksi);
        ModernDialog dialog = new ModernDialog(pemilikDialog(), judul, "MOHON KONFIRMASI",
                konten, berbahaya ? ModernDialog.Tone.WARNING : ModernDialog.Tone.CONFIRMATION,
                500, ModernDialog.Action.secondary("batal", "Kembali"), aksi);
        return "konfirmasi".equals(dialog.open());
    }

    private void aturKolomGrid(GridPane grid, double lebarLabel) {
        ColumnConstraints kolomLabel = new ColumnConstraints(lebarLabel, lebarLabel, lebarLabel);
        ColumnConstraints kolomIsi = new ColumnConstraints();
        kolomIsi.setHgrow(Priority.ALWAYS);
        kolomIsi.setFillWidth(true);
        grid.getColumnConstraints().setAll(kolomLabel, kolomIsi);
        grid.setMaxWidth(Double.MAX_VALUE);
    }

    private Window pemilikDialog() {
        return mainView.getScene() == null ? null : mainView.getScene().getWindow();
    }
}
