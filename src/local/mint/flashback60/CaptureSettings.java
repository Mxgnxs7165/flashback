package local.mint.flashback60;

import java.util.Map;

final class CaptureSettings {
    static final String GROUP = "mint_flashback_native";
    static final String FPS = "fps";
    static final String BITRATE = "bitrate_mbps";
    static final int AUTO_BITRATE = 0;
    static final int MIN_FPS = 15, MAX_FPS = 60;
    static final int MAX_BITRATE = 40;
    static final CaptureSettings DEFAULT = new CaptureSettings(30, AUTO_BITRATE);

    final int fps;
    final int bitrate;

    CaptureSettings(int fps, int bitrate) {
        if (fps < MIN_FPS || fps > MAX_FPS || bitrate < AUTO_BITRATE || bitrate > MAX_BITRATE) {
            throw new IllegalArgumentException("Configuración de captura fuera de rango.");
        }
        this.fps = fps;
        this.bitrate = bitrate;
    }

    static CaptureSettings read(Map<String, ?> values) {
        try {
            return new CaptureSettings(value(values, FPS, DEFAULT.fps),
                    value(values, BITRATE, DEFAULT.bitrate));
        } catch (IllegalArgumentException badData) {
            return DEFAULT;
        }
    }

    private static int value(Map<String, ?> values, String key, int fallback) {
        Object value = values.get(key);
        return value instanceof Integer ? (Integer) value : fallback;
    }

    float requestedBitrate(float original) {
        return bitrate == AUTO_BITRATE ? original : bitrate;
    }
}
