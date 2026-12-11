# Librerias de interfaz grafica para Java: Swing, JavaFX y SWT

Proyecto Maven que compara tres librerias de interfaz grafica de Java. Una
ventana lanzadora (Swing) permite abrir, cada una en su propia ventana, una
demostracion equivalente de **5 elementos graficos** construida con:

- **Swing** (`javax.swing`, incluida en el JDK)
- **JavaFX** (`org.openjfx:javafx-controls`)
- **SWT / Standard Widget Toolkit** (`org.eclipse.platform:org.eclipse.swt.*`)

Cada ventana de demostracion muestra los mismos 5 controles para poder
comparar el resultado visual de cada libreria: A) Boton, B) Etiqueta,
C) Campo de texto, D) Casilla de verificacion, E) Lista desplegable.

## Estructura

```
pom.xml
src/main/java/mx/kevinvelazquez/gui/
    launcher/Launcher.java        Ventana principal con los 3 botones
    swing/SwingDemo.java          Demo Swing
    javafx/JavaFxDemo.java        Demo JavaFX (extiende Application)
    javafx/JavaFxLauncher.java    Punto de entrada sin extender Application
    swt/SwtDemo.java              Demo SWT
run.bat                           Script de ejecucion para Windows
run.sh                            Script de ejecucion para macOS/Linux
```

## Como funciona la seleccion de dependencias por sistema operativo

JavaFX y, sobre todo, SWT **no son jars universales**: publican un binario
nativo distinto por sistema operativo y arquitectura (los `.dll` en Windows,
`.so` en Linux, `.dylib`/binarios Cocoa en macOS). `pom.xml` resuelve esto
con **perfiles de Maven activados automaticamente** segun `os.name`/`os.arch`
de la maquina donde se ejecuta el build — no hay que tocar nada a mano:

| Perfil          | Se activa en                | JavaFX (`classifier`) | Artefacto nativo de SWT |
|------------------|-----------------------------|------------------------|--------------------------|
| `windows-x64`    | Windows, arch `amd64`       | `win`                  | `org.eclipse.swt.win32.win32.x86_64` |
| `macos-x64`      | macOS, arch `x86_64`        | `mac`                  | `org.eclipse.swt.cocoa.macosx.x86_64` |
| `macos-aarch64`  | macOS, arch `aarch64` (Apple Silicon) | `mac-aarch64` | `org.eclipse.swt.cocoa.macosx.aarch64` |
| `linux-x64`      | Linux, arch `amd64`         | `linux`                | `org.eclipse.swt.gtk.linux.x86_64` |
| `linux-aarch64`  | Linux, arch `aarch64`       | `linux-aarch64`        | `org.eclipse.swt.gtk.linux.aarch64` |

Al ejecutar `mvn package` en, por ejemplo, un Windows de 64 bits, Maven
descarga automaticamente `javafx-controls-26.0.2-win.jar` y
`org.eclipse.swt.win32.win32.x86_64-3.134.0.jar`; en un Mac Apple Silicon
descargaria las variantes `mac-aarch64`/`cocoa.macosx.aarch64`, etc. El
codigo Java (`Launcher`, `SwingDemo`, `JavaFxDemo`, `SwtDemo`) es identico en
las tres plataformas.

### Por que no se genera un jar "fat/shaded"

JavaFX y SWT empaquetan en sus jars nativos archivos `.dll`/`.so` con el
**mismo nombre** (por ejemplo `msvcp140.dll`, `ucrtbase.dll`,
`vcruntime140.dll` en Windows). Si se fusionan ambos jars en un unico "fat
jar" (por ejemplo con `maven-shade-plugin`), uno de los dos conjuntos de
binarios nativos termina sobrescrito y SWT falla en tiempo de ejecucion con
`Libraries for platform win32 cannot be loaded because of incompatible
environment` (se reprodujo y confirmo este error durante el desarrollo).
Por eso el `pom.xml` usa en su lugar `maven-dependency-plugin` para copiar
cada dependencia intacta a `target/dependency/` y se ejecuta con un
classpath de multiples jars (`target/classes;target/dependency/*`).

## Requisitos

- JDK 21 o superior (probado con JDK 25) instalado y en el `PATH`.
- Maven 3.9+ (o usar el `mvnw`/una instalacion propia).
- **Linux:** SWT usa GTK; instalar los paquetes de GTK 3 del sistema
  (ya vienen preinstalados en la mayoria de escritorios Linux). En Debian/Ubuntu:
  `sudo apt install libgtk-3-0 libwebkit2gtk-4.1-0`.
- **macOS:** ninguna dependencia adicional, pero es obligatorio pasar
  `-XstartOnFirstThread` a la JVM que ejecute la demo SWT (ver mas abajo);
  `Launcher.java` ya lo hace automaticamente al abrir esa ventana.

## Compilar

```
mvn clean package
```

Esto compila las clases y copia en `target/dependency/` el jar de JavaFX y
el jar nativo de SWT correspondientes al sistema operativo/arquitectura
donde se ejecuta Maven.

## Ejecutar

**Windows**
```
run.bat
```

**macOS / Linux**
```
chmod +x run.sh   # solo la primera vez
./run.sh
```

Ambos scripts equivalen a:
```
java -cp "target/classes;target/dependency/*" mx.kevinvelazquez.gui.launcher.Launcher   (Windows, separador ;)
java -cp "target/classes:target/dependency/*" mx.kevinvelazquez.gui.launcher.Launcher   (macOS/Linux, separador :)
```

También puede ejecutarse en un solo paso con `mvn exec:java` (plugin
`exec-maven-plugin`, ya configurado en `pom.xml`).

Al presionar cada boton del lanzador (Swing, JavaFX, SWT), la ventana
correspondiente se abre en **un proceso Java independiente**
(`ProcessBuilder`, ver `Launcher.java`). Esto evita que Swing/AWT, JavaFX y
SWT compitan por el mismo bucle de eventos nativo dentro de una sola JVM y
permite que, en macOS, solo el proceso de la demo SWT reciba la bandera
obligatoria `-XstartOnFirstThread` sin afectar a las otras dos demos.

El classpath de esas demos **no** se toma de
`System.getProperty("java.class.path")`, porque esa propiedad no es
confiable en todos los entornos que pueden iniciar el lanzador (por
ejemplo, `mvn exec:java` ejecuta la clase principal dentro de la JVM de
Maven, donde esa propiedad apunta a los jars internos de Maven, no a las
dependencias del proyecto; se confirmo este problema durante el
desarrollo). En su lugar, `maven-dependency-plugin` genera en tiempo de
build el recurso `target/classes/classpath.txt` con la ruta de cada
dependencia, y `Launcher.java` lo lee para construir el classpath de las
demos. Esto hace que el boton funcione igual sin importar como se inicio el
lanzador: NetBeans, `mvn exec:java`/`exec:exec`, `java -cp` o `java -jar`.

## Abrir y ejecutar en NetBeans

NetBeans reconoce este proyecto como Maven automaticamente por la presencia
de `pom.xml`: **Archivo > Abrir Proyecto** y seleccionar la carpeta del
proyecto (no hace falta ningun plugin adicional en NetBeans 12+). La
primera vez que se abre, NetBeans crea su propia carpeta `nbproject/` con
metadatos del IDE (equivalente a `.idea/` en IntelliJ); se regenera sola y
no debe versionarse (ya esta en `.gitignore`).

Dos formas de ejecutar:

- **Ejecutar proyecto** (F6): usa las acciones definidas en `nbactions.xml`
  (incluido en el repositorio), que lanzan directamente
  `mx.kevinvelazquez.gui.launcher.Launcher` con el classpath completo de
  NetBeans. **Depurar proyecto** (Ctrl+F5) funciona igual, con el depurador
  ya conectado.
- **Ejecutar archivo** (Mayus+F6) sobre `Launcher.java`, `SwingDemo.java`,
  `JavaFxLauncher.java` o `SwtDemo.java`: funciona sin configuracion
  adicional, cada una tiene su propio `main`.

En macOS, si se quiere depurar directamente la clase `SwtDemo` desde
NetBeans (en vez de abrirla con el boton del lanzador), hay que agregar
`-XstartOnFirstThread` en **Propiedades del proyecto > Ejecutar > Opciones
de VM** para esa configuracion de ejecucion.

## Abrir en otros IDEs

- **IntelliJ IDEA / Eclipse:** abrir la carpeta del proyecto directamente
  (ambos reconocen `pom.xml` como proyecto Maven). Ejecutar la clase
  `mx.kevinvelazquez.gui.launcher.Launcher`.
- **Eclipse** además requiere el plugin *e(fx)clipse* o similar para
  autocompletar JavaFX, y ya trae SWT integrado de fabrica.
