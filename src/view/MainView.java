package view;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import model.Pengguna;
import model.Ruangan;

/** Kerangka dashboard SiRuang dengan navigasi yang dapat diciutkan. */
public class MainView extends BorderPane {
    private final Button btnLogout;
    private final Button btnToggleSidebar;
    private final FormPanel formPanel;
    private final AvailabilityPanel availabilityPanel;
    private final JadwalTablePanel tablePanel;
    private final DashboardPanel dashboardPanel;
    private final RiwayatPanel riwayatPanel;
    private final RuanganPanel ruanganPanel;
    private final JadwalTetapPanel jadwalTetapPanel;
    private final ProfilPanel profilPanel;
    private final Button btnDashboard;
    private final Button btnRuangan;
    private final Button btnPeminjaman;
    private final Button btnJadwal;
    private final Button btnRiwayat;
    private final Button btnProfil;
    private final Button btnTemplate;
    private final Label lblJudulHalaman;
    private final StackPane areaKonten;
    private final VBox sidebar;
    private final Label lblBrand;
    private final Label lblFakultas;
    private final HBox brand;
    private final VBox brandDetails;
    private final Label lblNavigasi;
    private final Label lblPeran;
    private final Button[] tombolNavigasi;
    private final String[] teksNavigasi = {
        "Dashboard", "Daftar Ruangan", "Peminjaman Ruangan",
        "Jadwal Ruangan", "Kelola Jadwal", "Kelola Pengguna",
        "Riwayat Peminjaman", "Profil Saya"
    };

    private final String[] ikonNavigasi = {
        // 0. Dashboard (rumah membulat)
        "M4 10.5L12 4l8 6.5V19a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8.5z",
        // 1. Daftar Ruangan (checklist + pensil)
        "M14 4H6a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-5 M8 9l1.5 1.5L12 8 M8 14l1.5 1.5L12 13 M15.5 4.5l4 4L13 15H9v-4l6.5-6.5z",
        // 2. Peminjaman Ruangan (tanda plus)
        "M12 5v14M5 12h14",
        // 3. Jadwal Ruangan (kalender centang)
        "M8 3v3M16 3v3M4 9h16M6 5h12a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z M9 14l2 2 4-4",
        // 4. Kelola Jadwal (buku terbuka)
        "M12 6.5C10.5 5 8 4.5 5 4.5a1 1 0 0 0-1 1v12a1 1 0 0 0 1 1c3 0 5.5.5 7 2 1.5-1.5 4-2 7-2a1 1 0 0 0 1-1v-12a1 1 0 0 0-1-1c-3 0-5.5.5-7 2z M12 6.5v14",
        // 5. Kelola Pengguna (ikon pengguna ganda)
        "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z M22 21v-2a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75",
        // 6. Riwayat Peminjaman (jam riwayat)
        "M3 12a9 9 0 1 0 3-6.7L3 8M3 3v5h5M12 7v5l3.5 2",
        // 7. Profil Saya (kartu ID pengguna)
        "M9 4h6a1 1 0 0 1 1 1h1a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h1a1 1 0 0 1 1-1z M12 12a2.2 2.2 0 1 0 0-4.4 2.2 2.2 0 0 0 0 4.4z M8.5 16.5c.8-1.6 2.1-2.3 3.5-2.3s2.7.7 3.5 2.3"
    };

    private final boolean isAdmin;
    private boolean sidebarCiut;
    private final Node halamanDashboard;
    private final Node halamanRuangan;
    private final Node halamanPeminjaman;
    private final Node halamanJadwal;
    private final Node halamanRiwayat;
    private final Node halamanProfil;
    private final Node halamanTemplate;
    private final PenggunaPanel penggunaPanel;
    private final Button btnPengguna;
    private final Node halamanPengguna;

    public MainView(Pengguna userLogin) {
        setStyle("-fx-background-color: #F1F5F9;");
        isAdmin = "ADMIN".equalsIgnoreCase(userLogin.getPeran());
        formPanel = new FormPanel(userLogin);
        availabilityPanel = new AvailabilityPanel();
        tablePanel = new JadwalTablePanel(isAdmin);
        dashboardPanel = new DashboardPanel(userLogin);
        riwayatPanel = new RiwayatPanel(isAdmin);
        ruanganPanel = new RuanganPanel(isAdmin);
        jadwalTetapPanel = new JadwalTetapPanel();
        penggunaPanel = new PenggunaPanel();

        sidebar = new VBox(8);
        sidebar.setPrefWidth(232);
        sidebar.setMinWidth(232);
        sidebar.setMaxWidth(232);
        sidebar.setPadding(new Insets(20, 14, 16, 14));
        sidebar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: transparent #E2E8F0 transparent transparent;");

        lblBrand = new Label("SiRuang");
        lblBrand.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblBrand.setStyle("-fx-text-fill: #1E3A8A;");
        lblFakultas = new Label("FATISDA  •  UNS");
        lblFakultas.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px; -fx-font-weight: bold;");
        brandDetails = new VBox(3, lblBrand, lblFakultas);
        ImageView logoSidebar = buatLogo("/assets/logo3-siruang.jpg", 52);
        brand = new HBox(10, logoSidebar, brandDetails);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(4, 10, 22, 10));

        lblNavigasi = new Label("MENU UTAMA");
        lblNavigasi.setPadding(new Insets(8, 10, 5, 10));
        lblNavigasi.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 10px; -fx-font-weight: bold; -fx-letter-spacing: 1px;");
        btnDashboard = buatTombolNavigasi(0);
        btnRuangan = buatTombolNavigasi(1);
        btnPeminjaman = buatTombolNavigasi(2);
        btnJadwal = buatTombolNavigasi(3);
        btnTemplate = buatTombolNavigasi(4);
        btnPengguna = buatTombolNavigasi(5);
        btnRiwayat = buatTombolNavigasi(6);
        btnProfil = buatTombolNavigasi(7);

        btnTemplate.setVisible(isAdmin);
        btnTemplate.setManaged(isAdmin);
        btnPengguna.setVisible(isAdmin);
        btnPengguna.setManaged(isAdmin);
        tombolNavigasi = new Button[]{btnDashboard, btnRuangan, btnPeminjaman, btnJadwal, btnTemplate, btnPengguna, btnRiwayat, btnProfil}; 

        Region sideSpacer = new Region();
        VBox.setVgrow(sideSpacer, Priority.ALWAYS);
        lblPeran = new Label(userLogin.getPeran() + "  •  Sistem Peminjaman Ruang");
        lblPeran.setWrapText(true);
        lblPeran.setPadding(new Insets(12, 10, 4, 10));
        lblPeran.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px; -fx-border-color: #E2E8F0 transparent transparent transparent;");
        sidebar.getChildren().addAll(brand, lblNavigasi, btnDashboard, btnRuangan, btnPeminjaman,
                btnJadwal, btnTemplate, btnPengguna, btnRiwayat, btnProfil, sideSpacer, lblPeran);
        setLeft(sidebar);

        btnToggleSidebar = new Button("☰");
        btnToggleSidebar.setTooltip(new Tooltip("Ciutkan atau buka menu samping"));
        btnToggleSidebar.setStyle("-fx-background-color: transparent; -fx-text-fill: #475569; -fx-font-size: 18px; -fx-cursor: hand; -fx-padding: 6 10;");
        lblJudulHalaman = new Label("Dashboard");
        lblJudulHalaman.setFont(Font.font("System", FontWeight.BOLD, 19));
        lblJudulHalaman.setStyle("-fx-text-fill: #0F172A;");
        Label lblPengguna = new Label(userLogin.getNama() + "  ·  " + userLogin.getPeran());
        lblPengguna.setMaxWidth(240);
        lblPengguna.setTextOverrun(javafx.scene.control.OverrunStyle.ELLIPSIS);
        lblPengguna.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-font-weight: bold;");
        btnLogout = new Button("Keluar");
        btnLogout.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #334155; -fx-border-color: #CBD5E1; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 5 12; -fx-cursor: hand;");
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox header = new HBox(14, btnToggleSidebar, lblJudulHalaman, topSpacer, lblPengguna, btnLogout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(8, 22, 8, 18));
        header.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: transparent transparent #E2E8F0 transparent;");
        setTop(header);

        HBox bookingRow = new HBox(18, formPanel, availabilityPanel);
        bookingRow.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(formPanel, Priority.NEVER);
        HBox.setHgrow(availabilityPanel, Priority.ALWAYS);
        VBox bookingLayout = new VBox(18, bookingRow);
        bookingLayout.setPadding(new Insets(22));
        bookingLayout.setFillWidth(true);
        halamanPeminjaman = buatScroll(bookingLayout);
        halamanDashboard = buatScroll(dashboardPanel);
        halamanRuangan = buatScroll(ruanganPanel);
        VBox scheduleWrapper = new VBox(tablePanel);
        scheduleWrapper.setPadding(new Insets(18));
        VBox.setVgrow(tablePanel, Priority.ALWAYS);
        halamanJadwal = scheduleWrapper;
        halamanRiwayat = riwayatPanel;
        profilPanel = new ProfilPanel(userLogin);
        halamanProfil = buatScroll(profilPanel);
        halamanTemplate = buatScroll(jadwalTetapPanel);
        halamanPengguna = penggunaPanel;

        areaKonten = new StackPane();
        areaKonten.setStyle("-fx-background-color: #F1F5F9;");
        setCenter(areaKonten);
        URL css = MainView.class.getResource("siruang.css");
        if (css != null) getStylesheets().add(css.toExternalForm());

        aturKonten(halamanDashboard, "Dashboard", btnDashboard);
        btnDashboard.setOnAction(e -> aturKonten(halamanDashboard, "Dashboard", btnDashboard));
        btnRuangan.setOnAction(e -> aturKonten(halamanRuangan, "Daftar Ruangan", btnRuangan));
        btnPeminjaman.setOnAction(e -> aturKonten(halamanPeminjaman, "Peminjaman Ruangan", btnPeminjaman));
        btnJadwal.setOnAction(e -> aturKonten(halamanJadwal, "Jadwal Ruangan", btnJadwal));
        btnTemplate.setOnAction(e -> aturKonten(halamanTemplate, "Kelola Jadwal", btnTemplate));
        btnPengguna.setOnAction(e -> aturKonten(halamanPengguna, "Kelola Pengguna", btnPengguna));
        btnRiwayat.setOnAction(e -> aturKonten(halamanRiwayat, "Riwayat Peminjaman", btnRiwayat));
        btnProfil.setOnAction(e -> aturKonten(halamanProfil, "Profil Saya", btnProfil));
        btnToggleSidebar.setOnAction(e -> toggleSidebar());
        dashboardPanel.getBtnBukaJadwal().setOnAction(e -> bukaTabJadwal());
        dashboardPanel.getBtnTinjauPengajuan().setOnAction(e -> {
            if (isAdmin) bukaTabPengajuanMenunggu();
            else bukaTabRiwayat();
        });
        dashboardPanel.getBtnAjukanPeminjaman().setOnAction(e -> bukaTabPeminjaman());
        dashboardPanel.getBtnBukaRiwayat().setOnAction(e -> bukaTabRiwayat());
        ruanganPanel.setAksiPilih(ruang -> {
            formPanel.setRuanganTerpilih(ruang);
            bukaTabPeminjaman();
        });
        widthProperty().addListener((obs, lama, baru) -> aturTataLetakPeminjaman(bookingLayout, bookingRow, baru.doubleValue()));
        aturTataLetakPeminjaman(bookingLayout, bookingRow, 1200);
    }

    private ScrollPane buatScroll(Node konten) {
        ScrollPane scroll = new ScrollPane(konten);
        scroll.setFitToWidth(true);
        scroll.setPannable(true);
        scroll.setStyle("-fx-background: #F1F5F9; -fx-background-color: #F1F5F9;");
        return scroll;
    }

    private StackPane buatIkonNavigasi(String dataSvg, Button pemilikTombol) {
        SVGPath ikon = new SVGPath();
        ikon.setContent(dataSvg);
        ikon.setFill(Color.TRANSPARENT);
        ikon.strokeProperty().bind(pemilikTombol.textFillProperty());
        ikon.setStrokeWidth(2.1);
        ikon.setStrokeLineCap(StrokeLineCap.ROUND);
        ikon.setStrokeLineJoin(StrokeLineJoin.ROUND);
        ikon.setScaleX(0.85);
        ikon.setScaleY(0.85);

        StackPane wadah = new StackPane(ikon);
        wadah.setMinSize(22, 22);
        wadah.setPrefSize(22, 22);
        wadah.setMaxSize(22, 22);
        return wadah;
    }

    private Button buatTombolNavigasi(int indeks) {
        Button tombol = new Button(teksNavigasi[indeks]);
        tombol.setGraphic(buatIkonNavigasi(ikonNavigasi[indeks], tombol));
        tombol.setGraphicTextGap(12);
        tombol.setMaxWidth(Double.MAX_VALUE);
        tombol.setAlignment(Pos.CENTER_LEFT);
        tombol.setPadding(new Insets(11, 12, 11, 12));
        tombol.setTooltip(new Tooltip(teksNavigasi[indeks]));
        tombol.setStyle("-fx-background-color: transparent; -fx-text-fill: #475569; -fx-font-size: 12px; -fx-background-radius: 8; -fx-cursor: hand;");
        return tombol;
    }

    private ImageView buatLogo(String namaResource, double ukuran) {
        URL lokasi = MainView.class.getResource(namaResource);
        if (lokasi == null) return new ImageView();
        ImageView logo = new ImageView(new Image(lokasi.toExternalForm(), ukuran, ukuran, true, true, true));
        logo.setFitWidth(ukuran);
        logo.setFitHeight(ukuran);
        logo.setPreserveRatio(true);

        Rectangle clip = new Rectangle(ukuran, ukuran);
        clip.setArcWidth(ukuran * 0.28);
        clip.setArcHeight(ukuran * 0.28);
        logo.setClip(clip);

        return logo;
    }

    private void toggleSidebar() {
        sidebarCiut = !sidebarCiut;
        double width = sidebarCiut ? 84 : 232;
        sidebar.setPrefWidth(width);
        sidebar.setMinWidth(width);
        sidebar.setMaxWidth(width);
        sidebar.setPadding(sidebarCiut ? new Insets(18, 8, 14, 8) : new Insets(20, 14, 16, 14));
        brand.setAlignment(sidebarCiut ? Pos.CENTER : Pos.CENTER_LEFT);
        brand.setPadding(sidebarCiut ? new Insets(4, 0, 18, 0) : new Insets(4, 10, 22, 10));
        brandDetails.setVisible(!sidebarCiut);
        brandDetails.setManaged(!sidebarCiut);
        lblNavigasi.setVisible(!sidebarCiut);
        lblNavigasi.setManaged(!sidebarCiut);
        lblPeran.setVisible(!sidebarCiut);
        lblPeran.setManaged(!sidebarCiut);
        for (int i = 0; i < tombolNavigasi.length; i++) {
            Button tombol = tombolNavigasi[i];
            tombol.setText(sidebarCiut ? "" : teksNavigasi[i]);
            tombol.setGraphicTextGap(sidebarCiut ? 0 : 12);
            tombol.setAlignment(sidebarCiut ? Pos.CENTER : Pos.CENTER_LEFT);
            tombol.setPadding(sidebarCiut ? new Insets(12, 4, 12, 4) : new Insets(11, 12, 11, 12));

            if (tombol.getGraphic() instanceof StackPane wadah && !wadah.getChildren().isEmpty()) {
                Node ikon = wadah.getChildren().get(0);
                double skala = sidebarCiut ? 1.0 : 0.85;
                ikon.setScaleX(skala);
                ikon.setScaleY(skala);
            }

            boolean sedangAktif = tombol.getStyle().contains("#DBEAFE");
            String warna = sedangAktif
                    ? "-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8; -fx-font-weight: bold;"
                    : "-fx-background-color: transparent; -fx-text-fill: #475569; -fx-font-weight: normal;";
            tombol.setStyle(warna + " -fx-font-size: 12px; -fx-background-radius: 8; -fx-cursor: hand;");
        }
    }

    private void aturTataLetakPeminjaman(VBox layout, HBox baris, double lebarJendela) {
        if (lebarJendela < 1120) {
            if (layout.getChildren().size() != 2 || layout.getChildren().get(0) == baris) {
                baris.getChildren().clear();
                layout.getChildren().setAll(formPanel, availabilityPanel);
            }
            formPanel.setMaxWidth(Double.MAX_VALUE);
            availabilityPanel.setMinWidth(0);
        } else {
            if (layout.getChildren().size() != 1 || layout.getChildren().get(0) != baris) {
                layout.getChildren().clear();
                baris.getChildren().setAll(formPanel, availabilityPanel);
                layout.getChildren().setAll(baris);
            }
            availabilityPanel.setMinWidth(360);
        }
    }

    private void aturKonten(Node konten, String judul, Button aktif) {
        areaKonten.getChildren().setAll(konten);
        lblJudulHalaman.setText(judul);
        for (int i = 0; i < tombolNavigasi.length; i++) {
            Button tombol = tombolNavigasi[i];
            String warna = tombol == aktif
                    ? "-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8;"
                    : "-fx-background-color: transparent; -fx-text-fill: #475569;";
            tombol.setStyle(warna + " -fx-font-size: 12px"
                    + "; -fx-font-weight: " + (tombol == aktif ? "bold" : "normal")
                    + "; -fx-background-radius: 8; -fx-cursor: hand;");
        }
    }

    public Button getBtnLogout() { return btnLogout; }
    public FormPanel getFormPanel() { return formPanel; }
    public AvailabilityPanel getAvailabilityPanel() { return availabilityPanel; }
    public void tampilkanHasilKetersediaan(List<Ruangan> tersedia, LocalDate tanggal,
                                           LocalTime mulai, LocalTime selesai,
                                           int kapasitasMinimum, Ruangan terpilih) {
        availabilityPanel.tampilkanHasil(tersedia, tanggal, mulai, selesai,
                kapasitasMinimum, terpilih, formPanel::setRuanganTerpilih);
    }
    public JadwalTablePanel getTablePanel() { return tablePanel; }
    public DashboardPanel getDashboardPanel() { return dashboardPanel; }
    public RiwayatPanel getRiwayatPanel() { return riwayatPanel; }
    public RuanganPanel getRuanganPanel() { return ruanganPanel; }
    public JadwalTetapPanel getJadwalTetapPanel() { return jadwalTetapPanel; }
    public ProfilPanel getProfilPanel() { return profilPanel; }
    public void bukaTabJadwal() { aturKonten(halamanJadwal, "Jadwal Ruangan", btnJadwal); }
    public void bukaTabPengajuanMenunggu() {
        if (!isAdmin) return;
        tablePanel.getTxtKeyword().clear();
        tablePanel.getDpFilterTanggal().setValue(null);
        tablePanel.getCbFilterStatus().setValue(model.Jadwal.STATUS_MENUNGGU);
        bukaTabJadwal();
        tablePanel.getBtnCari().fire();
    }
    public void bukaTabPeminjaman() { aturKonten(halamanPeminjaman, "Peminjaman Ruangan", btnPeminjaman); }
    public void bukaTabRiwayat() { aturKonten(halamanRiwayat, "Riwayat Peminjaman", btnRiwayat); }
    public void bukaTabTemplate() { if (isAdmin) aturKonten(halamanTemplate, "Kelola Jadwal", btnTemplate); }
    public PenggunaPanel getPenggunaPanel() { return penggunaPanel; }
}
