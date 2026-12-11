package mx.kevinvelazquez.gui.swt;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

/**
 * Demostracion de 5 elementos graficos basicos construida con SWT
 * (Standard Widget Toolkit). Requiere el jar nativo correspondiente al
 * sistema operativo y arquitectura donde se ejecuta (ver pom.xml). En
 * macOS la JVM debe iniciarse con -XstartOnFirstThread.
 *
 * Elementos mostrados: A) Boton, B) Etiqueta, C) Campo de texto,
 * D) Casilla de verificacion, E) Lista desplegable.
 */
public class SwtDemo {

    public static void main(String[] args) {
        Display display = new Display();
        Shell shell = new Shell(display);
        shell.setText("Libreria C: SWT (Standard Widget Toolkit)");
        shell.setLayout(new GridLayout(1, false));

        Label title = new Label(shell, SWT.CENTER);
        title.setText("Elementos graficos - SWT");
        title.setFont(boldFont(display, title));
        title.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, false));

        Composite topRow = new Composite(shell, SWT.NONE);
        topRow.setLayout(new GridLayout(3, true));
        topRow.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, false));

        addLabeled(topRow, "A) Boton", parent -> {
            Button button = new Button(parent, SWT.PUSH);
            button.setText("Presionar");
            return button;
        });
        addLabeled(topRow, "B) Etiqueta", parent -> {
            Label label = new Label(parent, SWT.CENTER);
            label.setText("Texto de ejemplo");
            return label;
        });
        addLabeled(topRow, "C) Campo de texto", parent -> {
            Text text = new Text(parent, SWT.BORDER);
            text.setText("Escribe aqui");
            return text;
        });

        Composite bottomRow = new Composite(shell, SWT.NONE);
        bottomRow.setLayout(new GridLayout(2, true));
        bottomRow.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, false));

        addLabeled(bottomRow, "D) Casilla de verificacion", parent -> {
            Button checkBox = new Button(parent, SWT.CHECK);
            checkBox.setText("Activar opcion");
            return checkBox;
        });
        addLabeled(bottomRow, "E) Lista desplegable", parent -> {
            Combo combo = new Combo(parent, SWT.DROP_DOWN | SWT.READ_ONLY);
            combo.setItems("Opcion 1", "Opcion 2", "Opcion 3");
            combo.select(0);
            return combo;
        });

        shell.setSize(640, 300);
        centerOnScreen(shell);
        shell.open();

        while (!shell.isDisposed()) {
            if (!display.readAndDispatch()) {
                display.sleep();
            }
        }
        display.dispose();
    }

    @FunctionalInterface
    private interface WidgetFactory {
        org.eclipse.swt.widgets.Control create(Composite parent);
    }

    private static void addLabeled(Composite parent, String caption, WidgetFactory factory) {
        Composite cell = new Composite(parent, SWT.NONE);
        GridLayout layout = new GridLayout(1, false);
        layout.marginWidth = 8;
        layout.marginHeight = 4;
        cell.setLayout(layout);

        Label captionLabel = new Label(cell, SWT.CENTER);
        captionLabel.setText(caption);
        captionLabel.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, false));

        org.eclipse.swt.widgets.Control control = factory.create(cell);
        control.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, false));
    }

    private static org.eclipse.swt.graphics.Font boldFont(Display display, Label label) {
        org.eclipse.swt.graphics.FontData[] data = label.getFont().getFontData();
        for (org.eclipse.swt.graphics.FontData fontData : data) {
            fontData.setStyle(SWT.BOLD);
            fontData.setHeight(14);
        }
        return new org.eclipse.swt.graphics.Font(display, data);
    }

    private static void centerOnScreen(Shell shell) {
        org.eclipse.swt.graphics.Rectangle screen = shell.getDisplay().getPrimaryMonitor().getBounds();
        org.eclipse.swt.graphics.Rectangle window = shell.getBounds();
        int x = screen.x + (screen.width - window.width) / 2;
        int y = screen.y + (screen.height - window.height) / 2;
        shell.setLocation(x, y);
    }
}
