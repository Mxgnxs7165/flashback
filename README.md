# Flashback 0.9.6

[English](#english) · [Español](#español)

## English

Flashback is an LSPosed module that adds clip duration and video quality controls to retroactive recording in OPlus Game Assistant.

### Compatibility

| OPlus Game Assistant (`com.oplus.games`) | Version code | Support in Flashback 0.9.6 |
| --- | --- | --- |
| 11.2.4 | `110020004` | Supported |
| 11.0.9 | `110000009` | Legacy support retained. On-device testing of 0.9.6 is pending. |

Flashback requires Android 13 or later, LSPosed with API 102, and a device that offers retroactive recording. The module stays inactive on other Game Assistant version codes.

### Installation and recording controls

1. Install the signed APK and enable Flashback in LSPosed with OPlus Game Assistant selected in its scope.
2. Reopen Game Assistant. In 11.2.4, open **Game Capture** to adjust duration, resolution, frame rate, and bitrate.
3. In 11.2.4, changing duration, resolution, frame rate, or bitrate restarts the buffer automatically when retroactive recording is active on its own. Save any clip you want to keep before changing a setting.

Available durations are **15, 30, and 60 seconds**, with **720p** and **1080p** resolution options. With 60 seconds selected, the floating button also shows **60** during the save animation. Higher settings increase system load and can raise device temperature. A phone cooler is recommended for extended recording sessions.

[Signed APK and installation instructions](https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/blob/main/README.md#english)

### Build from source

On Linux, install JDK 17 or later, Android SDK Platform 34, Android SDK Build Tools 36.0.0, and the `zip` and `unzip` utilities. Set `ANDROID_SDK_ROOT` or `ANDROID_HOME` to your SDK path. Download [libxposed API 102.0.0 from Maven Central](https://central.sonatype.com/artifact/io.github.libxposed/api/102.0.0).

```sh
sh build.sh /path/to/api-102.0.0.aar
```

The build produces `build/flashback-0.9.6-unsigned.apk`. Sign local builds with your own key. Android requires the same signing key to update an installed copy in place.

### Project and license

Flashback is a personal project shared for anyone who finds it useful. AI tools assisted its development, and ongoing maintenance is not planned.

The source is distributed under the [Apache License 2.0](LICENSE). [libxposed API](https://github.com/libxposed/api/blob/master/LICENSE) is an Apache 2.0 compile-only dependency. OPlus Game Assistant is obtained separately.

## Español

Flashback es un módulo LSPosed que añade controles de duración y calidad de vídeo a la grabación en retrospectiva del Asistente de juegos de OPlus.

### Compatibilidad

| Asistente de juegos de OPlus (`com.oplus.games`) | Código de versión | Compatibilidad con Flashback 0.9.6 |
| --- | --- | --- |
| 11.2.4 | `110020004` | Compatible |
| 11.0.9 | `110000009` | Se mantiene la compatibilidad. La prueba en un dispositivo con Flashback 0.9.6 está pendiente. |

Flashback requiere Android 13 o posterior, LSPosed con API 102 y un dispositivo con grabación en retrospectiva. El módulo permanece inactivo con otros códigos de versión del Asistente.

### Instalación y controles de grabación

1. Instala la APK firmada y activa Flashback en LSPosed con el Asistente de juegos de OPlus seleccionado en su ámbito.
2. Vuelve a abrir el Asistente. En 11.2.4, entra en **Captura de juegos** para ajustar la duración, la resolución, los FPS y el bitrate.
3. En 11.2.4, cambiar la duración, la resolución, los FPS o el bitrate reinicia el búfer automáticamente cuando la retrospectiva es el único modo activo. Guarda primero los clips que quieras conservar.

Puedes elegir **15, 30 o 60 segundos** y una resolución de **720p** o **1080p**. Si eliges 60 segundos, el botón flotante también muestra **60** durante la animación de guardado. Los ajustes más exigentes aumentan la carga del sistema y pueden elevar la temperatura del dispositivo. Se recomienda usar un cooler para el teléfono durante sesiones prolongadas.

[APK firmada e instrucciones de instalación](https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/blob/main/README.md#español)

### Compilar desde el código

En Linux, instala JDK 17 o posterior, Android SDK Platform 34, Android SDK Build Tools 36.0.0 y las herramientas `zip` y `unzip`. Define `ANDROID_SDK_ROOT` o `ANDROID_HOME` con la ruta del SDK. Descarga [libxposed API 102.0.0 desde Maven Central](https://central.sonatype.com/artifact/io.github.libxposed/api/102.0.0).

```sh
sh build.sh /ruta/a/api-102.0.0.aar
```

La compilación genera `build/flashback-0.9.6-unsigned.apk`. Firma las compilaciones locales con tu propia clave. Android exige la misma clave de firma para actualizar una copia instalada.

### Proyecto y licencia

Flashback es un proyecto personal que comparto por si resulta útil a otras personas. Usé herramientas de IA como apoyo durante el desarrollo y no tengo previsto darle mantenimiento.

El código se distribuye bajo la [Licencia Apache 2.0](LICENSE). [libxposed API](https://github.com/libxposed/api/blob/master/LICENSE) es una dependencia de compilación con licencia Apache 2.0. El Asistente de juegos de OPlus se obtiene por separado.
