package mx.kevinvelazquez.gui.launcher;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Ventana principal del proyecto. Muestra un boton por cada libreria grafica
 * investigada (Swing, JavaFX y SWT) y, al presionarlo, abre en un proceso
 * Java independiente la ventana de demostracion de esa libreria.
 *
 * Cada demo se lanza en su propia JVM -en vez de en un hilo de esta misma
 * aplicacion- porque Swing/AWT, JavaFX y SWT compiten por el mismo bucle de
 * eventos nativo del sistema operativo. En macOS, ademas, SWT exige que el
 * Display se cree en el primer hilo del proceso (bandera -XstartOnFirstThread),
 * algo que solo puede fijarse al iniciar la JVM y que entraria en conflicto
 * con Swing si convivieran en el mismo proceso.
 */
public class Launcher extends JFrame {

    private static final String SWING_MAIN = "mx.kevinvelazquez.gui.swing.SwingDemo";
    private static final String JAVAFX_MAIN = "mx.kevinvelazquez.gui.javafx.JavaFxLauncher";
    private static final String SWT_MAIN = "mx.kevinvelazquez.gui.swt.SwtDemo";

    public Launcher() {
        super("Librerias de interfaz grafica para Java");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        JLabel header = new JLabel(
                "<html><div style='text-align:center'>Selecciona una libreria para ver el diseño<br>"
                        + "de sus 5 elementos graficos en una ventana independiente.</div></html>",
                SwingConstants.CENTER);
        header.setBorder(BorderFactory.createEmptyBorder(16, 16, 4, 16));
        add(header, BorderLayout.NORTH);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.setBorder(BorderFactory.createEmptyBorder(8, 40, 24, 40));

        buttons.add(createLibraryButton("Swing", "Libreria A - incluida en el JDK", SWING_MAIN, false));
        buttons.add(Box.createVerticalStrut(16));
        buttons.add(createLibraryButton("JavaFX", "Libreria B - modulo org.openjfx", JAVAFX_MAIN, false));
        buttons.add(Box.createVerticalStrut(16));
        buttons.add(createLibraryButton("SWT (Standard Widget Toolkit)", "Libreria C - binarios nativos por SO/arquitectura", SWT_MAIN, true));

        add(buttons, BorderLayout.CENTER);

        setSize(460, 360);
        setLocationRelativeTo(null);
    }

    private JPanel createLibraryButton(String title, String subtitle, String mainClass, boolean isSwt) {
        JButton button = new JButton("<html><div style='text-align:center'><b>" + title
                + "</b><br><span style='font-size:85%'>" + subtitle + "</span></div></html>");
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(380, 56));
        button.setFocusPainted(false);
        button.addActionListener(e -> launchDemo(mainClass, isSwt));

        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.add(button);
        return wrapper;
    }

    /**
     * Lanza la clase indicada en una JVM nueva, con el jar nativo de SWT y el
     * de JavaFX correctos para este SO ya en su classpath.
     */
    private void launchDemo(String mainClass, boolean isSwt) {
        try {
            String javaBin = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";

            List<String> command = new ArrayList<>();
            command.add(javaBin);

            boolean isMac = System.getProperty("os.name", "").toLowerCase().contains("mac");
            if (isSwt && isMac) {
                // Requisito obligatorio de SWT/Cocoa: el Display debe crearse
                // en el primer hilo de la JVM en macOS.
                command.add("-XstartOnFirstThread");
            }

            command.add("-cp");
            command.add(buildChildClasspath());
            command.add(mainClass);

            new ProcessBuilder(command).inheritIO().start();
        } catch (IOException | URISyntaxException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo iniciar la demostracion:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Construye el classpath para las demos combinando la ubicacion de las
     * clases de este mismo lanzador (carpeta target/classes o el jar, segun
     * como se haya empaquetado/ejecutado) con la lista de dependencias del
     * recurso classpath.txt generado por maven-dependency-plugin.
     *
     * Se evita deliberadamente System.getProperty("java.class.path"): su
     * valor depende de como se inicio este proceso y no es confiable en
     * todos los entornos (por ejemplo, "mvn exec:java" ejecuta la clase
     * principal dentro de la JVM de Maven, donde esa propiedad apunta a los
     * jars internos de Maven y no a las dependencias del proyecto). Leer
     * classpath.txt como recurso funciona igual desde NetBeans, "mvn
     * exec:java"/"exec:exec", "java -cp" o "java -jar".
     */
    private String buildChildClasspath() throws IOException, URISyntaxException {
        File self = new File(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        StringBuilder classpath = new StringBuilder(self.getPath());

        try (InputStream in = Launcher.class.getResourceAsStream("/classpath.txt")) {
            if (in != null) {
                String dependencies = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
                if (!dependencies.isEmpty()) {
                    classpath.append(File.pathSeparator).append(dependencies);
                }
            }
        }

        return classpath.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Launcher().setVisible(true));
    }
}
