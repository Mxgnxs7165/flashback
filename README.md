# Flashback 0.9.2

[Español](#español) · [English](#english)

## Español

Flashback añade controles de calidad, FPS, bitrate y duración a la grabación en retrospectiva del Asistente de juegos.

Probé la 0.9.2 y confirmé que el botón flotante muestra 60 s al seleccionar esa duración.

La versión 0.9.1 elimina la restricción por modelo y compilación. Requiere Asistente de juegos `com.oplus.games` 11.0.9 (código `110000009`), Android 13 o posterior y LSPosed con API 102. El dispositivo debe ofrecer la grabación en retrospectiva y los componentes internos que usa el módulo.

Probé la beta 0.9.1 en mi OnePlus Nord 5 (CPH2709). La beta 0.9 se probó en ese mismo modelo con la compilación `CPH2709_17.0.1.200(EX01)`.

Es un proyecto personal que comparto por si resulta útil a más gente. Usé IA como apoyo durante el desarrollo y no tengo previsto darle mantenimiento.

[APK oficial e instrucciones de instalación](https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/blob/main/README.md)

### Compilar desde el código

En Linux, instala un JDK 17 o posterior, Android SDK Platform 34, Android SDK Build Tools 36.0.0 y las herramientas `zip` y `unzip`. Define `ANDROID_SDK_ROOT` o `ANDROID_HOME` con la ruta del SDK.

Descarga [libxposed API 102.0.0 desde Maven Central](https://central.sonatype.com/artifact/io.github.libxposed/api/102.0.0) y ejecuta lo siguiente con la ruta de ese AAR.

```sh
sh build.sh /ruta/a/api-102.0.0.aar
```

El script ejecuta las pruebas y genera `build/flashback-0.9.2-unsigned.apk`. Firma tu copia con tu propia clave si quieres instalarla. Una copia con otra firma requiere desinstalar primero la APK oficial si ambas usan el mismo identificador de paquete.

### Licencia

El código de Flashback se distribuye bajo [Apache License 2.0](LICENSE). [libxposed API](https://github.com/libxposed/api/blob/master/LICENSE) también usa Apache 2.0 y se utiliza solo para compilar. El Asistente de juegos se obtiene por separado en el dispositivo compatible.

## English

Flashback adds quality, frame rate, bitrate, and duration controls to retroactive recording in Game Assistant.

I tested version 0.9.2 and confirmed that the floating button shows 60 s when that duration is selected.

Version 0.9.1 removes the device model and firmware build restriction. It requires Game Assistant `com.oplus.games` 11.0.9 (version code `110000009`), Android 13 or later, and LSPosed with API 102. The device must provide retroactive recording and the internal components the module uses.

I tested beta 0.9.1 on my OnePlus Nord 5 (CPH2709). Beta 0.9 was tested on the same model running build `CPH2709_17.0.1.200(EX01)`.

This is a personal project that I’m sharing in case it helps others. I used AI to assist with development and have no plans to maintain it.

[Official APK and installation instructions](https://github.com/Xposed-Modules-Repo/io.github.mxgnxs7165.flashback/blob/main/README.md#english)

### Build from source

On Linux, install JDK 17 or later, Android SDK Platform 34, Android SDK Build Tools 36.0.0, and the `zip` and `unzip` utilities. Set `ANDROID_SDK_ROOT` or `ANDROID_HOME` to your SDK path.

Download [libxposed API 102.0.0 from Maven Central](https://central.sonatype.com/artifact/io.github.libxposed/api/102.0.0) and run the following with the path to that AAR.

```sh
sh build.sh /path/to/api-102.0.0.aar
```

The script runs the tests and produces `build/flashback-0.9.2-unsigned.apk`. Sign your copy with your own key to install it. If the package ID stays the same, uninstall the official APK before installing a copy with a different signature.

### License

Flashback's source code is available under the [Apache License 2.0](LICENSE). The [libxposed API](https://github.com/libxposed/api/blob/master/LICENSE) also uses Apache 2.0 and is a compile-only dependency. Game Assistant is provided separately on the supported device.
