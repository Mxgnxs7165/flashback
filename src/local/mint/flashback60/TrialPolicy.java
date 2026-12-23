package local.mint.flashback60;

final class TrialPolicy {
    static final String PACKAGE = "com.oplus.games";
    static final long ASSISTANT_11_0_9 = 110000009L;
    static final long ASSISTANT_11_2_4 = 110020004L;

    private TrialPolicy() {}

    static boolean isTarget(String packageName, String process, boolean firstPackage) {
        return firstPackage && PACKAGE.equals(packageName) && PACKAGE.equals(process);
    }

    static boolean supportsAssistantVersion(long versionCode) {
        return versionCode == ASSISTANT_11_0_9 || versionCode == ASSISTANT_11_2_4;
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
