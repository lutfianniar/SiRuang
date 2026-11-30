package view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Ruangan;

/** Katalog ruang dengan pencarian nama, tipe, kapasitas, dan fasilitas. */
public class RuanganPanel extends VBox {
    private final TextField txtCari = new TextField();
    private final ComboBox<String> cbJenis = new ComboBox<>();
    private final ComboBox<String> cbKapasitas = new ComboBox<>();
    private final FlowPane kartuRuang = new FlowPane();
    private final Label lblJumlah = new Label("0 ruangan");
    private final boolean isAdmin;
    private List<Ruangan> semuaRuangan = List.of();
    private Consumer<Ruangan> aksiPilih;
    private Consumer<Ruangan> aksiEdit;
    private Consumer<Ruangan> aksiHapus;
    private Runnable aksiTambah;

    public RuanganPanel() {
        this(false);
    }

    public RuanganPanel(boolean isAdmin) {
        this.isAdmin = isAdmin;
        setSpacing(16);
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #F1F5F9;");

        Label judul = new Label("Daftar Ruangan");
        judul.setFont(Font.font("System", FontWeight.BOLD, 23));
        judul.setStyle("-fx-text-fill: #0F172A;");
        Label keterangan = new Label("Cari ruang berdasarkan nama, tipe, kapasitas, dan fasilitas.");
        keterangan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
        Button btnTambah = new Button("+ Tambah Ruangan");
        btnTambah.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 14; -fx-cursor: hand;");
        btnTambah.setOnAction(e -> { if (aksiTambah != null) aksiTambah.run(); });
        btnTambah.setVisible(isAdmin);
        btnTambah.setManaged(isAdmin);
        javafx.scene.layout.Region judulSpacer = new javafx.scene.layout.Region();
        HBox.setHgrow(judulSpacer, Priority.ALWAYS);
        HBox judulBaris = new HBox(12, judul, judulSpacer, btnTambah);
        judulBaris.setAlignment(Pos.CENTER_LEFT);

        txtCari.setPromptText("Cari nama atau fasilitas ruangan...");
        txtCari.setPrefHeight(40);
        cbJenis.getItems().addAll("Semua Tipe", "KELAS", "LAB");
        cbJenis.setValue("Semua Tipe");
        cbJenis.setPrefWidth(180);
        cbJenis.setPrefHeight(40);
        cbKapasitas.getItems().addAll("Semua Kapasitas", "1–20 orang", "21–40 orang", "Lebih dari 40 orang");
        cbKapasitas.setValue("Semua Kapasitas");
        cbKapasitas.setPrefWidth(180);
        cbKapasitas.setPrefHeight(40);
        lblJumlah.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        HBox pencarian = new HBox(12, txtCari, cbJenis, cbKapasitas, lblJumlah);
        pencarian.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(txtCari, Priority.ALWAYS);
        pencarian.setPadding(new Insets(14));
        pencarian.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");

        kartuRuang.setHgap(14);
        kartuRuang.setVgap(14);
        kartuRuang.setPadding(new Insets(2));
        kartuRuang.prefWrapLengthProperty().bind(widthProperty().subtract(4));
        getChildren().addAll(judulBaris, keterangan, pencarian, kartuRuang);

        txtCari.textProperty().addListener((obs, oldValue, newValue) -> renderKartu());
        cbJenis.setOnAction(e -> renderKartu());
        cbKapasitas.setOnAction(e -> renderKartu());
    }

    public void setDaftarRuangan(List<Ruangan> ruangan) {
        semuaRuangan = new ArrayList<>(ruangan);
        renderKartu();
    }

    public void setAksiPilih(Consumer<Ruangan> aksiPilih) {
        this.aksiPilih = aksiPilih;
    }

    public void setAksiAdmin(Runnable aksiTambah, Consumer<Ruangan> aksiEdit, Consumer<Ruangan> aksiHapus) {
        this.aksiTambah = aksiTambah;
        this.aksiEdit = aksiEdit;
        this.aksiHapus = aksiHapus;
    }

    private void renderKartu() {
        String kata = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase(Locale.ROOT);
        String jenis = cbJenis.getValue();
        kartuRuang.getChildren().clear();
        int jumlah = 0;
        for (Ruangan ruang : semuaRuangan) {
            String searchable = (ruang.getKodeRuang() + " " + ruang.getNamaRuang() + " "
                    + ruang.getJenisRuangan() + " " + ruang.getDetailFasilitas() + " "
                    + ruang.getKapasitas()).toLowerCase(Locale.ROOT);
            if (!searchable.contains(kata)) continue;
            if (jenis != null && !"Semua Tipe".equals(jenis)
                    && !jenis.equalsIgnoreCase(ruang.getJenisRuangan())) continue;
            if (!kapasitasCocok(ruang.getKapasitas(), cbKapasitas.getValue())) continue;
            kartuRuang.getChildren().add(buatKartu(ruang));
            jumlah++;
        }
        lblJumlah.setText(jumlah + " ruangan");
        if (jumlah == 0) {
            Label kosong = new Label("Tidak ada ruangan yang cocok. Coba ubah kata pencarian atau tipe ruang.");
            kosong.setWrapText(true);
            kosong.setStyle("-fx-text-fill: #64748B; -fx-padding: 24;");
            kartuRuang.getChildren().add(kosong);
        }
    }

    private boolean kapasitasCocok(int kapasitas, String filter) {
        if (filter == null || "Semua Kapasitas".equals(filter)) return true;
        if ("1–20 orang".equals(filter)) return kapasitas <= 20;
        if ("21–40 orang".equals(filter)) return kapasitas >= 21 && kapasitas <= 40;
        return kapasitas > 40;
    }

    private VBox buatKartu(Ruangan ruang) {
        Label kode = new Label(ruang.getKodeRuang());
        kode.setStyle("-fx-text-fill: #2563EB; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label nama = new Label(ruang.getNamaRuang());
        nama.setWrapText(true);
        nama.setFont(Font.font("System", FontWeight.BOLD, 16));
        nama.setStyle("-fx-text-fill: #0F172A;");
        Label tipe = new Label(ruang.getJenisRuangan());
        tipe.setStyle("-fx-background-color: #EFF6FF; -fx-text-fill: #1D4ED8; -fx-padding: 4 8; -fx-background-radius: 10; -fx-font-size: 10px; -fx-font-weight: bold;");
        Label kapasitas = new Label("Kapasitas " + ruang.getKapasitas() + " orang");
        kapasitas.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");
        Label aturan = new Label(ruang.getKeteranganOperasional());
        aturan.setWrapText(true);
        aturan.setStyle("-fx-text-fill: #1D4ED8; -fx-font-size: 11px; -fx-font-weight: bold;");
        String fasilitas = ruang.getDetailFasilitas();
        if (fasilitas == null || fasilitas.isBlank() || "-".equals(fasilitas.trim())) {
            fasilitas = "Tidak ada fasilitas khusus tercatat.";
        }
        Label detail = new Label(fasilitas);
        detail.setWrapText(true);
        detail.setMinHeight(40);
        detail.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        Label status = new Label(ruang.perluIzinSatpam()
                ? "Pengajuan langsung tidak tersedia"
                : "Ketersediaan dicek berdasarkan tanggal dan waktu");
        status.setWrapText(true);
        status.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");
        Button pilih = new Button("Pilih Ruangan");
        pilih.setMaxWidth(Double.MAX_VALUE);
        pilih.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9;");
        if (ruang.perluIzinSatpam()) {
            pilih.setText("Perlu Izin Satpam");
            pilih.setDisable(true);
            pilih.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #475569; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9;");
        }
        pilih.setOnAction(e -> {
            if (aksiPilih != null) aksiPilih.accept(ruang);
        });

        VBox card = new VBox(10, kode, nama, tipe, kapasitas);
        if (!ruang.getKeteranganOperasional().isEmpty()) {
            card.getChildren().add(aturan);
        }
        card.getChildren().addAll(detail, status, pilih);
        if (isAdmin) {
            Button edit = new Button("Ubah detail");
            edit.setMaxWidth(Double.MAX_VALUE);
            edit.setStyle("-fx-background-color: #EFF6FF; -fx-text-fill: #1D4ED8; -fx-background-radius: 7; -fx-padding: 8; -fx-cursor: hand;");
            edit.setOnAction(e -> { if (aksiEdit != null) aksiEdit.accept(ruang); });
            Button hapus = new Button("Hapus ruangan");
            hapus.setMaxWidth(Double.MAX_VALUE);
            hapus.setStyle("-fx-background-color: #FEF2F2; -fx-text-fill: #B91C1C; -fx-background-radius: 7; -fx-padding: 8; -fx-cursor: hand;");
            hapus.setOnAction(e -> { if (aksiHapus != null) aksiHapus.accept(ruang); });
            card.getChildren().addAll(edit, hapus);
        }
        card.setPadding(new Insets(16));
        card.setPrefWidth(278);
        card.setMinWidth(250);
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");
        return card;
    }
}
