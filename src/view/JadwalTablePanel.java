package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Jadwal;
import model.JadwalTetap;

public class JadwalTablePanel extends VBox {
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String SEMUA_PRODI = "Semua Prodi";
    private static final String SEMUA_SEMESTER = "Semua Semester";
    private static final String SEMUA_KELAS = "Semua Kelas";

    private final TextField txtKeyword;
    private final DatePicker dpFilterTanggal;
    private final ComboBox<String> cbFilterProdi;
    private final ComboBox<String> cbFilterSemester;
    private final ComboBox<String> cbFilterKelas;
    private final ComboBox<String> cbFilterStatus;
    private final Button btnCari;
    private final Button btnResetFilter;
    private final Label lblInfoJumlah;

    private final TableView<Jadwal> tableJadwal;
    private final ObservableList<Jadwal> dataTabel;
    private List<Jadwal> cacheHasilFilter = new ArrayList<>();
    private boolean sedangMemperbaruiOpsi = false;

    private Button btnSetujui;
    private Button btnTolak;
    private Button btnBatalkan;
    private Button btnGenerateSemester;
    private Button btnPindahJadwal;

    public JadwalTablePanel(boolean isAdmin) {
        setSpacing(12);
        setPadding(new Insets(16));
        setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-radius: 10;"
        );

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label lblJudul = new Label("Daftar Jadwal & Peminjaman Ruangan");
        lblJudul.setFont(Font.font("System", FontWeight.BOLD, 16));
        lblJudul.setStyle("-fx-text-fill: #0F172A;");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        lblInfoJumlah = new Label("Menampilkan 0 jadwal");
        lblInfoJumlah.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        headerRow.getChildren().addAll(lblJudul, headerSpacer, lblInfoJumlah);

        // Baris Filter 1: Pencarian Teks & Tanggal
        HBox searchRow = new HBox(8);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        txtKeyword = new TextField();
        txtKeyword.setPromptText("Cari mata kuliah, dosen, ruangan, atau ID jadwal...");
        HBox.setHgrow(txtKeyword, Priority.ALWAYS);

        dpFilterTanggal = new DatePicker();
        dpFilterTanggal.setPromptText("Filter Tanggal");
        dpFilterTanggal.setPrefWidth(155);

        btnCari = new Button("Cari");
        btnCari.setStyle(
                "-fx-background-color: #0F172A;" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 6 16 6 16;" +
                "-fx-cursor: hand;"
        );

        btnResetFilter = new Button("Reset");
        btnResetFilter.setStyle(
                "-fx-background-color: #E2E8F0;" +
                "-fx-text-fill: #334155;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 6 14 6 14;" +
                "-fx-cursor: hand;"
        );

        searchRow.getChildren().addAll(txtKeyword, dpFilterTanggal, btnCari, btnResetFilter);

        // Baris Filter 2: Dropdown Prodi, Semester, Kelas, dan Status
        HBox dropdownRow = new HBox(8);
        dropdownRow.setAlignment(Pos.CENTER_LEFT);

        cbFilterProdi = new ComboBox<>();
        cbFilterProdi.getItems().addAll(SEMUA_PRODI, "Informatika", "Sains Data");
        cbFilterProdi.setValue(SEMUA_PRODI);
        cbFilterProdi.setPrefWidth(165);
        cbFilterProdi.setOnAction(e -> {
            if (!sedangMemperbaruiOpsi) terapkanFilterLokal();
        });

        cbFilterSemester = new ComboBox<>();
        cbFilterSemester.getItems().add(SEMUA_SEMESTER);
        cbFilterSemester.setValue(SEMUA_SEMESTER);
        cbFilterSemester.setPrefWidth(160);
        cbFilterSemester.setOnAction(e -> {
            if (!sedangMemperbaruiOpsi) terapkanFilterLokal();
        });

        cbFilterKelas = new ComboBox<>();
        cbFilterKelas.getItems().add(SEMUA_KELAS);
        cbFilterKelas.setValue(SEMUA_KELAS);
        cbFilterKelas.setPrefWidth(145);
        cbFilterKelas.setOnAction(e -> {
            if (!sedangMemperbaruiOpsi) terapkanFilterLokal();
        });

        cbFilterStatus = new ComboBox<>();
        cbFilterStatus.getItems().addAll(
                "SEMUA",
                "Menunggu Persetujuan",
                "Terjadwal",
                "Berlangsung",
                "Selesai",
                "Ditolak",
                "Dipindahkan"
        );
        cbFilterStatus.setValue("SEMUA");
        cbFilterStatus.setPrefWidth(185);

        dropdownRow.getChildren().addAll(cbFilterProdi, cbFilterSemester, cbFilterKelas, cbFilterStatus);

        VBox filterContainer = new VBox(8, searchRow, dropdownRow);

        dataTabel = FXCollections.observableArrayList();
        tableJadwal = new TableView<>(dataTabel);
        tableJadwal.setPlaceholder(new Label("Tidak ada jadwal ruangan yang sesuai dengan filter."));
        VBox.setVgrow(tableJadwal, Priority.ALWAYS);

        TableColumn<Jadwal, String> colId = new TableColumn<>("ID");
        colId.setPrefWidth(78);
        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIdJadwal()));

        TableColumn<Jadwal, String> colTanggal = new TableColumn<>("Tanggal");
        colTanggal.setPrefWidth(95);
        colTanggal.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getTanggal().format(FORMAT_TANGGAL)
        ));

        TableColumn<Jadwal, String> colWaktu = new TableColumn<>("Waktu");
        colWaktu.setPrefWidth(105);
        colWaktu.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getJamMulai() + " - " + cell.getValue().getJamSelesai()
        ));

        TableColumn<Jadwal, String> colRuangan = new TableColumn<>("Ruangan");
        colRuangan.setPrefWidth(115);
        colRuangan.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getRuangan().getKodeRuang()
        ));

        TableColumn<Jadwal, String> colProdi = new TableColumn<>("Prodi");
        colProdi.setPrefWidth(125);
        colProdi.setCellValueFactory(cell -> new SimpleStringProperty(ambilProdiJadwal(cell.getValue())));
        colProdi.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String prodi, boolean empty) {
                super.updateItem(prodi, empty);
                if (empty || prodi == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label badge = new Label(prodi);
                badge.setPadding(new Insets(3, 8, 3, 8));
                badge.setStyle(buatStyleBadgeProdi(prodi));
                setGraphic(badge);
                setText(null);
            }
        });

        TableColumn<Jadwal, String> colKegiatan = new TableColumn<>("Mata Kuliah / Kegiatan");
        colKegiatan.setPrefWidth(220);
        colKegiatan.setCellValueFactory(cell -> {
            Jadwal j = cell.getValue();
            String info = j instanceof JadwalTetap ? "" : j.getInfoTambahan();
            if (info != null && !info.isBlank() && !"-".equals(info)) {
                return new SimpleStringProperty(j.getKegiatan() + " [" + info + "]");
            }
            return new SimpleStringProperty(j.getKegiatan());
        });

        TableColumn<Jadwal, String> colSemester = new TableColumn<>("Semester");
        colSemester.setPrefWidth(75);
        colSemester.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue() instanceof JadwalTetap tetap ? String.valueOf(tetap.getSemester()) : "—"));

        TableColumn<Jadwal, String> colKelas = new TableColumn<>("Kelas");
        colKelas.setPrefWidth(72);
        colKelas.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue() instanceof JadwalTetap tetap ? tetap.getKelas() : "—"));

        TableColumn<Jadwal, String> colPeminjam = new TableColumn<>("Peminjam / Pengampu");
        colPeminjam.setPrefWidth(165);
        colPeminjam.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPeminjam().getNama()
        ));

        TableColumn<Jadwal, String> colPeserta = new TableColumn<>("Peserta");
        colPeserta.setPrefWidth(65);
        colPeserta.setCellValueFactory(cell -> new SimpleStringProperty(
                String.valueOf(cell.getValue().getJumlahPeserta())
        ));

        TableColumn<Jadwal, String> colStatus = new TableColumn<>("Status");
        colStatus.setPrefWidth(150);
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label badge = new Label(status);
                badge.setPadding(new Insets(3, 8, 3, 8));
                badge.setStyle(buatStyleBadgeStatus(status));
                setGraphic(badge);
                setText(null);
            }
        });

        TableColumn<Jadwal, String> colCatatan = new TableColumn<>("Catatan Admin");
        colCatatan.setPrefWidth(165);
        colCatatan.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCatatanAdmin()));

        tableJadwal.getColumns().add(colId);
        tableJadwal.getColumns().add(colTanggal);
        tableJadwal.getColumns().add(colWaktu);
        tableJadwal.getColumns().add(colRuangan);
        tableJadwal.getColumns().add(colProdi);
        tableJadwal.getColumns().add(colKegiatan);
        tableJadwal.getColumns().add(colSemester);
        tableJadwal.getColumns().add(colKelas);
        tableJadwal.getColumns().add(colPeminjam);
        tableJadwal.getColumns().add(colPeserta);
        tableJadwal.getColumns().add(colStatus);
        tableJadwal.getColumns().add(colCatatan);

        HBox actionBar = new HBox(10);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        if (isAdmin) {
            btnSetujui = buatTombolAksi("Setujui Pengajuan", "#059669");
            btnTolak = buatTombolAksi("Tolak Pengajuan", "#DC2626");
            btnBatalkan = buatTombolAksi("Batalkan Jadwal", "#D97706");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            btnGenerateSemester = buatTombolAksi("Generate Semester Baru", "#4F46E5");

            actionBar.getChildren().addAll(
                    btnSetujui,
                    btnTolak,
                    btnBatalkan,
                    spacer,
                    btnGenerateSemester
            );
        } else {
            btnPindahJadwal = buatTombolAksi("Ajukan Pindah Jadwal", "#2563EB");
            btnBatalkan = buatTombolAksi("Batalkan Pengajuan", "#DC2626");
            actionBar.getChildren().addAll(btnPindahJadwal, btnBatalkan);
        }

        getChildren().addAll(headerRow, filterContainer, tableJadwal, actionBar);
    }

    private String ambilProdiJadwal(Jadwal jadwal) {
        if (jadwal instanceof JadwalTetap tetap) {
            String prodi = tetap.getProdi();
            return (prodi == null || prodi.isBlank() || "-".equals(prodi)) ? "—" : prodi;
        }
        String prodiPeminjam = jadwal.getPeminjam() == null ? null : jadwal.getPeminjam().getProdi();
        return (prodiPeminjam == null || prodiPeminjam.isBlank() || "-".equals(prodiPeminjam))
                ? "Insidental" : prodiPeminjam;
    }

    private String buatStyleBadgeProdi(String prodi) {
        String lower = prodi.toLowerCase(Locale.ROOT);
        if (lower.contains("sains data")) {
            return "-fx-background-color: #CCFBF1; -fx-text-fill: #0F766E; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold;";
        }
        if (lower.contains("informatika")) {
            return "-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold;";
        }
        return "-fx-background-color: #F1F5F9; -fx-text-fill: #475569; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold;";
    }

    private Button buatTombolAksi(String teks, String warnaHex) {
        Button button = new Button(teks);
        button.setFont(Font.font("System", FontWeight.BOLD, 12));
        button.setStyle(
                "-fx-background-color: " + warnaHex + ";" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 14 8 14;" +
                "-fx-cursor: hand;"
        );
        return button;
    }

    private String buatStyleBadgeStatus(String status) {
        String bgColor;
        String textColor;
        switch (status) {
            case "Menunggu Persetujuan":
                bgColor = "#FEF3C7";
                textColor = "#92400E";
                break;
            case "Terjadwal":
                bgColor = "#DBEAFE";
                textColor = "#1E40AF";
                break;
            case "Berlangsung":
                bgColor = "#D1FAE5";
                textColor = "#065F46";
                break;
            case "Selesai":
                bgColor = "#E2E8F0";
                textColor = "#334155";
                break;
            case "Ditolak":
                bgColor = "#FEE2E2";
                textColor = "#991B1B";
                break;
            case "Dipindahkan":
                bgColor = "#EDE9FE";
                textColor = "#5B21B6";
                break;
            default:
                bgColor = "#F1F5F9";
                textColor = "#334155";
                break;
        }
        return "-fx-background-color: " + bgColor + ";" +
               "-fx-text-fill: " + textColor + ";" +
               "-fx-background-radius: 10;" +
               "-fx-font-size: 11px;" +
               "-fx-font-weight: bold;";
    }

    public void setDaftarProdi(List<String> daftarProdi) {
        sedangMemperbaruiOpsi = true;
        try {
            String pilihanSebelumnya = cbFilterProdi.getValue();
            cbFilterProdi.getItems().clear();
            cbFilterProdi.getItems().add(SEMUA_PRODI);
            if (daftarProdi != null) {
                for (String p : daftarProdi) {
                    if (p != null && !p.isBlank() && !"-".equals(p.trim())
                            && !"Fakultas".equalsIgnoreCase(p.trim())
                            && !cbFilterProdi.getItems().contains(p.trim())) {
                        cbFilterProdi.getItems().add(p.trim());
                    }
                }
            }
            cbFilterProdi.setValue(pilihanSebelumnya != null && cbFilterProdi.getItems().contains(pilihanSebelumnya)
                    ? pilihanSebelumnya : SEMUA_PRODI);
        } finally {
            sedangMemperbaruiOpsi = false;
        }
    }

    public void updateTabel(List<Jadwal> daftar) {
        this.cacheHasilFilter = new ArrayList<>(daftar);
        perbaruiOpsiSemesterDanKelas(daftar);
        terapkanFilterLokal();
    }

    private void perbaruiOpsiSemesterDanKelas(List<Jadwal> daftar) {
        sedangMemperbaruiOpsi = true;
        try {
            String semTerpilih = cbFilterSemester.getValue();
            String klsTerpilih = cbFilterKelas.getValue();

            Set<Integer> daftarSemester = new TreeSet<>();
            Set<String> daftarKelas = new TreeSet<>();

            for (Jadwal j : daftar) {
                if (j instanceof JadwalTetap tetap) {
                    if (tetap.getSemester() > 0) {
                        daftarSemester.add(tetap.getSemester());
                    }
                    String kls = tetap.getKelas();
                    if (kls != null && !kls.isBlank() && !"-".equals(kls.trim())) {
                        daftarKelas.add(kls.trim());
                    }
                }
            }

            List<String> opsiSemester = new ArrayList<>();
            opsiSemester.add(SEMUA_SEMESTER);
            for (Integer s : daftarSemester) {
                opsiSemester.add("Semester " + s);
            }
            cbFilterSemester.getItems().setAll(opsiSemester);
            cbFilterSemester.setValue(semTerpilih != null && opsiSemester.contains(semTerpilih)
                    ? semTerpilih : SEMUA_SEMESTER);

            List<String> opsiKelas = new ArrayList<>();
            opsiKelas.add(SEMUA_KELAS);
            List<String> kelasTerurut = new ArrayList<>(daftarKelas);
            Collections.sort(kelasTerurut);
            for (String k : kelasTerurut) {
                opsiKelas.add("Kelas " + k);
            }
            cbFilterKelas.getItems().setAll(opsiKelas);
            cbFilterKelas.setValue(klsTerpilih != null && opsiKelas.contains(klsTerpilih)
                    ? klsTerpilih : SEMUA_KELAS);
        } finally {
            sedangMemperbaruiOpsi = false;
        }
    }

    private void terapkanFilterLokal() {
        Jadwal terpilihSebelumnya = getSelectedJadwal();
        String idTerpilih = terpilihSebelumnya != null ? terpilihSebelumnya.getIdJadwal() : null;

        String prodiDicari = cbFilterProdi.getValue();
        boolean semuaProdi = prodiDicari == null || SEMUA_PRODI.equals(prodiDicari);

        String semDicari = cbFilterSemester.getValue();
        boolean semuaSem = semDicari == null || SEMUA_SEMESTER.equals(semDicari);

        String klsDicari = cbFilterKelas.getValue();
        boolean semuaKls = klsDicari == null || SEMUA_KELAS.equals(klsDicari);

        List<Jadwal> tersaring = new ArrayList<>();
        for (Jadwal j : cacheHasilFilter) {
            if (!semuaProdi && !ambilProdiJadwal(j).equalsIgnoreCase(prodiDicari)) {
                continue;
            }
            if (!semuaSem) {
                if (!(j instanceof JadwalTetap tetap)
                        || !semDicari.equals("Semester " + tetap.getSemester())) {
                    continue;
                }
            }
            if (!semuaKls) {
                if (!(j instanceof JadwalTetap tetap)
                        || !klsDicari.equalsIgnoreCase("Kelas " + tetap.getKelas().trim())) {
                    continue;
                }
            }
            tersaring.add(j);
        }

        dataTabel.setAll(tersaring);
        lblInfoJumlah.setText("Menampilkan " + tersaring.size() + " jadwal");

        if (idTerpilih != null) {
            for (int i = 0; i < dataTabel.size(); i++) {
                if (dataTabel.get(i).getIdJadwal().equals(idTerpilih)) {
                    tableJadwal.getSelectionModel().select(i);
                    break;
                }
            }
        }
    }

    public Jadwal getSelectedJadwal() {
        return tableJadwal.getSelectionModel().getSelectedItem();
    }

    public String getKeywordPencarian() {
        return txtKeyword.getText() == null ? "" : txtKeyword.getText().trim();
    }

    public LocalDate getFilterTanggal() {
        return dpFilterTanggal.getValue();
    }

    public String getFilterProdi() {
        return cbFilterProdi.getValue();
    }

    public String getFilterStatus() {
        return cbFilterStatus.getValue();
    }

    public void resetFilter() {
        txtKeyword.clear();
        dpFilterTanggal.setValue(null);
        cbFilterProdi.setValue(SEMUA_PRODI);
        cbFilterSemester.setValue(SEMUA_SEMESTER);
        cbFilterKelas.setValue(SEMUA_KELAS);
        cbFilterStatus.setValue("SEMUA");
    }

    public TextField getTxtKeyword() {
        return txtKeyword;
    }

    public DatePicker getDpFilterTanggal() {
        return dpFilterTanggal;
    }

    public ComboBox<String> getCbFilterProdi() {
        return cbFilterProdi;
    }

    public ComboBox<String> getCbFilterStatus() {
        return cbFilterStatus;
    }

    public Button getBtnCari() {
        return btnCari;
    }

    public Button getBtnResetFilter() {
        return btnResetFilter;
    }

    public Button getBtnSetujui() {
        return btnSetujui;
    }

    public Button getBtnTolak() {
        return btnTolak;
    }

    public Button getBtnBatalkan() {
        return btnBatalkan;
    }

    public Button getBtnGenerateSemester() {
        return btnGenerateSemester;
    }

    public Button getBtnPindahJadwal() {
        return btnPindahJadwal;
    }
}