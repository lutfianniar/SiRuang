package view;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Jadwal;
import model.JadwalTetap;
import model.Pengguna;

/** Riwayat pengajuan yang dapat dicari dan difilter. */
public class RiwayatPanel extends VBox {
    private final boolean admin;
    private final TextField txtCari = new TextField();
    private final ComboBox<String> cbStatus = new ComboBox<>();
    private final TableView<Jadwal> tabel = new TableView<>();
    private final Button btnDetail = new Button("Lihat Detail");
    private List<Jadwal> sumber = List.of();
    private Pengguna pengguna;

    public RiwayatPanel(boolean admin) {
        this.admin = admin;
        setSpacing(14);
        setPadding(new Insets(22));
        setStyle("-fx-background-color: #F1F5F9;");

        Label judul = new Label(admin ? "Riwayat dan Pengajuan Kampus" : "Riwayat Pengajuan Saya");
        judul.setFont(Font.font("System", FontWeight.BOLD, 22));
        judul.setStyle("-fx-text-fill: #0F172A;");
        Label keterangan = new Label(admin
                ? "Cari dan tinjau semua jadwal, termasuk alasan keputusan admin."
                : "Lihat status dan detail setiap pengajuan yang pernah dibuat.");
        keterangan.setStyle("-fx-text-fill: #64748B;");

        txtCari.setPromptText("Cari ID, kegiatan, ruangan, atau peminjam...");
        cbStatus.getItems().addAll("Semua Status", Jadwal.STATUS_MENUNGGU, Jadwal.STATUS_TERJADWAL,
                Jadwal.STATUS_BERLANGSUNG, Jadwal.STATUS_SELESAI, Jadwal.STATUS_DITOLAK, Jadwal.STATUS_DIPINDAHKAN);
        cbStatus.setValue("Semua Status");
        cbStatus.setPrefWidth(205);
        HBox filter = new HBox(10, txtCari, cbStatus);
        HBox.setHgrow(txtCari, Priority.ALWAYS);

        TableColumn<Jadwal, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getIdJadwal()));
        colId.setPrefWidth(95);
        TableColumn<Jadwal, String> colTanggal = new TableColumn<>("Tanggal");
        colTanggal.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getTanggal().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))));
        colTanggal.setPrefWidth(115);
        TableColumn<Jadwal, String> colWaktu = new TableColumn<>("Waktu");
        colWaktu.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getJamMulai() + "–" + c.getValue().getJamSelesai()));
        colWaktu.setPrefWidth(130);
        TableColumn<Jadwal, String> colRuang = new TableColumn<>("Ruang");
        colRuang.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getRuangan().getKodeRuang() + " — " + c.getValue().getRuangan().getNamaRuang()));
        colRuang.setPrefWidth(180);
        TableColumn<Jadwal, String> colMataKuliah = new TableColumn<>("Mata Kuliah / Kegiatan");
        colMataKuliah.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getKegiatan()));
        colMataKuliah.setPrefWidth(240);
        TableColumn<Jadwal, String> colSemester = new TableColumn<>("Semester");
        colSemester.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue() instanceof JadwalTetap tetap ? String.valueOf(tetap.getSemester()) : "—"));
        colSemester.setPrefWidth(85);
        TableColumn<Jadwal, String> colKelas = new TableColumn<>("Kelas");
        colKelas.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue() instanceof JadwalTetap tetap ? tetap.getKelas() : "—"));
        colKelas.setPrefWidth(80);
        TableColumn<Jadwal, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus()));
        colStatus.setPrefWidth(190);
        tabel.getColumns().setAll(List.of(colId, colTanggal, colWaktu, colRuang,
                colMataKuliah, colSemester, colKelas, colStatus));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada pengajuan yang cocok dengan filter ini."));
        VBox.setVgrow(tabel, Priority.ALWAYS);

        Label lblPanduan = new Label("Pilih satu baris untuk melihat catatan dan informasi lengkap.");
        lblPanduan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        btnDetail.setStyle("-fx-background-color: #1E3A8A; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 14;");
        HBox footer = new HBox(12, lblPanduan, btnDetail);
        footer.setPadding(new Insets(4, 0, 0, 0));

        getChildren().addAll(judul, keterangan, filter, tabel, footer);
        txtCari.textProperty().addListener((obs, oldValue, newValue) -> terapkanFilter());
        cbStatus.setOnAction(e -> terapkanFilter());
    }

    public void setData(List<Jadwal> data, Pengguna pengguna) {
        this.sumber = new ArrayList<>(data);
        this.pengguna = pengguna;
        terapkanFilter();
    }

    private void terapkanFilter() {
        String kata = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase(Locale.ROOT);
        String status = cbStatus.getValue();
        List<Jadwal> hasil = new ArrayList<>();
        for (Jadwal jadwal : sumber) {
            if (!admin && (pengguna == null || !jadwal.getPeminjam().getIdPengguna()
                    .equalsIgnoreCase(pengguna.getIdPengguna()))) {
                continue;
            }
            if (status != null && !"Semua Status".equals(status) && !status.equals(jadwal.getStatus())) {
                continue;
            }
            String isi = (jadwal.getIdJadwal() + " " + jadwal.getKegiatan() + " "
                    + jadwal.getRuangan().getKodeRuang() + " " + jadwal.getRuangan().getNamaRuang()
                    + " " + jadwal.getPeminjam().getNama()).toLowerCase(Locale.ROOT);
            if (!isi.contains(kata)) {
                continue;
            }
            hasil.add(jadwal);
        }
        hasil.sort((a, b) -> {
            int tanggal = b.getTanggal().compareTo(a.getTanggal());
            return tanggal != 0 ? tanggal : b.getJamMulai().compareTo(a.getJamMulai());
        });
        tabel.setItems(FXCollections.observableArrayList(hasil));
    }

    public Jadwal getJadwalTerpilih() { return tabel.getSelectionModel().getSelectedItem(); }
    public Button getBtnDetail() { return btnDetail; }
}
