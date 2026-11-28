package view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.Node;
import javafx.scene.layout.Priority;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Jadwal;
import model.Pengguna;

/** Dashboard ringkas yang mengikuti peran pengguna. */
public class DashboardPanel extends VBox {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter HARI = DateTimeFormatter.ofPattern("EEE", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter BULAN = DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("id-ID"));

    private final Pengguna pengguna;
    private final Label lblSapaan = new Label();
    private final Label lblPengajuan = new Label("0");
    private final Label lblAkanDatang = new Label("0");
    private final Label lblSelesai = new Label("0");
    private final Label lblAdminHariIni = new Label("0");
    private final Label lblAdminMenunggu = new Label("0");
    private final ListView<Jadwal> daftarMendatang = new ListView<>();
    private final ListView<Jadwal> daftarPengajuanMenunggu = new ListView<>();
    private final Label lblJumlahPengajuanMenunggu = new Label("0 menunggu");
    private final Button btnBukaJadwal = new Button("Lihat Jadwal Lengkap");
    private final Button btnTinjauPengajuan = new Button("Tinjau Semua Pengajuan");
    private final Button btnAjukanPeminjaman = new Button("Ajukan Peminjaman");
    private final Button btnBukaRiwayat = new Button("Lihat Riwayat Saya");

    public DashboardPanel(Pengguna pengguna) {
        this.pengguna = pengguna;
        setSpacing(18);
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #F1F5F9;");

        lblSapaan.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblSapaan.setStyle("-fx-text-fill: #0F172A;");
        lblSapaan.setWrapText(true);
        lblSapaan.setMaxWidth(Double.MAX_VALUE);
        Label lblTanggal = new Label(LocalDate.now().format(TANGGAL));
        lblTanggal.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");

        FlowPane cards = new FlowPane();
        // Pastikan FlowPane mengisi lebar viewport agar tidak membungkus kartu terlalu cepat.
        cards.setMaxWidth(Double.MAX_VALUE);
        cards.setHgap(14);
        cards.setVgap(14);
        cards.getChildren().addAll(
                buatKartu(isAdmin() ? "Semua Jadwal" : "Pengajuan Saya", lblPengajuan,
                        isAdmin() ? "Jadwal dalam sistem" : "Semua pengajuan akun ini", "#1D4ED8"),
                buatKartu("Akan Datang", lblAkanDatang, "Jadwal aktif berikutnya", "#16A34A"),
                buatKartu("Selesai", lblSelesai, "Jadwal yang telah selesai", "#475569")
        );
        if (isAdmin()) {
            cards.getChildren().addAll(
                    buatKartu("Perlu Ditinjau", lblAdminMenunggu, "Antrean persetujuan", "#D97706"),
                    buatKartu("Jadwal Hari Ini", lblAdminHariIni, "Semua kegiatan hari ini", "#1D4ED8")
            );
        }
        int jumlahKartu = cards.getChildren().size();
        double totalJarak = cards.getHgap() * Math.max(0, jumlahKartu - 1);
        for (Node node : cards.getChildren()) {
            if (node instanceof VBox kartu) {
                kartu.setMaxWidth(Double.MAX_VALUE);
                kartu.prefWidthProperty().bind(Bindings.max(145,
                        Bindings.min(180, cards.widthProperty().subtract(totalJarak).divide(jumlahKartu))));
            }
        }
        Label lblJadwal = new Label(isAdmin() ? "Kelas Berlangsung & Jadwal Terdekat" : "Jadwal Saya Berikutnya");
        lblJadwal.setFont(Font.font("System", FontWeight.BOLD, 17));
        lblJadwal.setStyle("-fx-text-fill: #0F172A;");
        Label lblKeteranganJadwal = new Label(isAdmin()
                ? "Pantau kelas yang sedang berlangsung dan agenda berikutnya"
                : "Jadwal mendatang dari pengajuan Anda");
        lblKeteranganJadwal.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        VBox judulJadwal = new VBox(4, lblJadwal, lblKeteranganJadwal);
        daftarMendatang.setPlaceholder(new Label("Belum ada jadwal mendatang."));
        daftarMendatang.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Jadwal jadwal, boolean empty) {
                super.updateItem(jadwal, empty);
                if (empty || jadwal == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(null);
                    setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
                    setPadding(new Insets(4, 6, 4, 6));
                    setStyle("-fx-background-color: transparent;");
                    HBox baris = buatBarisJadwal(jadwal);
                    baris.prefWidthProperty().bind(Bindings.max(260, list.widthProperty().subtract(48)));
                    setGraphic(baris);
                }
            }
        });
        daftarMendatang.setPrefHeight(390);
        daftarMendatang.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10; -fx-padding: 5;");

        daftarPengajuanMenunggu.setPlaceholder(new Label("Tidak ada pengajuan yang menunggu persetujuan."));
        daftarPengajuanMenunggu.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Jadwal jadwal, boolean empty) {
                super.updateItem(jadwal, empty);
                if (empty || jadwal == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(null);
                    setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
                    setPadding(new Insets(4, 6, 4, 6));
                    setStyle("-fx-background-color: transparent;");
                    setGraphic(buatKartuPengajuan(jadwal));
                }
            }
        });
        daftarPengajuanMenunggu.setPrefHeight(390);
        daftarPengajuanMenunggu.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10; -fx-padding: 5;");

        btnBukaJadwal.setDefaultButton(false);
        btnTinjauPengajuan.setText(isAdmin() ? "Tinjau Semua Pengajuan" : "Lihat Riwayat Peminjaman");
        btnBukaRiwayat.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #1E3A8A; -fx-border-color: #CBD5E1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 9 14;");
        btnBukaJadwal.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #1E3A8A; -fx-border-color: #CBD5E1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 9 14;");
        btnTinjauPengajuan.setStyle("-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 9 14;");
        btnAjukanPeminjaman.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 9 14;");
        HBox actions = new HBox(10, btnBukaJadwal, btnAjukanPeminjaman, btnBukaRiwayat);
        actions.setAlignment(Pos.CENTER_LEFT);

        lblJumlahPengajuanMenunggu.setStyle("-fx-text-fill: #B45309; -fx-background-color: #FEF3C7; -fx-background-radius: 20; -fx-padding: 5 9; -fx-font-size: 10px; -fx-font-weight: bold;");
        Label judulPengajuan = new Label(isAdmin()
                ? "Pengajuan Perlu Ditinjau" : "Pengajuan Menunggu Persetujuan");
        judulPengajuan.setFont(Font.font("System", FontWeight.BOLD, 17));
        judulPengajuan.setStyle("-fx-text-fill: #0F172A;");
        Label keteranganPengajuan = new Label(isAdmin()
                ? "Periksa permohonan sebelum menyetujui."
                : "Riwayat pengajuan ruangan Anda yang sedang diproses.");
        keteranganPengajuan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        HBox headerPengajuan = new HBox(8, judulPengajuan, lblJumlahPengajuanMenunggu);
        headerPengajuan.setAlignment(Pos.CENTER_LEFT);

        VBox kolomJadwal = new VBox(10, judulJadwal, daftarMendatang);
        VBox kolomPengajuan = new VBox(10, headerPengajuan, keteranganPengajuan,
                daftarPengajuanMenunggu, btnTinjauPengajuan);
        kolomJadwal.setMinWidth(0);
        kolomPengajuan.setMinWidth(0);
        VBox.setVgrow(daftarMendatang, Priority.ALWAYS);
        VBox.setVgrow(daftarPengajuanMenunggu, Priority.ALWAYS);
        HBox dashboardDuaKolom = new HBox(18, kolomJadwal, kolomPengajuan);
        HBox.setHgrow(kolomJadwal, Priority.ALWAYS);
        HBox.setHgrow(kolomPengajuan, Priority.ALWAYS);
        getChildren().addAll(lblSapaan, lblTanggal, cards, dashboardDuaKolom, actions);
    }

    private VBox buatKartuPengajuan(Jadwal jadwal) {
        Label id = new Label(jadwal.getIdJadwal());
        id.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px; -fx-font-weight: bold;");
        Label status = new Label("MENUNGGU");
        status.setStyle("-fx-text-fill: #B45309; -fx-background-color: #FEF3C7; -fx-background-radius: 20; -fx-padding: 4 8; -fx-font-size: 9px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox atas = new HBox(8, id, spacer, status);
        atas.setAlignment(Pos.CENTER_LEFT);

        Label kegiatan = new Label(jadwal.getKegiatan());
        kegiatan.setWrapText(true);
        kegiatan.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label waktu = new Label(jadwal.getTanggal().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID")))
                + "  ·  " + jadwal.getJamMulai().format(JAM) + "–" + jadwal.getJamSelesai().format(JAM));
        waktu.setStyle("-fx-text-fill: #475569; -fx-font-size: 10px;");
        Label detail = new Label(jadwal.getRuangan().getKodeRuang() + "  ·  " + jadwal.getRuangan().getNamaRuang());
        detail.setWrapText(true);
        detail.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");

        VBox kartu = new VBox(5, atas, kegiatan, waktu, detail);
        if (isAdmin()) {
            Label peminjam = new Label("Peminjam: " + jadwal.getPeminjam().getNama());
            peminjam.setWrapText(true);
            peminjam.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");
            kartu.getChildren().add(peminjam);
        }
        kartu.setPadding(new Insets(10, 12, 10, 12));
        kartu.setMaxWidth(Double.MAX_VALUE);
        kartu.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #E2E8F0; -fx-border-radius: 8;");
        return kartu;
    }

    private HBox buatBarisJadwal(Jadwal jadwal) {
        Label lblHari = new Label(jadwal.getTanggal().format(HARI).toUpperCase(Locale.forLanguageTag("id-ID")));
        lblHari.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px; -fx-font-weight: bold;");
        Label lblTanggal = new Label(String.valueOf(jadwal.getTanggal().getDayOfMonth()));
        lblTanggal.setStyle("-fx-text-fill: #1E3A8A; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label lblBulan = new Label(jadwal.getTanggal().format(BULAN).toUpperCase(Locale.forLanguageTag("id-ID")));
        lblBulan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");
        VBox tanggal = new VBox(1, lblHari, lblTanggal, lblBulan);
        tanggal.setAlignment(Pos.CENTER);
        tanggal.setMinWidth(52);
        tanggal.setPadding(new Insets(8, 6, 8, 6));
        tanggal.setStyle("-fx-background-color: #EFF6FF; -fx-background-radius: 8;");

        Label lblWaktu = new Label(jadwal.getJamMulai().format(JAM) + " – " + jadwal.getJamSelesai().format(JAM));
        lblWaktu.setStyle("-fx-text-fill: #334155; -fx-font-size: 12px; -fx-font-weight: bold;");
        VBox waktu = new VBox(4, new Label("WAKTU"), lblWaktu);
        waktu.getChildren().get(0).setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 9px; -fx-font-weight: bold;");
        waktu.setAlignment(Pos.CENTER_LEFT);
        waktu.setMinWidth(96);

        Label lblKegiatan = new Label(jadwal.getKegiatan());
        lblKegiatan.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 12px; -fx-font-weight: bold;");
        lblKegiatan.setMaxWidth(Double.MAX_VALUE);
        lblKegiatan.setWrapText(false);
        Label lblRuangan = new Label(jadwal.getRuangan().getKodeRuang() + "  •  " + jadwal.getRuangan().getNamaRuang());
        lblRuangan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        HBox.setHgrow(lblKegiatan, Priority.ALWAYS);
        VBox detail = new VBox(5, lblKegiatan, lblRuangan);
        detail.setAlignment(Pos.CENTER_LEFT);
        detail.setMinWidth(78);
        HBox.setHgrow(detail, Priority.ALWAYS);

        Label lblStatus = new Label(jadwal.getStatus());
        lblStatus.setStyle(styleStatus(jadwal.getStatus()));
        VBox sisiStatus = new VBox(5, lblStatus);
        if (isAdmin()) {
            Label lblPeminjam = new Label(jadwal.getPeminjam().getNama());
            lblPeminjam.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");
            sisiStatus.getChildren().add(lblPeminjam);
        }
        sisiStatus.setAlignment(Pos.CENTER_RIGHT);
        sisiStatus.setMinWidth(82);

        HBox baris = new HBox(14, tanggal, waktu, detail, sisiStatus);
        baris.setAlignment(Pos.CENTER_LEFT);
        baris.setPadding(new Insets(9, 12, 9, 10));
        baris.setMaxWidth(Double.MAX_VALUE);
        baris.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #E2E8F0; -fx-border-radius: 8;");
        return baris;
    }

    private String styleStatus(String status) {
        String warnaTeks = "#1D4ED8";
        String warnaLatar = "#DBEAFE";
        if (Jadwal.STATUS_BERLANGSUNG.equals(status) || Jadwal.STATUS_TERJADWAL.equals(status)) {
            warnaTeks = "#047857";
            warnaLatar = "#D1FAE5";
        } else if (Jadwal.STATUS_MENUNGGU.equals(status)) {
            warnaTeks = "#B45309";
            warnaLatar = "#FEF3C7";
        }
        return "-fx-text-fill: " + warnaTeks + "; -fx-background-color: " + warnaLatar
                + "; -fx-background-radius: 20; -fx-padding: 5 9; -fx-font-size: 10px; -fx-font-weight: bold;";
    }

    private VBox buatKartu(String judul, Label nilai, String keterangan, String warna) {
        Label lblJudul = new Label(judul);
        lblJudul.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-font-weight: bold;");
        nilai.setFont(Font.font("System", FontWeight.BOLD, 26));
        nilai.setStyle("-fx-text-fill: " + warna + ";");
        Label lblKeterangan = new Label(keterangan);
        lblKeterangan.setWrapText(true);
        lblKeterangan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        VBox kartu = new VBox(7, lblJudul, nilai, lblKeterangan);
        kartu.setPadding(new Insets(15));
        kartu.setMinWidth(145);
        kartu.setPrefWidth(185);
        kartu.setMaxWidth(240);
        kartu.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");
        return kartu;
    }

    public void setData(List<Jadwal> semuaJadwal) {
        lblSapaan.setText("Halo, " + pengguna.getNama());
        List<Jadwal> milikPengguna = new ArrayList<>();
        for (Jadwal jadwal : semuaJadwal) {
            if (isAdmin() || jadwal.getPeminjam().getIdPengguna().equalsIgnoreCase(pengguna.getIdPengguna())) {
                milikPengguna.add(jadwal);
            }
        }

        long menunggu = milikPengguna.stream().filter(j -> Jadwal.STATUS_MENUNGGU.equals(j.getStatus())).count();
        long selesai = milikPengguna.stream().filter(j -> Jadwal.STATUS_SELESAI.equals(j.getStatus())).count();
        long mendatang = milikPengguna.stream().filter(j ->
                !j.getTanggal().isBefore(LocalDate.now()) &&
                (Jadwal.STATUS_TERJADWAL.equals(j.getStatus()) || Jadwal.STATUS_BERLANGSUNG.equals(j.getStatus())))
                .count();
        lblPengajuan.setText(String.valueOf(milikPengguna.size()));
        lblAkanDatang.setText(String.valueOf(mendatang));
        lblSelesai.setText(String.valueOf(selesai));
        lblAdminMenunggu.setText(String.valueOf(menunggu));
        lblAdminHariIni.setText(String.valueOf(semuaJadwal.stream()
                .filter(j -> LocalDate.now().equals(j.getTanggal()))
                .filter(j -> Jadwal.STATUS_TERJADWAL.equals(j.getStatus()) || Jadwal.STATUS_BERLANGSUNG.equals(j.getStatus()))
                .count()));

        LocalDateTime sekarang = LocalDateTime.now();
        List<Jadwal> berikutnya = new ArrayList<>();
        for (Jadwal jadwal : milikPengguna) {
            LocalDateTime akhirJadwal = LocalDateTime.of(jadwal.getTanggal(), jadwal.getJamSelesai());
            if (!akhirJadwal.isBefore(sekarang) && (Jadwal.STATUS_TERJADWAL.equals(jadwal.getStatus())
                    || Jadwal.STATUS_BERLANGSUNG.equals(jadwal.getStatus()))) {
                berikutnya.add(jadwal);
            }
        }
        berikutnya.sort(Comparator.comparing(Jadwal::getTanggal).thenComparing(Jadwal::getJamMulai));
        daftarMendatang.setItems(FXCollections.observableArrayList(berikutnya.stream().limit(8).toList()));

        List<Jadwal> pengajuanMenunggu = milikPengguna.stream()
                .filter(j -> Jadwal.STATUS_MENUNGGU.equals(j.getStatus()))
                .sorted(Comparator.comparing(Jadwal::getTanggal).thenComparing(Jadwal::getJamMulai))
                .toList();
        lblJumlahPengajuanMenunggu.setText(pengajuanMenunggu.size() + " menunggu");
        daftarPengajuanMenunggu.setItems(FXCollections.observableArrayList(pengajuanMenunggu.stream().limit(6).toList()));
    }

    private boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(pengguna.getPeran());
    }

    public Button getBtnBukaJadwal() { return btnBukaJadwal; }
    public Button getBtnTinjauPengajuan() { return btnTinjauPengajuan; }
    public Button getBtnAjukanPeminjaman() { return btnAjukanPeminjaman; }
    public Button getBtnBukaRiwayat() { return btnBukaRiwayat; }
}
