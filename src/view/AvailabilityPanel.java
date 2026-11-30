package view;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Ruangan;

/** Panel bantuan dan hasil pencarian ketersediaan ruangan. */
public class AvailabilityPanel extends VBox {
    private static final Locale LOKAL_INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", LOKAL_INDONESIA);
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");

    private List<Ruangan> ruanganTersedia = List.of();
    private LocalDate tanggal;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private int kapasitasMinimum;
    private String kodeRuanganTerpilih;
    private Consumer<Ruangan> aksiPilihRuangan;

    public AvailabilityPanel() {
        setSpacing(16);
        setPadding(new Insets(22));
        setMinWidth(360);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-border-color: #E2E8F0; -fx-border-radius: 12;");
        tampilkanPanduan();
    }

    public void tampilkanPanduan() {
        Label judul = buatJudul("Sebelum mengajukan");
        Label intro = new Label("Pastikan informasi peminjaman sudah sesuai agar pengajuan dapat diproses dengan lancar.");
        intro.setWrapText(true);
        intro.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        VBox tips = new VBox(14,
                buatTip("01", "Cek ketersediaan", "Pilih tanggal dan waktu, lalu cek ruang kosong sebelum mengirim pengajuan."),
                buatTip("02", "Sesuaikan kapasitas", "Pastikan jumlah peserta tidak melebihi kapasitas ruang."),
                buatTip("03", "Pantau status", "Pengajuan mahasiswa menunggu persetujuan admin. Status dapat dilihat di Riwayat."));
        getChildren().setAll(judul, intro, tips);
    }

    public void tampilkanHasil(List<Ruangan> tersedia, LocalDate tanggal, LocalTime mulai,
                               LocalTime selesai, int kapasitasMinimum, Ruangan terpilih,
                               Consumer<Ruangan> aksiPilih) {
        this.ruanganTersedia = List.copyOf(tersedia);
        this.tanggal = tanggal;
        this.jamMulai = mulai;
        this.jamSelesai = selesai;
        this.kapasitasMinimum = kapasitasMinimum;
        this.kodeRuanganTerpilih = terpilih == null ? null : terpilih.getKodeRuang();
        this.aksiPilihRuangan = aksiPilih;
        renderHasil();
    }

    private void renderHasil() {
        Label judul = buatJudul("Ruangan tersedia");
        Label jumlah = new Label(ruanganTersedia.size() + " RUANGAN");
        jumlah.setStyle("-fx-text-fill: #047857; -fx-background-color: #D1FAE5; -fx-background-radius: 20; -fx-padding: 6 10; -fx-font-size: 10px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, judul, spacer, jumlah);
        header.setAlignment(Pos.CENTER_LEFT);

        Label kriteria = new Label(tanggal.format(FORMAT_TANGGAL) + "  ·  "
                + jamMulai.format(FORMAT_JAM) + "–" + jamSelesai.format(FORMAT_JAM)
                + "  ·  Kapasitas minimal " + kapasitasMinimum + " orang");
        kriteria.setWrapText(true);
        kriteria.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        if (ruanganTersedia.isEmpty()) {
            Label ikon = new Label("—");
            ikon.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 28px; -fx-font-weight: bold;");
            Label kosong = new Label("Belum ada ruangan yang cocok");
            kosong.setFont(Font.font("System", FontWeight.BOLD, 14));
            kosong.setStyle("-fx-text-fill: #0F172A;");
            Label saran = new Label("Coba ubah tanggal atau jam, atau kurangi jumlah peserta.");
            saran.setWrapText(true);
            saran.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
            VBox emptyState = new VBox(8, ikon, kosong, saran);
            emptyState.setAlignment(Pos.CENTER);
            emptyState.setPadding(new Insets(34, 20, 34, 20));
            emptyState.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");
            getChildren().setAll(header, kriteria, emptyState);
            return;
        }

        Label instruksi = new Label("Pilih salah satu kartu untuk mengisi ruangan pada formulir.");
        instruksi.setStyle("-fx-text-fill: #475569; -fx-font-size: 11px;");
        FlowPane kartuRuangan = new FlowPane();
        kartuRuangan.setHgap(12);
        kartuRuangan.setVgap(12);
        kartuRuangan.setAlignment(Pos.TOP_LEFT);
        for (Ruangan ruangan : ruanganTersedia) {
            kartuRuangan.getChildren().add(buatKartuRuangan(ruangan));
        }

        VBox pilihan = new VBox(4);
        if (kodeRuanganTerpilih != null) {
            Ruangan dipilih = ruanganTersedia.stream()
                    .filter(r -> r.getKodeRuang().equalsIgnoreCase(kodeRuanganTerpilih))
                    .findFirst().orElse(null);
            if (dipilih != null) {
                Label terpilih = new Label("Terpilih untuk formulir: " + dipilih.getKodeRuang()
                        + " · " + dipilih.getNamaRuang());
                terpilih.setStyle("-fx-text-fill: #047857; -fx-font-size: 11px; -fx-font-weight: bold;");
                pilihan.getChildren().add(terpilih);
            }
        }
        Label catatan = new Label("Anda masih bisa mengganti pilihan sebelum mengirim pengajuan.");
        catatan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");
        pilihan.getChildren().add(catatan);
        getChildren().setAll(header, kriteria, instruksi, kartuRuangan, pilihan);
    }

    private VBox buatKartuRuangan(Ruangan ruangan) {
        boolean dipilih = kodeRuanganTerpilih != null
                && ruangan.getKodeRuang().equalsIgnoreCase(kodeRuanganTerpilih);
        Label kode = new Label(ruangan.getKodeRuang());
        kode.setStyle("-fx-text-fill: #1D4ED8; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label status = new Label("TERSEDIA");
        status.setStyle("-fx-text-fill: #047857; -fx-background-color: #D1FAE5; -fx-background-radius: 20; -fx-padding: 4 8; -fx-font-size: 9px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(6, kode, spacer, status);
        header.setAlignment(Pos.CENTER_LEFT);

        Label nama = new Label(ruangan.getNamaRuang());
        nama.setFont(Font.font("System", FontWeight.BOLD, 14));
        nama.setWrapText(true);
        nama.setStyle("-fx-text-fill: #0F172A;");
        Label jenis = new Label(ruangan.getJenisRuangan());
        jenis.setStyle("-fx-text-fill: #1D4ED8; -fx-background-color: #EFF6FF; -fx-background-radius: 20; -fx-padding: 4 8; -fx-font-size: 9px; -fx-font-weight: bold;");
        Label kapasitas = new Label("Kapasitas " + ruangan.getKapasitas() + " orang");
        kapasitas.setStyle("-fx-text-fill: #334155; -fx-font-size: 11px;");
        String fasilitasText = ruangan.getDetailFasilitas();
        if (fasilitasText == null || fasilitasText.isBlank() || "-".equals(fasilitasText.trim())) {
            fasilitasText = "Fasilitas belum dicantumkan";
        }
        Label fasilitas = new Label(fasilitasText);
        fasilitas.setWrapText(true);
        fasilitas.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");

        Button pilih = new Button(dipilih ? "Dipilih  ✓" : "Pilih Ruangan");
        pilih.setMaxWidth(Double.MAX_VALUE);
        pilih.setStyle(dipilih
                ? "-fx-background-color: #ECFDF5; -fx-text-fill: #047857; -fx-border-color: #A7F3D0; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 8 12; -fx-font-weight: bold; -fx-cursor: hand;"
                : "-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-background-radius: 7; -fx-padding: 8 12; -fx-font-weight: bold; -fx-cursor: hand;");
        pilih.setOnAction(e -> {
            kodeRuanganTerpilih = ruangan.getKodeRuang();
            if (aksiPilihRuangan != null) {
                aksiPilihRuangan.accept(ruangan);
            }
            renderHasil();
        });

        VBox kartu = new VBox(9, header, nama, jenis, kapasitas, fasilitas, pilih);
        kartu.setPadding(new Insets(14));
        kartu.setPrefWidth(245);
        kartu.setMinWidth(220);
        kartu.setMaxWidth(245);
        kartu.setStyle(dipilih
                ? "-fx-background-color: #F8FBFF; -fx-background-radius: 10; -fx-border-color: #93C5FD; -fx-border-radius: 10;"
                : "-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");
        return kartu;
    }

    private Label buatJudul(String teks) {
        Label judul = new Label(teks);
        judul.setFont(Font.font("System", FontWeight.BOLD, 17));
        judul.setStyle("-fx-text-fill: #0F172A;");
        return judul;
    }

    private HBox buatTip(String nomor, String judul, String deskripsi) {
        Label angka = new Label(nomor);
        angka.setMinSize(30, 30);
        angka.setAlignment(Pos.CENTER);
        angka.setStyle("-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8; -fx-background-radius: 20; -fx-font-weight: bold;");
        Label nama = new Label(judul);
        nama.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label info = new Label(deskripsi);
        info.setWrapText(true);
        info.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        VBox text = new VBox(4, nama, info);
        HBox row = new HBox(11, angka, text);
        row.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(text, Priority.ALWAYS);
        return row;
    }
}
