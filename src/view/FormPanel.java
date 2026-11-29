package view;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DateCell;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Jadwal;
import model.Pengguna;
import model.Ruangan;

public class FormPanel extends VBox {
    private final ComboBox<Ruangan> cbRuangan;
    private final Label lblInfoRuangan;
    private final ComboBox<String> cbKeperluan;
    private final TextField txtKegiatan;
    private final DatePicker dpTanggal;
    private final ComboBox<LocalTime> cbJamMulai;
    private final ComboBox<LocalTime> cbJamSelesai;
    private final TextField txtJumlahPeserta;
    private final Button btnCekRuangKosong;
    private final Button btnAjukan;
    private final Button btnBatalPindah;
    private final Label lblMode;
    private final HBox boxMode;

    private String idJadwalAsal = "-";

    public FormPanel(Pengguna userLogin) {
        setPrefWidth(345);
        setMinWidth(320);
        setSpacing(9);
        setPadding(new Insets(16));
        setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-radius: 10;"
        );

        Label lblHeader = new Label("Formulir Peminjaman Ruang");
        lblHeader.setFont(Font.font("System", FontWeight.BOLD, 16));
        lblHeader.setStyle("-fx-text-fill: #0F172A;");

        VBox boxUser = new VBox(2);
        boxUser.setPadding(new Insets(8, 10, 8, 10));
        boxUser.setStyle(
                "-fx-background-color: #F8FAFC;" +
                "-fx-border-color: #E2E8F0;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;"
        );
        Label lblPeminjam = new Label("Peminjam: " + userLogin.getNama());
        lblPeminjam.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        lblPeminjam.setStyle("-fx-text-fill: #1E293B;");

        Label lblPeran = new Label("Peran: " + userLogin.getPeran() + " (Maks. " + userLogin.getMaksimalDurasiJam() + " jam)");
        lblPeran.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        boxUser.getChildren().addAll(lblPeminjam, lblPeran);

        boxMode = new HBox(8);
        boxMode.setAlignment(Pos.CENTER_LEFT);
        boxMode.setPadding(new Insets(7, 10, 7, 10));
        boxMode.setStyle(
                "-fx-background-color: #EFF6FF;" +
                "-fx-border-color: #BFDBFE;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;"
        );

        lblMode = new Label("Mode: Peminjaman Ruangan Baru");
        lblMode.setFont(Font.font("System", FontWeight.SEMI_BOLD, 11));
        lblMode.setStyle("-fx-text-fill: #1D4ED8;");
        lblMode.setWrapText(true);
        HBox.setHgrow(lblMode, Priority.ALWAYS);

        btnBatalPindah = new Button("Batal Pindah");
        btnBatalPindah.setVisible(false);
        btnBatalPindah.setManaged(false);
        btnBatalPindah.setStyle(
                "-fx-background-color: #DC2626;" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 4;" +
                "-fx-cursor: hand;"
        );
        btnBatalPindah.setOnAction(e -> resetModePindah());
        boxMode.getChildren().addAll(lblMode, btnBatalPindah);

        cbRuangan = new ComboBox<>();
        cbRuangan.setPromptText("Pilih Ruangan FATISDA...");
        cbRuangan.setMaxWidth(Double.MAX_VALUE);
        lblInfoRuangan = new Label("Pilih ruang untuk melihat kapasitas dan fasilitas.");
        lblInfoRuangan.setWrapText(true);
        lblInfoRuangan.setStyle("-fx-background-color: #F8FAFC; -fx-text-fill: #475569; -fx-font-size: 10px; -fx-padding: 7; -fx-background-radius: 5;");
        cbRuangan.setOnAction(e -> perbaruiInfoRuangan());

        cbKeperluan = new ComboBox<>();
        cbKeperluan.getItems().addAll(
                "Kuliah Pengganti",
                "Rapat Organisasi (BEM/HIMA)",
                "Kegiatan / Seminar Organisasi"
        );
        cbKeperluan.setValue("Kuliah Pengganti");
        cbKeperluan.setMaxWidth(Double.MAX_VALUE);

        txtKegiatan = new TextField();
        txtKegiatan.setPromptText("Nama Mata Kuliah / Acara Kegiatan");

        dpTanggal = new DatePicker(LocalDate.now());
        dpTanggal.setMaxWidth(Double.MAX_VALUE);
        dpTanggal.setShowWeekNumbers(false);
        dpTanggal.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate tanggal, boolean kosong) {
                super.updateItem(tanggal, kosong);
                boolean lewat = !kosong && tanggal.isBefore(LocalDate.now());
                setDisable(lewat);
                if (lewat) {
                    setStyle("-fx-text-fill: #CBD5E1;");
                } else {
                    setStyle("");
                }
            }
        });

        cbJamMulai = new ComboBox<>();
        cbJamSelesai = new ComboBox<>();
        isiPilihanWaktu();
        cbJamMulai.setValue(LocalTime.of(7, 30));
        cbJamSelesai.setValue(LocalTime.of(9, 15));
        cbJamMulai.setMaxWidth(Double.MAX_VALUE);
        cbJamSelesai.setMaxWidth(Double.MAX_VALUE);

        VBox boxMulai = new VBox(3, buatLabelField("Jam Mulai"), cbJamMulai);
        VBox boxSelesai = new VBox(3, buatLabelField("Jam Selesai"), cbJamSelesai);
        HBox.setHgrow(boxMulai, Priority.ALWAYS);
        HBox.setHgrow(boxSelesai, Priority.ALWAYS);
        HBox rowWaktu = new HBox(10, boxMulai, boxSelesai);

        txtJumlahPeserta = new TextField();
        txtJumlahPeserta.setPromptText("Contoh: 35 peserta");

        btnCekRuangKosong = new Button("Cek Ruang Kosong");
        btnCekRuangKosong.setMaxWidth(Double.MAX_VALUE);
        btnCekRuangKosong.setPrefHeight(34);
        btnCekRuangKosong.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        btnCekRuangKosong.setStyle(
                "-fx-background-color: #F1F5F9;" +
                "-fx-text-fill: #0F172A;" +
                "-fx-border-color: #94A3B8;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );

        btnAjukan = new Button("Ajukan Peminjaman");
        btnAjukan.setMaxWidth(Double.MAX_VALUE);
        btnAjukan.setPrefHeight(36);
        btnAjukan.setFont(Font.font("System", FontWeight.BOLD, 12));
        btnAjukan.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );

        getChildren().addAll(
                lblHeader,
                new Separator(),
                boxUser,
                boxMode,
                buatLabelField("Ruangan"),
                cbRuangan,
                lblInfoRuangan,
                buatLabelField("Keperluan"),
                cbKeperluan,
                buatLabelField("Nama Kegiatan / Mata Kuliah"),
                txtKegiatan,
                buatLabelField("Tanggal Peminjaman"),
                dpTanggal,
                rowWaktu,
                buatLabelField("Jumlah Peserta"),
                txtJumlahPeserta,
                btnCekRuangKosong,
                btnAjukan
        );
    }

    private Label buatLabelField(String teks) {
        Label label = new Label(teks);
        label.setFont(Font.font("System", FontWeight.SEMI_BOLD, 11));
        label.setStyle("-fx-text-fill: #334155;");
        return label;
    }

    private void isiPilihanWaktu() {
        LocalTime waktu = LocalTime.of(7, 0);
        LocalTime batas = LocalTime.of(20, 30);
        while (!waktu.isAfter(batas)) {
            cbJamMulai.getItems().add(waktu);
            cbJamSelesai.getItems().add(waktu);
            waktu = waktu.plusMinutes(5);
        }
    }

    public void setDaftarRuangan(List<Ruangan> daftar) {
        List<Ruangan> dapatDipinjam = daftar.stream()
                .filter(Ruangan::bolehDipinjam)
                .toList();
        cbRuangan.getItems().setAll(dapatDipinjam);
        if (!dapatDipinjam.isEmpty()) {
            cbRuangan.getSelectionModel().selectFirst();
        }
        perbaruiInfoRuangan();
    }

    private void perbaruiInfoRuangan() {
        Ruangan ruang = cbRuangan.getValue();
        if (ruang == null) {
            lblInfoRuangan.setText("Pilih ruang untuk melihat kapasitas dan fasilitas.");
            return;
        }
        String fasilitas = ruang.getDetailFasilitas();
        if (fasilitas == null || fasilitas.isBlank() || "-".equals(fasilitas.trim())) {
            fasilitas = "Belum ada informasi fasilitas khusus.";
        }
        lblInfoRuangan.setText("Kapasitas " + ruang.getKapasitas() + " orang  •  "
                + ruang.getJenisRuangan() + "\nFasilitas: " + fasilitas);
    }

    public void setRuanganTerpilih(Ruangan ruangan) {
        if (ruangan == null) {
            return;
        }
        for (Ruangan item : cbRuangan.getItems()) {
            if (item.getKodeRuang().equalsIgnoreCase(ruangan.getKodeRuang())) {
                cbRuangan.setValue(item);
                return;
            }
        }
    }

    public void isiFormPindahJadwal(Jadwal jadwalAsal) {
        this.idJadwalAsal = jadwalAsal.getIdJadwal();
        lblMode.setText("Mode: Pindah Jadwal Kuliah [Ref: " + jadwalAsal.getIdJadwal() + "]");
        lblMode.setStyle("-fx-text-fill: #92400E;");
        boxMode.setStyle(
                "-fx-background-color: #FEF3C7;" +
                "-fx-border-color: #F59E0B;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;"
        );
        btnBatalPindah.setVisible(true);
        btnBatalPindah.setManaged(true);

        cbKeperluan.setValue("Kuliah Pengganti");
        txtKegiatan.setText(jadwalAsal.getKegiatan());
        dpTanggal.setValue(jadwalAsal.getTanggal());
        cbJamMulai.setValue(jadwalAsal.getJamMulai());
        cbJamSelesai.setValue(jadwalAsal.getJamSelesai());
        txtJumlahPeserta.setText(String.valueOf(jadwalAsal.getJumlahPeserta()));
        setRuanganTerpilih(jadwalAsal.getRuangan());
    }

    public void resetModePindah() {
        this.idJadwalAsal = "-";
        lblMode.setText("Mode: Peminjaman Ruangan Baru");
        lblMode.setStyle("-fx-text-fill: #1D4ED8;");
        boxMode.setStyle(
                "-fx-background-color: #EFF6FF;" +
                "-fx-border-color: #BFDBFE;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;"
        );
        btnBatalPindah.setVisible(false);
        btnBatalPindah.setManaged(false);
    }

    public void resetForm() {
        resetModePindah();
        txtKegiatan.clear();
        txtJumlahPeserta.clear();
        dpTanggal.setValue(LocalDate.now());
        cbKeperluan.setValue("Kuliah Pengganti");
    }

    public String getIdJadwalAsal() {
        return idJadwalAsal;
    }

    public Ruangan getRuanganTerpilih() {
        return cbRuangan.getValue();
    }

    public String getKegiatan() {
        return txtKegiatan.getText() == null ? "" : txtKegiatan.getText().trim();
    }

    public String getKeperluan() {
        return cbKeperluan.getValue();
    }

    public LocalDate getTanggal() {
        return dpTanggal.getValue();
    }

    public LocalTime getJamMulai() {
        return cbJamMulai.getValue();
    }

    public LocalTime getJamSelesai() {
        return cbJamSelesai.getValue();
    }

    public String getJumlahPesertaText() {
        return txtJumlahPeserta.getText() == null ? "" : txtJumlahPeserta.getText().trim();
    }

    public int getJumlahPeserta() {
        return Integer.parseInt(getJumlahPesertaText());
    }

    public Button getBtnAjukan() {
        return btnAjukan;
    }

    public Button getBtnCekRuangKosong() {
        return btnCekRuangKosong;
    }
}
