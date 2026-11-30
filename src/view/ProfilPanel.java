package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Pengguna;

/** Halaman profil ringkas sesuai informasi akun yang tersedia saat ini. */
public class ProfilPanel extends VBox {
    private final PasswordField txtPasswordLama = new PasswordField();
    private final PasswordField txtPasswordBaru = new PasswordField();
    private final PasswordField txtKonfirmasi = new PasswordField();
    private final Button btnUbahPassword = new Button("Simpan Kata Sandi Baru");
    private final Label lblPesanPassword = new Label();

    public ProfilPanel(Pengguna pengguna) {
        setSpacing(18);
        setPadding(new Insets(26));
        setStyle("-fx-background-color: #F1F5F9;");

        Label judul = new Label("Profil Pengguna");
        judul.setFont(Font.font("System", FontWeight.BOLD, 22));
        judul.setStyle("-fx-text-fill: #0F172A;");
        Label keterangan = new Label("Informasi akun yang sedang digunakan.");
        keterangan.setStyle("-fx-text-fill: #64748B;");

        String inisial = pengguna.getNama() == null || pengguna.getNama().isBlank()
                ? "?" : pengguna.getNama().trim().substring(0, 1).toUpperCase();
        Label avatar = new Label(inisial);
        avatar.setMinSize(72, 72);
        avatar.setAlignment(Pos.CENTER);
        avatar.setFont(Font.font("System", FontWeight.BOLD, 28));
        avatar.setStyle("-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8; -fx-background-radius: 40;");

        Label nama = new Label(pengguna.getNama());
        nama.setFont(Font.font("System", FontWeight.BOLD, 20));
        nama.setStyle("-fx-text-fill: #0F172A;");
        Label peran = new Label(pengguna.getPeran());
        peran.setStyle("-fx-background-color: #E0E7FF; -fx-text-fill: #3730A3; -fx-padding: 5 10; -fx-background-radius: 12; -fx-font-weight: bold;");
        VBox identitas = new VBox(8, nama, peran);
        identitas.setAlignment(Pos.CENTER_LEFT);
        HBox ringkasan = new HBox(16, avatar, identitas);
        ringkasan.setAlignment(Pos.CENTER_LEFT);

        VBox detail = new VBox(12,
                buatBaris("ID Pengguna", pengguna.getIdPengguna()),
                buatBaris("Nama", pengguna.getNama()),
                buatBaris("Peran", pengguna.getPeran()),
                buatBaris("Program studi", pengguna.getProdi()),
                buatBaris("Batas durasi peminjaman", pengguna.getMaksimalDurasiJam() + " jam"));
        detail.setPadding(new Insets(18));
        detail.setMaxWidth(620);
        detail.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #CBD5E1; -fx-border-radius: 10;");

        Label catatan = new Label("Informasi profil mengikuti akun yang tersedia di data aplikasi. Kata sandi lama tidak pernah ditampilkan.");
        catatan.setWrapText(true);
        catatan.setMaxWidth(620);
        catatan.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        Label judulPassword = new Label("Keamanan akun");
        judulPassword.setFont(Font.font("System", FontWeight.BOLD, 16));
        judulPassword.setStyle("-fx-text-fill: #0F172A;");
        txtPasswordLama.setPromptText("Kata sandi saat ini");
        txtPasswordBaru.setPromptText("Kata sandi baru (minimal 6 karakter)");
        txtKonfirmasi.setPromptText("Ulangi kata sandi baru");
        for (PasswordField field : new PasswordField[]{txtPasswordLama, txtPasswordBaru, txtKonfirmasi}) {
            field.setMaxWidth(420);
            field.setPrefHeight(38);
        }
        btnUbahPassword.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 9 14; -fx-cursor: hand;");
        lblPesanPassword.setWrapText(true);
        lblPesanPassword.setMaxWidth(420);
        VBox keamanan = new VBox(11, judulPassword, txtPasswordLama, txtPasswordBaru, txtKonfirmasi,
                btnUbahPassword, lblPesanPassword);
        keamanan.setPadding(new Insets(18));
        keamanan.setMaxWidth(620);
        keamanan.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #CBD5E1; -fx-border-radius: 10;");
        getChildren().addAll(judul, keterangan, ringkasan, detail, catatan, keamanan);
    }

    private HBox buatBaris(String label, String nilai) {
        Label lbl = new Label(label);
        lbl.setPrefWidth(210);
        lbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        Label val = new Label(nilai == null ? "-" : nilai);
        val.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 13px; -fx-font-weight: bold;");
        return new HBox(12, lbl, val);
    }

    public PasswordField getPasswordLama() { return txtPasswordLama; }
    public PasswordField getPasswordBaru() { return txtPasswordBaru; }
    public PasswordField getKonfirmasiPassword() { return txtKonfirmasi; }
    public Button getBtnUbahPassword() { return btnUbahPassword; }
    public void tampilkanPesanPassword(String pesan, boolean sukses) {
        lblPesanPassword.setText(pesan);
        lblPesanPassword.setStyle(sukses
                ? "-fx-text-fill: #15803D; -fx-font-size: 12px;"
                : "-fx-text-fill: #B91C1C; -fx-font-size: 12px;");
    }
    public void bersihkanFormPassword() {
        txtPasswordLama.clear();
        txtPasswordBaru.clear();
        txtKonfirmasi.clear();
    }
}
