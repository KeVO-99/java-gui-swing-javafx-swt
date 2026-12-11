package mx.kevinvelazquez.gui.javafx;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Demostracion de 5 elementos graficos basicos construida con JavaFX
 * (dependencia Maven org.openjfx:javafx-controls, con clasificador nativo
 * segun el sistema operativo).
 *
 * Elementos mostrados: A) Boton, B) Etiqueta, C) Campo de texto,
 * D) Casilla de verificacion, E) Lista desplegable.
 */
public class JavaFxDemo extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("Elementos graficos - JavaFX");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox topRow = new HBox(24,
                labeled("A) Boton", new Button("Presionar")),
                labeled("B) Etiqueta", new Label("Texto de ejemplo")),
                labeled("C) Campo de texto", new TextField("Escribe aqui")));
        topRow.setAlignment(Pos.CENTER);

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll("Opcion 1", "Opcion 2", "Opcion 3");
        combo.getSelectionModel().selectFirst();

        HBox bottomRow = new HBox(24,
                labeled("D) Casilla de verificacion", new CheckBox("Activar opcion")),
                labeled("E) Lista desplegable", combo));
        bottomRow.setAlignment(Pos.CENTER);

        VBox root = new VBox(20, title, topRow, bottomRow);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));

        stage.setTitle("Libreria B: JavaFX");
        stage.setScene(new Scene(root, 640, 280));
        stage.show();
    }

    private VBox labeled(String caption, javafx.scene.Node node) {
        Label label = new Label(caption);
        label.setStyle("-fx-font-size: 11px;");
        VBox box = new VBox(4, label, node);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
