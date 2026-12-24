<h1 align="center">Flashback</h1>

<p align="center">Retroactive recording controls for OPlus Game Assistant</p>

<p align="center">
  <a href="https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/releases/download/15-0.9.6/flashback-0.9.6.apk"><img src="https://img.shields.io/badge/Download-signed%20APK-1f6feb?style=for-the-badge" alt="Download the signed APK"></a>
  <a href="https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/releases/tag/15-0.9.6"><img src="https://img.shields.io/badge/Release-0.9.6-238636?style=for-the-badge" alt="Flashback 0.9.6 release notes"></a>
  <a href="https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/releases"><img src="https://img.shields.io/github/downloads/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/total?style=for-the-badge&amp;label=APK%20downloads&amp;color=8250df" alt="Total APK downloads on GitHub"></a>
</p>

<p align="center">
  <a href="#english">English</a> · <a href="#español">Español</a> · <a href="https://github.com/Mxgnxs7165/flashback">Source code</a> · <a href="https://github.com/Mxgnxs7165/flashback/blob/main/LICENSE">Apache 2.0</a>
</p>

## English

Flashback is an LSPosed module that extends the built-in retroactive recording in OPlus Game Assistant and adds controls for clip duration and video quality.

**[Download the signed APK](https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/releases/download/15-0.9.6/flashback-0.9.6.apk)** · [Release notes](https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/releases/tag/15-0.9.6) · [Compatibility](#compatibility) · [Installation](#installation-and-recording-controls)

### Recording controls

| Control | Options |
| --- | --- |
| Clip duration | 15, 30, or 60 seconds |
| Resolution | 720p or 1080p |
| Frame rate | 15–60 FPS, subject to encoder support |
| Bitrate | Automatic or a custom target up to 40 Mb/s |

On 11.2.4, the floating button shows **60** during the save animation when you select 60 seconds. The floating camera button also works with normal screenshots as the only capture tool enabled.

### Compatibility

Requires **Android 13 or later**, **LSPosed with API 102**, and a device with built-in retroactive recording.

| OPlus Game Assistant (`com.oplus.games`) | Version code | Status |
| --- | --- | --- |
| **11.2.4** | `110020004` | Supported |
| **11.0.9** | `110000009` | Legacy support retained. On-device testing of 0.9.6 is pending. |

Flashback stays inactive on other Game Assistant version codes.

### Installation and recording controls

1. Install the signed APK.
2. Enable Flashback in LSPosed and select **OPlus Game Assistant** in its scope.
3. Reopen Game Assistant. In 11.2.4, open **Game Capture** to adjust your recording settings.

> [!IMPORTANT]
> On 11.2.4, changing duration, resolution, frame rate, or bitrate automatically restarts the buffer while retroactive recording is active on its own. Save any clip you want to keep before changing a setting.

Higher quality settings increase system load and can raise device temperature. A phone cooler is recommended for extended recording sessions.

### Build from source

On Linux, install JDK 17 or later, Android SDK Platform 34, Android SDK Build Tools 36.0.0, and the `zip` and `unzip` utilities. Set `ANDROID_SDK_ROOT` or `ANDROID_HOME` to your SDK path and download [libxposed API 102.0.0](https://central.sonatype.com/artifact/io.github.libxposed/api/102.0.0).

```sh
sh build.sh /path/to/api-102.0.0.aar
```

The build produces `build/flashback-0.9.6-unsigned.apk`. Sign local builds with your own key. Android requires the same signing key to update an installed copy in place.

### Project and license

Flashback is a personal project I share in case others find it useful. I used AI tools to assist development and do not plan ongoing maintenance. You can share your device model, Game Assistant version, and experience in [Discussions](https://github.com/Mxgnxs7165/flashback/discussions).

Flashback is released under the [Apache License 2.0](LICENSE). [libxposed API](https://github.com/libxposed/api/blob/master/LICENSE) is an Apache 2.0 compile-only dependency. OPlus Game Assistant is obtained separately.

---

## Español

Flashback es un módulo LSPosed que amplía la grabación en retrospectiva del Asistente de juegos de OPlus y añade controles de duración y calidad de vídeo.

**[Descargar la APK firmada](https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/releases/download/15-0.9.6/flashback-0.9.6.apk)** · [Notas de la versión](https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/releases/tag/15-0.9.6) · [Compatibilidad](#compatibilidad) · [Instalación](#instalación-y-controles-de-grabación)

### Controles de grabación

| Ajuste | Opciones |
| --- | --- |
| Duración del clip | 15, 30 o 60 segundos |
| Resolución | 720p o 1080p |
| Fotogramas por segundo | 15–60 FPS, según lo que admita el codificador |
| Bitrate | Automático o personalizado hasta 40 Mb/s |

En 11.2.4, el botón flotante muestra **60** durante la animación de guardado si eliges 60 segundos. El botón de cámara también funciona cuando solo están activadas las capturas de pantalla normales.

### Compatibilidad

Requiere **Android 13 o posterior**, **LSPosed con API 102** y un dispositivo con grabación en retrospectiva integrada.

| Asistente de juegos de OPlus (`com.oplus.games`) | Código de versión | Estado |
| --- | --- | --- |
| **11.2.4** | `110020004` | Compatible |
| **11.0.9** | `110000009` | Se mantiene la compatibilidad. La prueba en un dispositivo con 0.9.6 está pendiente. |

Flashback permanece inactivo con otros códigos de versión del Asistente.

### Instalación y controles de grabación

1. Instala la APK firmada.
2. Activa Flashback en LSPosed y selecciona el **Asistente de juegos de OPlus** en su ámbito.
3. Vuelve a abrir el Asistente. En 11.2.4, entra en **Captura de juegos** para configurar la grabación.

> [!IMPORTANT]
> En 11.2.4, cambiar la duración, la resolución, los FPS o el bitrate reinicia automáticamente el búfer cuando la retrospectiva es el único modo activo. Guarda primero los clips que quieras conservar.

Los ajustes de mayor calidad aumentan la carga del sistema y pueden elevar la temperatura del dispositivo. Se recomienda usar un cooler para el teléfono en sesiones prolongadas.

### Compilar desde el código

En Linux, instala JDK 17 o posterior, Android SDK Platform 34, Android SDK Build Tools 36.0.0 y las herramientas `zip` y `unzip`. Define `ANDROID_SDK_ROOT` o `ANDROID_HOME` con la ruta del SDK y descarga [libxposed API 102.0.0](https://central.sonatype.com/artifact/io.github.libxposed/api/102.0.0).

```sh
sh build.sh /ruta/a/api-102.0.0.aar
```

La compilación genera `build/flashback-0.9.6-unsigned.apk`. Firma las compilaciones locales con tu propia clave. Android exige la misma clave de firma para actualizar una copia instalada.

### Proyecto y licencia

Flashback es un proyecto personal que comparto por si le sirve a alguien más. Usé herramientas de IA como apoyo durante el desarrollo y no tengo previsto darle mantenimiento. Puedes compartir tu modelo de teléfono, la versión del Asistente y tu experiencia en [Discussions](https://github.com/Mxgnxs7165/flashback/discussions).

Flashback se distribuye bajo la [Licencia Apache 2.0](LICENSE). [libxposed API](https://github.com/libxposed/api/blob/master/LICENSE) es una dependencia de compilación con licencia Apache 2.0. El Asistente de juegos de OPlus se obtiene por separado.
