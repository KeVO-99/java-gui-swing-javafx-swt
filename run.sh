#!/bin/sh
# Ejecuta el proyecto en macOS/Linux despues de "mvn package".
# El classpath incluye las clases compiladas y todas las dependencias
# (JavaFX y SWT correspondientes al SO/arquitectura activados por Maven)
# copiadas en target/dependency.
DIR="$(cd "$(dirname "$0")" && pwd)"
java -cp "$DIR/target/classes:$DIR/target/dependency/*" mx.kevinvelazquez.gui.launcher.Launcher
