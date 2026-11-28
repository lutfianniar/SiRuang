package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LoginView extends VBox {
    private final TextField txtId;
    private final PasswordField txtPassword;
    private final Button btnLogin;
    private final Label lblError;

    public LoginView() {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(32));
        setStyle("-fx-background-color: #F1F5F9;");

        VBox card = new VBox(12);
        card.setMaxWidth(420);
        card.setPadding(new Insets(30));
        card.setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-radius: 12;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(15, 23, 42, 0.08), 16, 0, 0, 4);"
        );

        Label lblJudul = new Label("SiRuang FATISDA");
        lblJudul.setFont(Font.font("System", FontWeight.BOLD, 24));
        lblJudul.setStyle("-fx-text-fill: #1E3A8A;");

        Label lblSubjudul = new Label("Sistem Manajemen Peminjaman Ruangan Kampus");
        lblSubjudul.setFont(Font.font("System", 13));
        lblSubjudul.setStyle("-fx-text-fill: #64748B;");

        Label lblId = new Label("ID Pengguna (NIP / NIM / ID Admin)");
        lblId.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        lblId.setStyle("-fx-text-fill: #334155;");

        txtId = new TextField();
        txtId.setPromptText("Contoh: ADM01, DSN01, atau ID Mahasiswa");
        txtId.setPrefHeight(38);
        txtId.setStyle(
                "-fx-background-radius: 6;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-radius: 6;" +
                "-fx-padding: 0 10 0 10;"
        );

        Label lblPassword = new Label("Kata Sandi");
        lblPassword.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        lblPassword.setStyle("-fx-text-fill: #334155;");

        txtPassword = new PasswordField();
        txtPassword.setPromptText("Masukkan kata sandi");
        txtPassword.setPrefHeight(38);
        txtPassword.setStyle(
                "-fx-background-radius: 6;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-radius: 6;" +
                "-fx-padding: 0 10 0 10;"
        );

        lblError = new Label();
        lblError.setWrapText(true);
        lblError.setManaged(false);
        lblError.setVisible(false);
        lblError.setStyle(
                "-fx-text-fill: #B91C1C;" +
                "-fx-background-color: #FEE2E2;" +
                "-fx-padding: 8 10 8 10;" +
                "-fx-background-radius: 6;" +
                "-fx-font-size: 12px;"
        );

        btnLogin = new Button("Masuk");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setPrefHeight(40);
        btnLogin.setFont(Font.font("System", FontWeight.BOLD, 13));
        btnLogin.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );

        VBox boxPanduan = new VBox(4);
        boxPanduan.setPadding(new Insets(10));
        boxPanduan.setStyle(
                "-fx-background-color: #F8FAFC;" +
                "-fx-border-color: #E2E8F0;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;"
        );

        Label lblPanduanJudul = new Label("Panduan Akun Demo:");
        lblPanduanJudul.setFont(Font.font("System", FontWeight.BOLD, 11));
        lblPanduanJudul.setStyle("-fx-text-fill: #475569;");

        Label lblPanduanIsi = new Label(
                "• Admin: ADM01 / admin123\n" +
                "• Dosen: DSN01 s.d. DSN19 / dosen123\n" +
                "• Mahasiswa: sesuai ID di data/users.csv / mhs123"
        );
        lblPanduanIsi.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");

        boxPanduan.getChildren().addAll(lblPanduanJudul, lblPanduanIsi);

        card.getChildren().addAll(
                lblJudul,
                lblSubjudul,
                new Separator(),
                lblId,
                txtId,
                lblPassword,
                txtPassword,
                lblError,
                btnLogin,
                boxPanduan
        );

        getChildren().add(card);
    }

    public TextField getTxtId() {
        return txtId;
    }

    public PasswordField getTxtPassword() {
        return txtPassword;
    }

    public Button getBtnLogin() {
        return btnLogin;
    }

    public void tampilkanError(String pesan) {
        lblError.setText(pesan);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    public void sembunyikanError() {
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
