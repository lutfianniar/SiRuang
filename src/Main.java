import controller.AuthController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import service.FileHandler;
import service.JadwalManager;

public class Main extends Application {
    private AuthController authController;

    @Override
    public void start(Stage primaryStage) {
        FileHandler fileHandler = new FileHandler();
        JadwalManager manager = new JadwalManager(fileHandler);

        primaryStage.setTitle("SiRuang - Sistem Manajemen Peminjaman Ruangan FATISDA");
        primaryStage.initStyle(StageStyle.UNDECORATED);
        primaryStage.setMinWidth(880);
        primaryStage.setMinHeight(620);

        authController = new AuthController(primaryStage, manager);
        authController.tampilkanLogin();
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (authController != null) {
            authController.hentikanBackgroundTask();
        }
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
