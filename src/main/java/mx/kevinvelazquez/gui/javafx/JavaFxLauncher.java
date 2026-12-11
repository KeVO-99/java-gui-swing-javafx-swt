package mx.kevinvelazquez.gui.javafx;

/**
 * Punto de entrada que NO extiende javafx.application.Application.
 * Se usa como Main-Class en lugar de JavaFxDemo para evitar la
 * comprobacion de modulos que algunas JVM aplican cuando la clase con
 * "main" hereda directamente de Application.
 */
public final class JavaFxLauncher {

    private JavaFxLauncher() {
    }

    public static void main(String[] args) {
        JavaFxDemo.main(args);
    }
}
