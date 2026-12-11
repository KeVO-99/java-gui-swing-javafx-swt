package mx.kevinvelazquez.gui.swing;

import javax.swing.*;
import java.awt.*;

/**
 * Demostracion de 5 elementos graficos basicos construida con Swing
 * (paquete javax.swing, incluido en el JDK, sin dependencias externas).
 *
 * Elementos mostrados: A) Boton, B) Etiqueta, C) Campo de texto,
 * D) Casilla de verificacion, E) Lista desplegable.
 */
public class SwingDemo {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SwingDemo::createAndShow);
    }

    private static void createAndShow() {
        JFrame frame = new JFrame("Libreria A: Swing");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JLabel title = new JLabel("Elementos graficos - Swing", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        frame.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(8, 24, 24, 24));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        topRow.add(labeled("A) Boton", new JButton("Presionar")));
        topRow.add(labeled("B) Etiqueta", new JLabel("Texto de ejemplo")));
        topRow.add(labeled("C) Campo de texto", new JTextField("Escribe aqui", 12)));

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        bottomRow.add(labeled("D) Casilla de verificacion", new JCheckBox("Activar opcion")));
        bottomRow.add(labeled("E) Lista desplegable", new JComboBox<>(new String[]{"Opcion 1", "Opcion 2", "Opcion 3"})));

        content.add(topRow);
        content.add(bottomRow);
        frame.add(content, BorderLayout.CENTER);

        frame.pack();
        frame.setMinimumSize(new Dimension(640, 260));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JPanel labeled(String caption, JComponent component) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel label = new JLabel(caption);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setFont(label.getFont().deriveFont(11f));

        component.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(component);
        return panel;
    }
}
