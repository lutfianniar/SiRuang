package controller;

import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Pengguna;
import service.JadwalManager;
import service.StatusUpdaterTask;
import view.LoginView;
import view.MainView;
import view.WindowFrame;

public class AuthController {
    private final Stage primaryStage;
    private final JadwalManager manager;

    private StatusUpdaterTask updaterTask;
    private Thread updaterThread;

    public AuthController(Stage primaryStage, JadwalManager manager) {
        this.primaryStage = primaryStage;
        this.manager = manager;
    }

    public void tampilkanLogin() {
        hentikanBackgroundTask();

        LoginView loginView = new LoginView();
        loginView.getBtnLogin().setOnAction(e -> prosesLogin(loginView));
        loginView.getTxtId().setOnAction(e -> prosesLogin(loginView));
        loginView.getTxtPassword().setOnAction(e -> prosesLogin(loginView));

        Scene scene = new Scene(new WindowFrame(primaryStage, loginView), 920, 668);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    private void prosesLogin(LoginView loginView) {
        String id = loginView.getTxtId().getText() == null ? "" : loginView.getTxtId().getText().trim();
        String password = loginView.getTxtPassword().getText() == null ? "" : loginView.getTxtPassword().getText();

        if (id.isEmpty() || password.isEmpty()) {
            loginView.tampilkanError("ID Pengguna dan Kata Sandi wajib diisi.");
            return;
        }

        Pengguna user = manager.autentikasi(id, password);
        if (user == null) {
            loginView.tampilkanError("Login gagal. Periksa kembali ID Pengguna atau Kata Sandi Anda.");
            return;
        }

        loginView.sembunyikanError();
        bukaHalamanUtama(user);
    }

    private void bukaHalamanUtama(Pengguna userLogin) {
        MainView mainView = new MainView(userLogin);
        JadwalController jadwalController = new JadwalController(manager, userLogin, mainView);

        updaterTask = new StatusUpdaterTask(manager, jadwalController::muatUlangTabelSesuaiFilter);
        updaterThread = new Thread(updaterTask, "SiRuang-StatusUpdater");
        updaterThread.setDaemon(true);
        updaterThread.start();

        mainView.getBtnLogout().setOnAction(e -> tampilkanLogin());

        Scene mainScene = new Scene(new WindowFrame(primaryStage, mainView), 1280, 768);
        primaryStage.setScene(mainScene);
        primaryStage.centerOnScreen();
    }

    public void hentikanBackgroundTask() {
        if (updaterTask != null) {
            updaterTask.stopTask();
            updaterTask = null;
        }
        if (updaterThread != null && updaterThread.isAlive()) {
            updaterThread.interrupt();
            updaterThread = null;
        }
    }
}
