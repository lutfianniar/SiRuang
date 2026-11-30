package view;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.JadwalTetap;
import model.Pengguna;
import model.Ruangan;

/** Panel admin untuk mengelola template jadwal berulang per program studi. */
public class JadwalTetapPanel extends VBox {
    private final ComboBox<String> cbFilterProdi = new ComboBox<>();
    private final ComboBox<String> cbProdi = new ComboBox<>();
    private final ComboBox<DayOfWeek> cbHari = new ComboBox<>();
    private final ComboBox<LocalTime> cbMulai = new ComboBox<>();
    private final ComboBox<LocalTime> cbSelesai = new ComboBox<>();
    private final ComboBox<Ruangan> cbRuangan = new ComboBox<>();
    private final ComboBox<Pengguna> cbDosen = new ComboBox<>();
    private final TextField txtMataKuliah = new TextField();
    private final TextField txtSemester = new TextField();
    private final TextField txtKelas = new TextField();
    private final CheckBox chkPraktikum = new CheckBox("Praktikum");
    private final CheckBox chkTerapkanAktif = new CheckBox("Buat pertemuan untuk semester aktif");
    private final Button btnTambah = new Button("Simpan Template");
    private final Button btnHapus = new Button("Hapus Template");
    private final Button btnImpor = new Button("Impor CSV Prodi");
    private final TableView<JadwalTetap> tabel = new TableView<>();
    private List<JadwalTetap> semuaTemplate = List.of();

    public JadwalTetapPanel() {
        setSpacing(16);
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #F1F5F9;");

        Label judul = new Label("Kelola Jadwal");
        judul.setFont(Font.font("System", FontWeight.BOLD, 23));
        judul.setStyle("-fx-text-fill: #0F172A;");
        Label intro = new Label("Kelola jadwal berulang per program studi dan terapkan ke semester aktif.");
        intro.setWrapText(true);
        intro.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");

        cbFilterProdi.getItems().add("Semua");
        cbFilterProdi.setValue("Semua");
        cbFilterProdi.setPromptText("Filter prodi");
        cbFilterProdi.setPrefWidth(200);
        cbFilterProdi.setOnAction(e -> filterTemplate());

        cbProdi.setPromptText("Program studi");
        cbHari.setItems(FXCollections.observableArrayList(DayOfWeek.values()));
        cbHari.setValue(DayOfWeek.MONDAY);
        cbHari.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(DayOfWeek item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("id-ID")));
            }
        });
        cbHari.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(DayOfWeek item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("id-ID")));
            }
        });
        LocalTime waktu = LocalTime.of(7, 0);
        while (!waktu.isAfter(LocalTime.of(20, 30))) {
            cbMulai.getItems().add(waktu);
            cbSelesai.getItems().add(waktu);
            waktu = waktu.plusMinutes(5);
        }
        cbMulai.setValue(LocalTime.of(7, 30));
        cbSelesai.setValue(LocalTime.of(9, 15));
        cbRuangan.setPromptText("Pilih ruangan");
        cbDosen.setPromptText("Pilih dosen pengampu");
        txtMataKuliah.setPromptText("Nama mata kuliah");
        txtSemester.setPromptText("Contoh: 3");
        txtKelas.setPromptText("Contoh: A");
        chkTerapkanAktif.setStyle("-fx-text-fill: #334155; -fx-font-size: 11px;");

        FlowPane fields = new FlowPane();
        fields.setHgap(12);
        fields.setVgap(10);
        fields.getChildren().addAll(
                buatField("Program studi", cbProdi, 190),
                buatField("Hari", cbHari, 150),
                buatField("Jam mulai", cbMulai, 130),
                buatField("Jam selesai", cbSelesai, 130),
                buatField("Ruangan", cbRuangan, 210),
                buatField("Dosen pengampu", cbDosen, 220),
                buatField("Mata kuliah", txtMataKuliah, 250),
                buatField("Semester", txtSemester, 110),
                buatField("Kelas", txtKelas, 110),
                chkPraktikum
        );
        chkPraktikum.setPadding(new Insets(21, 4, 0, 4));

        btnTambah.setStyle(gayaTombolUtama());
        btnHapus.setStyle(gayaTombolSekunder());
        btnImpor.setStyle(gayaTombolSekunder());
        HBox aksi = new HBox(10, btnTambah, btnHapus, btnImpor, chkTerapkanAktif);
        aksi.setAlignment(Pos.CENTER_LEFT);
        aksi.setPadding(new Insets(12, 0, 0, 0));
        aksi.setSpacing(10);

        VBox form = new VBox(12, new Label("Tambah template jadwal"), fields, aksi);
        ((Label) form.getChildren().get(0)).setFont(Font.font("System", FontWeight.BOLD, 15));
        ((Label) form.getChildren().get(0)).setStyle("-fx-text-fill: #0F172A;");
        form.setPadding(new Insets(18));
        form.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");

        siapkanTabel();
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox headerTabel = new HBox(10, new Label("Daftar template"), spacer, cbFilterProdi);
        headerTabel.setAlignment(Pos.CENTER_LEFT);
        ((Label) headerTabel.getChildren().get(0)).setFont(Font.font("System", FontWeight.BOLD, 15));
        ((Label) headerTabel.getChildren().get(0)).setStyle("-fx-text-fill: #0F172A;");
        VBox daftar = new VBox(12, headerTabel, tabel);
        daftar.setPadding(new Insets(18));
        daftar.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");
        VBox.setVgrow(tabel, Priority.ALWAYS);
        tabel.setPrefHeight(380);
        getChildren().addAll(judul, intro, form, daftar);
    }

    private void siapkanTabel() {
        TableColumn<JadwalTetap, String> prodi = new TableColumn<>("Prodi");
        prodi.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getProdi()));
        TableColumn<JadwalTetap, String> hari = new TableColumn<>("Hari");
        hari.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getHari().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("id-ID"))));
        TableColumn<JadwalTetap, String> jam = new TableColumn<>("Waktu");
        jam.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getJamMulai() + "–" + data.getValue().getJamSelesai()));
        TableColumn<JadwalTetap, String> ruang = new TableColumn<>("Ruang");
        ruang.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRuangan().getKodeRuang()));
        TableColumn<JadwalTetap, String> matkul = new TableColumn<>("Mata kuliah");
        matkul.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getKegiatan()));
        TableColumn<JadwalTetap, String> semester = new TableColumn<>("Semester");
        semester.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                String.valueOf(data.getValue().getSemester())));
        TableColumn<JadwalTetap, String> kelas = new TableColumn<>("Kelas");
        kelas.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getKelas()));
        TableColumn<JadwalTetap, String> dosen = new TableColumn<>("Dosen");
        dosen.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getPeminjam().getNama()));
        prodi.setPrefWidth(125);
        hari.setPrefWidth(85);
        jam.setPrefWidth(115);
        ruang.setPrefWidth(100);
        matkul.setPrefWidth(250);
        semester.setPrefWidth(90);
        kelas.setPrefWidth(85);
        dosen.setPrefWidth(200);
        tabel.getColumns().setAll(List.of(prodi, hari, jam, ruang, matkul, semester, kelas, dosen));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada template jadwal."));
    }

    private VBox buatField(String judul, javafx.scene.control.Control kontrol, double lebar) {
        Label label = new Label(judul);
        label.setStyle("-fx-text-fill: #475569; -fx-font-size: 11px; -fx-font-weight: bold;");
        kontrol.setPrefWidth(lebar);
        VBox field = new VBox(5, label, kontrol);
        field.setPrefWidth(lebar);
        return field;
    }

    public void setPilihan(List<String> prodi, List<Ruangan> ruangan, List<Pengguna> dosen) {
        String prodiAktif = cbProdi.getValue();
        String filterAktif = cbFilterProdi.getValue();
        cbProdi.getItems().setAll(prodi);
        cbFilterProdi.getItems().setAll("Semua");
        cbFilterProdi.getItems().addAll(prodi);
        cbProdi.setValue(prodi.contains(prodiAktif) ? prodiAktif : (prodi.isEmpty() ? null : prodi.get(0)));
        cbFilterProdi.setValue(cbFilterProdi.getItems().contains(filterAktif) ? filterAktif : "Semua");
        cbRuangan.getItems().setAll(ruangan);
        cbDosen.getItems().setAll(dosen);
        if (cbRuangan.getValue() == null && !ruangan.isEmpty()) cbRuangan.getSelectionModel().selectFirst();
        if (cbDosen.getValue() == null && !dosen.isEmpty()) cbDosen.getSelectionModel().selectFirst();
    }

    public void setTemplates(List<JadwalTetap> templates) {
        semuaTemplate = List.copyOf(templates);
        terapkanFilter();
    }

    private void terapkanFilter() {
        List<JadwalTetap> hasil = semuaTemplate;
        String filter = cbFilterProdi.getValue();
        if (filter != null && !"Semua".equalsIgnoreCase(filter)) {
            hasil = semuaTemplate.stream().filter(t -> t.getProdi().equalsIgnoreCase(filter)).toList();
        }
        tabel.getItems().setAll(hasil);
    }

    public JadwalTetap buatTemplateDariForm() {
        if (cbProdi.getValue() == null || cbHari.getValue() == null || cbMulai.getValue() == null
                || cbSelesai.getValue() == null || cbRuangan.getValue() == null || cbDosen.getValue() == null) {
            throw new IllegalArgumentException("Lengkapi prodi, hari, waktu, ruangan, dan dosen.");
        }
        int semester;
        try {
            semester = Integer.parseInt(txtSemester.getText().trim());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Semester harus berupa angka.");
        }
        if (txtMataKuliah.getText() == null || txtMataKuliah.getText().isBlank()
                || txtKelas.getText() == null || txtKelas.getText().isBlank()) {
            throw new IllegalArgumentException("Isi mata kuliah dan kelas.");
        }
        return JadwalTetap.buatTemplate(cbRuangan.getValue(), cbDosen.getValue(),
                txtMataKuliah.getText().trim(), cbHari.getValue(), cbMulai.getValue(), cbSelesai.getValue(),
                semester, txtKelas.getText().trim(), chkPraktikum.isSelected(), cbProdi.getValue());
    }

    public boolean isTerapkanKeSemesterAktif() { return chkTerapkanAktif.isSelected(); }
    public String getProdiTerpilih() { return cbProdi.getValue(); }
    public JadwalTetap getTemplateTerpilih() { return tabel.getSelectionModel().getSelectedItem(); }
    public Button getBtnTambah() { return btnTambah; }
    public Button getBtnHapus() { return btnHapus; }
    public Button getBtnImpor() { return btnImpor; }

    private void filterTemplate() {
        terapkanFilter();
    }

    private String gayaTombolUtama() {
        return "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 14; -fx-cursor: hand;";
    }

    private String gayaTombolSekunder() {
        return "-fx-background-color: #FFFFFF; -fx-text-fill: #334155; -fx-border-color: #CBD5E1; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 9 14; -fx-cursor: hand;";
    }
}
