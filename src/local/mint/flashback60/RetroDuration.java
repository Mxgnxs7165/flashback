package local.mint.flashback60;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Matcher;

final class RetroDuration {
    static final long MINUTE_US = 60_000_000L;
    private static final String MINUTE_VALUE = "60";

    final Method overlayPopup;
    final Method standaloneInit;
    final Method standaloneRefresh;
    private final SharedPreferences preferences;
    private final Consumer<Throwable> reportError;
    private final Method gameManager;
    private final Method gamePackage;
    private final Field featureInstance;
    private final Method originalSeconds;
    private final Field seconds15Label;
    private final Field seconds30Label;
    private final Method overlayBinding;
    private final Field overlayRow;
    private final Method overlaySetText;
    private final Method overlayUpdate;
    private final Method showOptions;
    private final Class<?> optionCallback;
    private final Method originalChoice;
    private final Object kotlinUnit;
    private final Method findPreference;
    private final Class<?> preferenceCallback;
    private final Method preferenceGetCallback;
    private final Method preferenceSetCallback;
    private final Method preferenceChoose;
    private final Method setLabels;
    private final Method setValues;
    private final Method setValue;
    private final Method setPreferenceSummary;
    private final Method standaloneUpdate;
    private final Method standaloneContext;
    private Runnable refreshPlaybackIcon = () -> {};

    RetroDuration(ClassLoader loader, Class<?> feature, SharedPreferences preferences,
                  Consumer<Throwable> reportError) throws ReflectiveOperationException {
        this.preferences = preferences;
        this.reportError = reportError;
        Class<?> games = loader.loadClass("hg3");
        gameManager = games.getMethod("l");
        gamePackage = games.getMethod("j");
        featureInstance = feature.getField("INSTANCE");
        originalSeconds = feature.getMethod("getScreenBackCapTime");
        Class<?> strings = loader.loadClass("q4e");
        seconds15Label = strings.getField("ck");
        seconds30Label = strings.getField("dk");

        Class<?> overlay = loader.loadClass("business.module.gamephoto.panel.GamePhotoFragment");
        Class<?> option = loader.loadClass("business.components.GameSpaceNormalOptionItem");
        optionCallback = loader.loadClass("kotlin.jvm.functions.Function2");
        Class<?> function0 = loader.loadClass("kotlin.jvm.functions.Function0");
        kotlinUnit = loader.loadClass("g2i").getField("a").get(null);
        overlayPopup = declared(overlay, "showScreenBackTimeSelectorPopup");
        overlayBinding = declared(overlay, "getChildBinding");
        overlayRow = overlayBinding.getReturnType().getField("w0");
        overlaySetText = option.getMethod("setArrowText", CharSequence.class);
        overlayUpdate = declared(overlay, "updateItemView");
        // Reuse the vendor popup and its original callback for the stock durations.
        showOptions = option.getMethod("b0", option, List.class, int.class, function0, function0,
                boolean.class, int.class, int.class, optionCallback, int.class, Object.class);
        originalChoice = overlay.getMethod("z", List.class, overlay, List.class, int.class, String.class);

        Class<?> standalone = loader.loadClass("business.module.gamephoto.panel.GamePhotoSettingFragment");
        Class<?> menu = loader.loadClass("com.coui.appcompat.preference.COUIMenuPreference");
        Class<?> preference = loader.loadClass("androidx.preference.Preference");
        preferenceCallback = loader.loadClass("androidx.preference.Preference$OnPreferenceChangeListener");
        standaloneInit = declared(standalone, "initPlayBackSetting");
        standaloneRefresh = declared(standalone, "g1");
        findPreference = standalone.getMethod("findPreference", CharSequence.class);
        standaloneContext = standalone.getMethod("requireContext");
        standaloneUpdate = standalone.getMethod("updateItemView");
        setPreferenceSummary = standalone.getMethod("l1", menu, String.class);
        preferenceGetCallback = preference.getMethod("q");
        preferenceSetCallback = preference.getMethod("v0", preferenceCallback);
        preferenceChoose = preferenceCallback.getMethod("onPreferenceChange", preference, Object.class);
        setLabels = menu.getMethod("c1", CharSequence[].class);
        setValues = menu.getMethod("d1", CharSequence[].class);
        setValue = menu.getMethod("g1", String.class);
    }

    boolean usesMinute() throws ReflectiveOperationException {
        return usesMinute(currentGame());
    }

    private boolean usesMinute(String game) {
        return game != null && preferences.getBoolean("duration_minute." + game, false);
    }

    void refreshOverlay(Object fragment) throws ReflectiveOperationException {
        if (usesMinute()) {
            View row = getOverlayRow(fragment);
            overlaySetText.invoke(row, labels(row.getContext())[2]);
        }
    }

    void onChoiceChanged(Runnable refreshPlaybackIcon) {
        this.refreshPlaybackIcon = refreshPlaybackIcon;
    }

    boolean showOverlay(Object fragment) throws ReflectiveOperationException {
        String game = currentGame();
        if (game == null) return false;
        View row = getOverlayRow(fragment);
        List<String> labels = Arrays.asList(labels(row.getContext()));
        List<Integer> durations = Arrays.asList(15, 30);
        int selected = usesMinute(game) ? 2
                : ((Integer) originalSeconds.invoke(featureInstance.get(null)) == 15 ? 0 : 1);
        Object callback = callback(optionCallback, "invoke", args -> {
            try {
                int index = ((Number) args[0]).intValue();
                if (index == 2) {
                    saveMinute(game, true);
                    overlayUpdate.invoke(fragment);
                    overlaySetText.invoke(row, labels.get(2));
                } else if (index == 0 || index == 1) {
                    originalChoice.invoke(null, durations, fragment, labels, index, args[1]);
                    saveMinute(game, false);
                }
                refreshPlaybackIcon.run();
            } catch (ReflectiveOperationException | RuntimeException error) {
                reportError.accept(error);
            }
            return kotlinUnit;
        });
        // Keep the OEM's default positioning and animation arguments.
        showOptions.invoke(null, row, labels, selected, null, null, false, 0, 0, callback, 0x7c, null);
        return true;
    }

    void addStandaloneChoice(Object fragment) throws ReflectiveOperationException {
        String game = currentGame();
        Object row = getStandaloneRow(fragment);
        if (game == null || row == null) return;
        Object original = preferenceGetCallback.invoke(row);
        if (original == null) return;
        setLabels.invoke(row, (Object) labels((Context) standaloneContext.invoke(fragment)));
        setValues.invoke(row, (Object) new String[]{"15", "30", MINUTE_VALUE});
        Object callback = callback(preferenceCallback, "onPreferenceChange", args -> {
            boolean previouslyMinute = usesMinute(game);
            try {
                if (MINUTE_VALUE.equals(args[1])) {
                    saveMinute(game, true);
                    standaloneUpdate.invoke(fragment);
                    refreshStandalone(fragment);
                    refreshPlaybackIcon.run();
                    return true;
                }
                saveMinute(game, false);
                boolean accepted = (Boolean) preferenceChoose.invoke(original, args[0], args[1]);
                if (!accepted) saveMinute(game, previouslyMinute);
                else refreshPlaybackIcon.run();
                return accepted;
            } catch (ReflectiveOperationException | RuntimeException error) {
                saveMinute(game, previouslyMinute);
                reportError.accept(error);
                return false;
            }
        });
        preferenceSetCallback.invoke(row, callback);
        refreshStandalone(fragment);
    }

    void refreshStandalone(Object fragment) throws ReflectiveOperationException {
        Object row = getStandaloneRow(fragment);
        if (row != null && usesMinute()) {
            setValue.invoke(row, MINUTE_VALUE);
            setPreferenceSummary.invoke(fragment, row, MINUTE_VALUE);
        }
    }

    private String currentGame() throws ReflectiveOperationException {
        String game = (String) gamePackage.invoke(gameManager.invoke(null));
        return game == null || game.isEmpty() ? null : game;
    }

    private void saveMinute(String game, boolean enabled) {
        SharedPreferences.Editor edit = preferences.edit();
        String key = "duration_minute." + game;
        if (enabled) edit.putBoolean(key, true);
        else edit.remove(key);
        edit.apply();
    }

    private View getOverlayRow(Object fragment) throws ReflectiveOperationException {
        return (View) overlayRow.get(overlayBinding.invoke(fragment));
    }

    private Object getStandaloneRow(Object fragment) throws ReflectiveOperationException {
        return findPreference.invoke(fragment, "game_photo_back_cap_time");
    }

    private String[] labels(Context context) throws ReflectiveOperationException {
        String fifteen = context.getString(seconds15Label.getInt(null));
        String thirty = context.getString(seconds30Label.getInt(null));
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        String sixty = Matcher.quoteReplacement(NumberFormat.getIntegerInstance(locale).format(60));
        String minute = thirty.replaceFirst("\\p{Nd}+", sixty);
        return new String[]{fifteen, thirty, minute.equals(thirty) ? "60 segundos" : minute};
    }

    private static Method declared(Class<?> owner, String name) throws NoSuchMethodException {
        Method method = owner.getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    private interface Choice {
        Object choose(Object[] args);
    }

    private static Object callback(Class<?> type, String name, Choice choice) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return "Flashback duration";
                default:
                    if (name.equals(method.getName())) return choice.choose(args);
                    throw new UnsupportedOperationException(method.getName());
            }
        });
    }
}
