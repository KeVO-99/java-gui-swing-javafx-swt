@echo off
REM Ejecuta el proyecto en Windows despues de "mvn package".
REM El classpath incluye las clases compiladas y todas las dependencias
REM (JavaFX y SWT win32.win32.x86_64) copiadas por Maven en target\dependency.
setlocal
set DIR=%~dp0
java -cp "%DIR%target\classes;%DIR%target\dependency\*" mx.kevinvelazquez.gui.launcher.Launcher
endlocal
