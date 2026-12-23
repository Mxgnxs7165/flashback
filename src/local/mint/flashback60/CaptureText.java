package local.mint.flashback60;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

enum CaptureText {
    SPANISH(
            "FPS y bitrate de retrospectiva", "Fotogramas por segundo", "Bitrate de vídeo (Mb/s)",
            "Automático si está vacío", "Bitrate automático", "Guardar", "Cancelar",
            "Escribe un número entre %d y %d.", "Se aplicará al volver a activar la retrospectiva.",
            "%s segundos", "Resolución", "FPS", "Bitrate", "Automático"),
    ENGLISH(
            "Replay frame rate and bitrate", "Frames per second", "Video bitrate (Mb/s)",
            "Automatic if blank", "Automatic bitrate", "Save", "Cancel",
            "Enter a number between %d and %d.", "Applies when you turn retroactive recording back on.",
            "%s seconds", "Resolution", "FPS", "Bitrate", "Automatic");

    private static final Pattern NUMBER = Pattern.compile("\\p{Nd}+");

    final String title;
    final String frameRate;
    final String videoBitrate;
    final String automaticHint;
    final String automaticBitrate;
    final String save;
    final String cancel;
    final String savedNotice;
    final String resolution;
    final String fpsLabel;
    final String bitrateLabel;
    final String automatic;
    private final String rangeFormat;
    private final String secondsFormat;

    CaptureText(String title, String frameRate, String videoBitrate, String automaticHint,
                String automaticBitrate, String save, String cancel, String rangeFormat,
                String savedNotice, String secondsFormat, String resolution, String fpsLabel,
                String bitrateLabel, String automatic) {
        this.title = title;
        this.frameRate = frameRate;
        this.videoBitrate = videoBitrate;
        this.automaticHint = automaticHint;
        this.automaticBitrate = automaticBitrate;
        this.save = save;
        this.cancel = cancel;
        this.rangeFormat = rangeFormat;
        this.savedNotice = savedNotice;
        this.resolution = resolution;
        this.fpsLabel = fpsLabel;
        this.bitrateLabel = bitrateLabel;
        this.automatic = automatic;
        this.secondsFormat = secondsFormat;
    }

    static CaptureText forLocale(Locale locale) {
        return Locale.ENGLISH.getLanguage().equals(locale.getLanguage()) ? ENGLISH : SPANISH;
    }

    String rangeError(Locale locale, int minimum, int maximum) {
        return String.format(locale, rangeFormat, minimum, maximum);
    }

    String minuteLabel(Locale locale, String thirtySecondsLabel) {
        String sixty = NumberFormat.getIntegerInstance(locale).format(60);
        Matcher number = NUMBER.matcher(thirtySecondsLabel);
        return number.find() ? number.replaceFirst(Matcher.quoteReplacement(sixty))
                : String.format(locale, secondsFormat, sixty);
    }
}
