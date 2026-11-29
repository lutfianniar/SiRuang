package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.shape.Rectangle;

/** Bingkai jendela SiRuang dengan titlebar bertema aplikasi dan kontrol ukuran. */
public class WindowFrame extends VBox {
    private static final double RESIZE_MARGIN = 7;

    private final Stage stage;
    private final HBox titleBar;
    private final Button maximizeButton;
    private ResizeEdge resizeEdge = ResizeEdge.NONE;
    private double pointerX;
    private double pointerY;
    private double initialX;
    private double initialY;
    private double initialWidth;
    private double initialHeight;

    public WindowFrame(Stage stage, Node content) {
        this.stage = stage;
        getStyleClass().add("window-frame");

        ImageView logo = buatLogo("/assets/logo2-siruang.jpg", 22);
        Node mark = logo == null ? new Label("SiR") : logo;
        if (mark instanceof Label fallback) fallback.getStyleClass().add("window-brand-mark");
        Label title = new Label("SiRuang");
        title.getStyleClass().add("window-caption");
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        HBox identity = new HBox(8, mark, title);
        identity.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button minimizeButton = createControlButton("−", "Minimalkan", false);
        maximizeButton = createControlButton("□", "Maksimalkan", false);
        Button closeButton = createControlButton("×", "Tutup", true);
        minimizeButton.setOnAction(event -> stage.setIconified(true));
        maximizeButton.setOnAction(event -> toggleMaximize());
        closeButton.setOnAction(event -> stage.close());
        HBox controls = new HBox(2, minimizeButton, maximizeButton, closeButton);
        controls.setAlignment(Pos.CENTER_RIGHT);

        titleBar = new HBox(10, mark, identity, spacer, controls);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(0, 8, 0, 14));
        titleBar.getStyleClass().add("window-titlebar");
        titleBar.setMinHeight(48);
        titleBar.setPrefHeight(48);
        titleBar.setMaxHeight(48);

        getChildren().addAll(titleBar, content);
        VBox.setVgrow(content, Priority.ALWAYS);
        setMinSize(0, 0);
        setOnMouseMoved(this::updateResizeCursor);
        setOnMousePressed(this::beginPointerOperation);
        setOnMouseDragged(this::performPointerOperation);
        setOnMouseReleased(event -> finishPointerOperation());
        setOnMouseExited(event -> {
            if (resizeEdge == ResizeEdge.NONE) setCursor(javafx.scene.Cursor.DEFAULT);
        });
        titleBar.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && event.getTarget() instanceof Node target && !isControlButton(target)) {
                toggleMaximize();
            }
        });
        stage.maximizedProperty().addListener((observable, wasMaximized, isMaximized) -> {
            maximizeButton.setText(isMaximized ? "❐" : "□");
            maximizeButton.setTooltip(new javafx.scene.control.Tooltip(isMaximized ? "Pulihkan" : "Maksimalkan"));
        });

        var stylesheet = WindowFrame.class.getResource("siruang.css");
        if (stylesheet != null) getStylesheets().add(stylesheet.toExternalForm());
    }

    private Button createControlButton(String text, String tooltip, boolean close) {
        Button button = new Button(text);
        button.getStyleClass().add("window-control");
        if (close) button.getStyleClass().add("window-close-control");
        button.setFocusTraversable(false);
        button.setTooltip(new javafx.scene.control.Tooltip(tooltip));
        button.setOnMousePressed(MouseEvent::consume);
        return button;
    }

    private ImageView buatLogo(String namaResource, double ukuran) {
        var lokasi = WindowFrame.class.getResource(namaResource);
        if (lokasi == null) return null;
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

    private void toggleMaximize() { stage.setMaximized(!stage.isMaximized()); }

    private void updateResizeCursor(MouseEvent event) {
        setCursor(stage.isMaximized() ? javafx.scene.Cursor.DEFAULT : edgeAt(event.getX(), event.getY()).cursor);
    }

    private void beginPointerOperation(MouseEvent event) {
        if (stage.isMaximized()) return;
        ResizeEdge edge = edgeAt(event.getX(), event.getY());
        if (edge != ResizeEdge.NONE) resizeEdge = edge;
        else if (event.getTarget() instanceof Node target && isInside(target, titleBar) && !isControlButton(target)) resizeEdge = ResizeEdge.MOVE;
        else return;
        pointerX = event.getScreenX();
        pointerY = event.getScreenY();
        initialX = stage.getX();
        initialY = stage.getY();
        initialWidth = stage.getWidth();
        initialHeight = stage.getHeight();
        event.consume();
    }

    private void performPointerOperation(MouseEvent event) {
        if (resizeEdge == ResizeEdge.NONE || stage.isMaximized()) return;
        double dx = event.getScreenX() - pointerX;
        double dy = event.getScreenY() - pointerY;
        if (resizeEdge == ResizeEdge.MOVE) {
            stage.setX(initialX + dx);
            stage.setY(initialY + dy);
            event.consume();
            return;
        }

        double minWidth = Math.max(stage.getMinWidth(), 600);
        double minHeight = Math.max(stage.getMinHeight(), 420);
        double newX = initialX, newY = initialY, newWidth = initialWidth, newHeight = initialHeight;
        if (resizeEdge.left) { newWidth = Math.max(minWidth, initialWidth - dx); newX = initialX + initialWidth - newWidth; }
        if (resizeEdge.right) newWidth = Math.max(minWidth, initialWidth + dx);
        if (resizeEdge.top) { newHeight = Math.max(minHeight, initialHeight - dy); newY = initialY + initialHeight - newHeight; }
        if (resizeEdge.bottom) newHeight = Math.max(minHeight, initialHeight + dy);
        stage.setX(newX);
        stage.setY(newY);
        stage.setWidth(newWidth);
        stage.setHeight(newHeight);
        event.consume();
    }

    private void finishPointerOperation() { resizeEdge = ResizeEdge.NONE; }

    private ResizeEdge edgeAt(double x, double y) {
        boolean left = x <= RESIZE_MARGIN, right = x >= getWidth() - RESIZE_MARGIN;
        boolean top = y <= RESIZE_MARGIN, bottom = y >= getHeight() - RESIZE_MARGIN;
        if (top && left) return ResizeEdge.TOP_LEFT;
        if (top && right) return ResizeEdge.TOP_RIGHT;
        if (bottom && left) return ResizeEdge.BOTTOM_LEFT;
        if (bottom && right) return ResizeEdge.BOTTOM_RIGHT;
        if (left) return ResizeEdge.LEFT;
        if (right) return ResizeEdge.RIGHT;
        if (top) return ResizeEdge.TOP;
        if (bottom) return ResizeEdge.BOTTOM;
        return ResizeEdge.NONE;
    }

    private boolean isControlButton(Node target) {
        for (Node node = target; node != null && node != titleBar; node = node.getParent()) if (node instanceof Button) return true;
        return false;
    }

    private static boolean isInside(Node node, Node ancestor) {
        for (Node current = node; current != null; current = current.getParent()) if (current == ancestor) return true;
        return false;
    }

    private enum ResizeEdge {
        NONE(false, false, false, false, javafx.scene.Cursor.DEFAULT),
        MOVE(false, false, false, false, javafx.scene.Cursor.MOVE),
        LEFT(true, false, false, false, javafx.scene.Cursor.W_RESIZE),
        RIGHT(false, true, false, false, javafx.scene.Cursor.E_RESIZE),
        TOP(false, false, true, false, javafx.scene.Cursor.N_RESIZE),
        BOTTOM(false, false, false, true, javafx.scene.Cursor.S_RESIZE),
        TOP_LEFT(true, false, true, false, javafx.scene.Cursor.NW_RESIZE),
        TOP_RIGHT(false, true, true, false, javafx.scene.Cursor.NE_RESIZE),
        BOTTOM_LEFT(true, false, false, true, javafx.scene.Cursor.SW_RESIZE),
        BOTTOM_RIGHT(false, true, false, true, javafx.scene.Cursor.SE_RESIZE);

        private final boolean left, right, top, bottom;
        private final javafx.scene.Cursor cursor;
        ResizeEdge(boolean left, boolean right, boolean top, boolean bottom, javafx.scene.Cursor cursor) {
            this.left = left; this.right = right; this.top = top; this.bottom = bottom; this.cursor = cursor;
        }
    }
}
