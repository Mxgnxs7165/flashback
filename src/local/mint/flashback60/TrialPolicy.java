package local.mint.flashback60;

final class TrialPolicy {
    static final String PACKAGE = "com.oplus.games";
    static final String MODEL = "CPH2709";
    static final String BUILD = "CPH2709_17.0.1.200(EX01)";
    static final long VERSION_CODE = 110000009L;

    private TrialPolicy() {}

    static boolean isTarget(String packageName, String process, String model, String build) {
        return PACKAGE.equals(packageName) && PACKAGE.equals(process)
                && MODEL.equals(model) && BUILD.equals(build);
    }

    static boolean isRetroOnly(boolean backRecording, boolean motionPhotos, boolean deathReplay) {
        return backRecording && !motionPhotos && !deathReplay;
    }

    static boolean isBaseline(int fps, int profile, float bitrate) {
        return fps == 30 && (profile == 0 || profile == 1) && bitrate == factoryBitrate(profile);
    }

    static float factoryBitrate(int profile) {
        return profile == 1 ? 20.0f : 12.0f;
    }

    static int withQualitySelector(int supportLevel) {
        return supportLevel == 0 ? 1 : supportLevel;
    }
}
