package view;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/** Dialog modal SiRuang tanpa bingkai sistem, dengan header, tombol, dan tata letak konsisten. */
public final class ModernDialog extends Stage {

    public enum Tone { INFO, SUCCESS, WARNING, ERROR, CONFIRMATION, NEUTRAL }
    public enum ActionStyle { PRIMARY, SECONDARY, DANGER }

    public static final class Action {
        private final String id;
        private final String label;
        private final ActionStyle style;

        public Action(String id, String label, ActionStyle style) {
            this.id = id;
            this.label = label;
            this.style = style;
        }

        public static Action primary(String id, String label) {
            return new Action(id, label, ActionStyle.PRIMARY);
        }

        public static Action secondary(String id, String label) {
            return new Action(id, label, ActionStyle.SECONDARY);
        }

        public static Action danger(String id, String label) {
            return new Action(id, label, ActionStyle.DANGER);
        }
    }

    private String actionDipilih;
    private final double offsetX[] = new double[1];
    private final double offsetY[] = new double[1];

    public ModernDialog(Window pemilik, String judul, String subjudul, Node konten,
                        Tone tone, double lebar, Action... aksi) {
        initStyle(StageStyle.TRANSPARENT);
        initModality(pemilik == null ? Modality.APPLICATION_MODAL : Modality.WINDOW_MODAL);
        if (pemilik != null) initOwner(pemilik);
        setTitle(judul == null ? "SiRuang" : judul);
        setResizable(false);

        Label ikon = new Label(simbol(tone));
        ikon.setMinSize(38, 38);
        ikon.setPrefSize(38, 38);
        ikon.setAlignment(Pos.CENTER);
        ikon.setStyle("-fx-background-color: " + warnaLatar(tone) + "; -fx-text-fill: "
                + warnaTeks(tone) + "; -fx-background-radius: 12; -fx-font-size: 19px; -fx-font-weight: bold;");

        Label lblJudul = new Label(judul == null ? "Informasi" : judul);
        lblJudul.getStyleClass().add("modern-dialog-title");
        Label lblSubjudul = new Label(subjudul == null ? "SiRuang · Sistem Peminjaman Ruangan" : subjudul);
        lblSubjudul.getStyleClass().add("modern-dialog-subtitle");
        VBox judulBox = new VBox(3, lblJudul, lblSubjudul);
        HBox.setHgrow(judulBox, Priority.ALWAYS);

        Button tutup = new Button("×");
        tutup.getStyleClass().add("modern-dialog-close");
        tutup.setFocusTraversable(false);
        tutup.setOnAction(e -> close());
        HBox header = new HBox(12, ikon, judulBox, tutup);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 22, 16, 22));
        header.getStyleClass().add("modern-dialog-header");
        header.setOnMousePressed(e -> {
            offsetX[0] = e.getScreenX() - getX();
            offsetY[0] = e.getScreenY() - getY();
        });
        header.setOnMouseDragged(e -> {
            setX(e.getScreenX() - offsetX[0]);
            setY(e.getScreenY() - offsetY[0]);
        });

        VBox areaKonten = new VBox(konten == null ? new Region() : konten);
        areaKonten.setPadding(new Insets(18, 22, 16, 22));
        areaKonten.getStyleClass().add("modern-dialog-content");
        if (konten instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
            VBox.setVgrow(region, Priority.ALWAYS);
        }

        HBox footer = new HBox(9);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(12, 22, 20, 22));
        footer.getStyleClass().add("modern-dialog-footer");
        List<Action> daftarAksi = new ArrayList<>(List.of(aksi));
        for (Action item : daftarAksi) {
            Button tombol = new Button(item.label);
            tombol.getStyleClass().add("modern-dialog-action");
            tombol.getStyleClass().add(switch (item.style) {
                case PRIMARY -> "modern-dialog-primary";
                case SECONDARY -> "modern-dialog-secondary";
                case DANGER -> "modern-dialog-danger";
            });
            tombol.setOnAction(e -> {
                actionDipilih = item.id;
                close();
            });
            footer.getChildren().add(tombol);
        }

        VBox kartu = new VBox(header, areaKonten, footer);
        kartu.setPrefWidth(lebar);
        kartu.setMinWidth(lebar);
        kartu.setMaxWidth(lebar);
        kartu.getStyleClass().add("modern-dialog-card");

        StackPane root = new StackPane(kartu);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("modern-dialog-root");
        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        URL css = ModernDialog.class.getResource("siruang.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) close();
        });
        setScene(scene);
    }

    private String simbol(Tone tone) {
        if (tone == null) return "S";
        return switch (tone) {
            case SUCCESS -> "✓";
            case WARNING -> "!";
            case ERROR -> "×";
            case CONFIRMATION -> "?";
            case INFO -> "i";
            case NEUTRAL -> "S";
        };
    }

    private String warnaLatar(Tone tone) {
        if (tone == Tone.ERROR) return "#FEE2E2";
        if (tone == Tone.WARNING) return "#FEF3C7";
        if (tone == Tone.SUCCESS) return "#DCFCE7";
        return "#DBEAFE";
    }

    private String warnaTeks(Tone tone) {
        if (tone == Tone.ERROR) return "#B91C1C";
        if (tone == Tone.WARNING) return "#B45309";
        if (tone == Tone.SUCCESS) return "#15803D";
        return "#1D4ED8";
    }

    /** Menampilkan dialog dan mengembalikan ID tombol aksi; null berarti ditutup/dibatalkan. */
    public String open() {
        sizeToScene();
        centerOnScreen();
        showAndWait();
        return actionDipilih;
    }
}
