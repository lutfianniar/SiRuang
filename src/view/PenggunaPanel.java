package view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Pengguna;

/** Panel manajemen akun pengguna (Dosen, Mahasiswa, dan Admin) khusus Admin. */
public class PenggunaPanel extends VBox {
    private final TextField txtCari = new TextField();
    private final ComboBox<String> cbPeran = new ComboBox<>();
    private final Label lblJumlah = new Label("0 pengguna");
    private final TableView<Pengguna> tabelPengguna = new TableView<>();
    private final ObservableList<Pengguna> dataTampil = FXCollections.observableArrayList();
    private final Button btnTambah = new Button("+ Tambah Pengguna");
    private final Button btnEdit = new Button("Ubah Pengguna");

    private List<Pengguna> semuaPengguna = new ArrayList<>();

    public PenggunaPanel() {
        setSpacing(16);
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #F1F5F9;");

        Label judul = new Label("Kelola Pengguna");
        judul.setFont(Font.font("System", FontWeight.BOLD, 23));
        judul.setStyle("-fx-text-fill: #0F172A;");
        Label keterangan = new Label("Kelola akun dosen, mahasiswa, dan admin beserta program studinya.");
        keterangan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");

        btnTambah.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 14; -fx-cursor: hand;");
        btnEdit.setStyle("-fx-background-color: #EFF6FF; -fx-text-fill: #1D4ED8; -fx-font-weight: bold; -fx-border-color: #BFDBFE; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 9 14; -fx-cursor: hand;");

        Region judulSpacer = new Region();
        HBox.setHgrow(judulSpacer, Priority.ALWAYS);
        HBox judulBaris = new HBox(10, judul, judulSpacer, btnEdit, btnTambah);
        judulBaris.setAlignment(Pos.CENTER_LEFT);

        txtCari.setPromptText("Cari ID, nama pengguna, atau program studi...");
        txtCari.setPrefHeight(40);
        cbPeran.getItems().addAll("Semua Peran", "DOSEN", "MAHASISWA", "ADMIN");
        cbPeran.setValue("Semua Peran");
        cbPeran.setPrefWidth(170);
        cbPeran.setPrefHeight(40);
        lblJumlah.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        HBox barFilter = new HBox(12, txtCari, cbPeran, lblJumlah);
        barFilter.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(txtCari, Priority.ALWAYS);
        barFilter.setPadding(new Insets(14));
        barFilter.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");

        konfigurasiTabel();
        VBox.setVgrow(tabelPengguna, Priority.ALWAYS);

        getChildren().addAll(judulBaris, keterangan, barFilter, tabelPengguna);

        txtCari.textProperty().addListener((obs, lama, baru) -> filterData());
        cbPeran.setOnAction(e -> filterData());
    }

    @SuppressWarnings("unchecked")
    private void konfigurasiTabel() {
        tabelPengguna.setItems(dataTampil);
        tabelPengguna.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelPengguna.setPlaceholder(new Label("Belum ada data pengguna yang cocok."));

        TableColumn<Pengguna, String> colId = new TableColumn<>("ID PENGGUNA");
        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIdPengguna()));
        colId.setMaxWidth(160);
        colId.setMinWidth(120);

        TableColumn<Pengguna, String> colNama = new TableColumn<>("NAMA LENGKAP");
        colNama.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNama()));

        TableColumn<Pengguna, String> colPeran = new TableColumn<>("PERAN");
        colPeran.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPeran()));
        colPeran.setMaxWidth(140);
        colPeran.setMinWidth(110);
        colPeran.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String peran, boolean empty) {
                super.updateItem(peran, empty);
                if (empty || peran == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label badge = new Label(peran);
                String gaya = switch (peran.toUpperCase(Locale.ROOT)) {
                    case "ADMIN" -> "-fx-background-color: #FEF3C7; -fx-text-fill: #B45309;";
                    case "DOSEN" -> "-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8;";
                    default -> "-fx-background-color: #DCFCE7; -fx-text-fill: #15803D;";
                };
                badge.setStyle(gaya + " -fx-padding: 4 9; -fx-background-radius: 10; -fx-font-size: 10px; -fx-font-weight: bold;");
                setGraphic(badge);
                setText(null);
            }
        });

        TableColumn<Pengguna, String> colProdi = new TableColumn<>("PROGRAM STUDI");
        colProdi.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getProdi()));
        colProdi.setMaxWidth(240);
        colProdi.setMinWidth(160);

        tabelPengguna.getColumns().addAll(colId, colNama, colPeran, colProdi);

        tabelPengguna.setRowFactory(tv -> {
            TableRow<Pengguna> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    btnEdit.fire();
                }
            });
            return row;
        });
    }

    public void setDaftarPengguna(List<Pengguna> daftar) {
        this.semuaPengguna = new ArrayList<>(daftar);
        filterData();
    }

    private void filterData() {
        String kata = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase(Locale.ROOT);
        String peranFilter = cbPeran.getValue();

        dataTampil.clear();
        for (Pengguna p : semuaPengguna) {
            String gabungan = (p.getIdPengguna() + " " + p.getNama() + " " + p.getProdi())
                    .toLowerCase(Locale.ROOT);
            if (!gabungan.contains(kata)) continue;
            if (peranFilter != null && !"Semua Peran".equals(peranFilter)
                    && !peranFilter.equalsIgnoreCase(p.getPeran())) continue;
            dataTampil.add(p);
        }
        lblJumlah.setText(dataTampil.size() + " pengguna");
    }

    public Pengguna getPenggunaTerpilih() {
        return tabelPengguna.getSelectionModel().getSelectedItem();
    }

    public Button getBtnTambah() {
        return btnTambah;
    }

    public Button getBtnEdit() {
        return btnEdit;
    }
}