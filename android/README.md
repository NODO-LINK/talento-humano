# APK de asistencia - Protección Civil

App Android que abre https://nodo-link.github.io/talento-humano/ con acceso al GPS.
Los cambios en `index.html` llegan solos a la app; solo hay que generar otra APK si cambia algo de esta carpeta.

Si el repositorio cambia de nombre, pasa a privado o se apaga GitHub Pages, la app deja de abrir:
la dirección está en `MainActivity.java`.

## Compilar

Requiere JDK 17 y el SDK de Android (plataforma 35).

    export ANDROID_HOME=/ruta/al/sdk
    export FIRMA_PROPERTIES=/ruta/a/firma.properties
    ./gradlew assembleRelease

La APK queda en `app/build/outputs/apk/release/`. Para una versión nueva, sube `versionCode` y
`versionName` en `app/build.gradle` y usa **la misma firma**: con otra, Android no deja actualizar.
La firma no está en este repositorio porque es público.
