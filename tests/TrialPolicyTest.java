package local.mint.flashback60;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class TrialPolicyTest {
    private static void require(boolean rule, String name) {
        if (!rule) {
            throw new AssertionError(name);
        }
    }

    public static void main(String[] args) {
        String games = TrialPolicy.PACKAGE;
        require(TrialPolicy.isTarget(games, games, true), "main Assistant process");
        require(!TrialPolicy.isTarget("com.oplus.screenrecorder", games, true), "normal recorder");
        require(!TrialPolicy.isTarget(games, games + ":other", true), "extra Assistant process");
        require(!TrialPolicy.isTarget(games, games, false), "secondary package in the main process");
        require(TrialPolicy.supportsAssistantVersion(110000009L), "Assistant 11.0.9");
        require(TrialPolicy.supportsAssistantVersion(110020004L), "Assistant 11.2.4");
        require(!TrialPolicy.supportsAssistantVersion(110000008L), "earlier Assistant version");
        require(!TrialPolicy.supportsAssistantVersion(110000010L), "later Assistant version");
        require(!TrialPolicy.supportsAssistantVersion(110020005L), "unknown Assistant 11.2.x");
        require(!TrialPolicy.supportsAssistantVersion(850880960L), "same version name with a different build");

        require(TrialPolicy.isRetroOnly(true, false, false), "retro only");
        require(!TrialPolicy.isRetroOnly(false, false, false), "retro disabled");
        require(!TrialPolicy.isRetroOnly(true, true, false), "motion photos");
        require(!TrialPolicy.isRetroOnly(true, false, true), "death replay");

        require(TrialPolicy.isBaseline(30, 0, 12.0f), "720p baseline");
        require(!TrialPolicy.isBaseline(60, 0, 12.0f), "rate already changed");
        require(!TrialPolicy.isBaseline(30, 1, 12.0f), "incorrect bitrate for HD");
        require(TrialPolicy.isBaseline(30, 1, 20.0f), "HD baseline");
        require(!TrialPolicy.isBaseline(30, 2, 12.0f), "unknown profile");
        require(!TrialPolicy.isBaseline(30, 0, 20.0f), "different bitrate");
        require(TrialPolicy.withQualitySelector(0) == 1, "expose selector for Game Camera 1.0");
        require(TrialPolicy.withQualitySelector(-1) == -1, "respect an unavailable Game Camera");
        require(TrialPolicy.withQualitySelector(1) == 1, "respect existing Game Camera 1.1");
        require(TrialPolicy.withQualitySelector(2) == 2, "respect existing Game Camera 1.2");

        CaptureSettings standard = CaptureSettings.read(Collections.emptyMap());
        require(standard.fps == 30, "factory frame rate");
        require(standard.requestedBitrate(20.0f) == 20.0f, "preserve automatic 1080p bitrate");
        require(standard.requestedBitrate(12.0f) == 12.0f, "preserve automatic 720p bitrate");
        CaptureSettings custom = new CaptureSettings(60, 26);
        require(custom.fps == 60 && custom.requestedBitrate(12.0f) == 26.0f, "custom request at 720p");
        require(custom.requestedBitrate(20.0f) == 26.0f, "custom request at 1080p");
        Map<String, Object> values = new HashMap<>();
        values.put(CaptureSettings.FPS, 60);
        values.put(CaptureSettings.BITRATE, 32);
        CaptureSettings stored = CaptureSettings.read(values);
        require(stored.fps == 60 && stored.bitrate == 32, "stored custom preferences");
        values.put(CaptureSettings.FPS, 120);
        require(CaptureSettings.read(values) == CaptureSettings.DEFAULT, "out-of-range settings rejected");

        Locale spanish = Locale.forLanguageTag("es-MX");
        CaptureText englishText = CaptureText.forLocale(Locale.UK);
        CaptureText spanishText = CaptureText.forLocale(spanish);
        require("Save".equals(englishText.save), "English Assistant controls");
        require("Guardar".equals(spanishText.save), "Spanish Assistant controls");
        require("60 seconds".equals(englishText.minuteLabel(Locale.UK, "30 seconds")),
                "reuse the English duration format");
        require("60 seconds".equals(englishText.minuteLabel(Locale.UK, "Half a minute")),
                "English duration fallback");
        require("60 segundos".equals(spanishText.minuteLabel(spanish, "Medio minuto")),
                "Spanish duration fallback");
        require("Enter a number between 15 and 60.".equals(englishText.rangeError(Locale.UK, 15, 60)),
                "English range error");
        System.out.println("Scope, capture preference, and language checks passed.");
    }
}
