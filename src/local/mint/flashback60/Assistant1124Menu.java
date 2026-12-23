package local.mint.flashback60;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import io.github.libxposed.api.XposedInterface.HookHandle;
import io.github.libxposed.api.XposedModule;

final class Assistant1124Menu {
    private static final int DURATION_VIEW_ID = 0x7f0a0ebb; // screen_back_cap_time_setting
    private static final int SELECTOR_ARROW = 0x7f081057;
    private static final String DURATION_KEY = "game_photo_back_cap_time";
    private static final String RESOLUTION = "mint_flashback_resolution";
    private static final String FPS = "mint_flashback_fps";
    private static final String BITRATE = "mint_flashback_bitrate";
    private static final String MINUTE = "60";
    private static final String[] RESOLUTION_LABELS = {"720p", "1080p"};
    private static final String[] RESOLUTION_VALUES = {"720", "1080"};

    private final SharedPreferences preferences;
    private final Assistant1124 settings;
    private final Consumer<Throwable> reportError;
    private final Method panelCreated;
    private final Method popup;
    private final Method popupCallback;
    private final Method setRowEnabled;
    private final Method setItemClick;
    private final Method setTitle;
    private final Method setArrowText;
    private final Method setArrowVisible;
    private final Method setArrowDrawable;
    private final Method setGravity;
    private final Method setDivider;
    private final Class<?> rowType;
    private final Class<?> function1;
    private final Class<?> function2;
    private final Field kotlinUnit;
    private final Constructor<?> createRow;

    private final Method preferencesCreated;
    private final Method preferencesResumed;
    private final Method findPreference;
    private final Method requireContext;
    private final Method addPreference;
    private final Method setPreferenceKey;
    private final Method setPreferenceTitle;
    private final Method setPreferenceSummary;
    private final Method setEntries;
    private final Method setEntryValues;
    private final Method setValue;
    private final Method setMenuSummary;
    private final Field selectedLabelEntries;
    private final Field parentGroup;
    private final Field persistent;
    private final Field preferenceChange;
    private final Field preferenceClick;
    private final Constructor<?> createMenuPreference;
    private final Constructor<?> createJumpPreference;

    Assistant1124Menu(ClassLoader loader, SharedPreferences preferences, Assistant1124 settings,
                      Consumer<Throwable> reportError) throws ReflectiveOperationException {
        this.preferences = preferences;
        this.settings = settings;
        this.reportError = reportError;

        Class<?> panel = loader.loadClass("business.module.gamephoto.panel.l");
        panelCreated = panel.getDeclaredMethod("onViewCreated", View.class, Bundle.class);
        rowType = loader.loadClass("business.components.GameSpaceNormalOptionItem");
        function1 = loader.loadClass("kotlin.jvm.functions.Function1");
        function2 = loader.loadClass("kotlin.jvm.functions.Function2");
        kotlinUnit = loader.loadClass("cyf").getField("a");
        createRow = rowType.getConstructor(Context.class);
        popup = rowType.getMethod("u", rowType, List.class, int.class, function2);
        popupCallback = function2.getMethod("invoke", Object.class, Object.class);
        setRowEnabled = rowType.getDeclaredMethod("setEnabled", boolean.class);
        setItemClick = rowType.getMethod("setOnItemClickListener", function1);
        setTitle = rowType.getMethod("setTitle", CharSequence.class);
        setArrowText = rowType.getMethod("setArrowText", CharSequence.class);
        setArrowVisible = rowType.getMethod("setShowArrowEnd", boolean.class);
        setArrowDrawable = rowType.getMethod("setArrowEndDrawable", int.class);
        setGravity = rowType.getMethod("setItemGravity", int.class);
        setDivider = rowType.getMethod("setShowDividerBottom", boolean.class);

        Class<?> fragment = loader.loadClass("business.module.gamephoto.panel.g");
        Class<?> preference = loader.loadClass("androidx.preference.Preference");
        Class<?> preferenceGroup = loader.loadClass("androidx.preference.PreferenceGroup");
        Class<?> menu = loader.loadClass("com.coui.appcompat.preference.COUIMenuPreference");
        Class<?> jump = loader.loadClass("com.coui.appcompat.preference.COUIJumpPreference");
        preferencesCreated = fragment.getDeclaredMethod("onViewCreated", View.class, Bundle.class);
        preferencesResumed = fragment.getDeclaredMethod("onResume");
        findPreference = fragment.getMethod("findPreference", CharSequence.class);
        requireContext = fragment.getMethod("requireContext");
        createMenuPreference = menu.getConstructor(Context.class);
        createJumpPreference = jump.getConstructor(Context.class);
        addPreference = preferenceGroup.getMethod("G", preference);
        setPreferenceKey = preference.getMethod("y", String.class);
        setPreferenceTitle = preference.getMethod("B", CharSequence.class);
        setPreferenceSummary = preference.getMethod("A", CharSequence.class);
        parentGroup = preference.getField("N");
        persistent = preference.getField("w");
        preferenceChange = preference.getField("i");
        preferenceClick = preference.getField("j");
        selectedLabelEntries = menu.getField("x0");
        setEntries = menu.getMethod("H", CharSequence[].class);
        setEntryValues = menu.getMethod("I", CharSequence[].class);
        setValue = menu.getMethod("J", String.class);
        setMenuSummary = fragment.getMethod("F", menu, String.class);
    }

    void hook(XposedModule module, List<HookHandle> handles) {
        handles.add(module.hook(popup).intercept(chain -> {
            View row = (View) chain.getArg(0);
            List<?> original = (List<?>) chain.getArg(1);
            if (row.getId() != DURATION_VIEW_ID || original.size() != 2) return chain.proceed();

            int selected = (Integer) chain.getArg(2);
            Object oldCallback = chain.getArg(3);
            CharSequence thirty = (CharSequence) original.get(1);
            String minute = minuteLabel(row.getContext(), thirty);
            List<?> entries = Arrays.asList(original.get(0), thirty, minute);
            Object extendedCallback = callback(function2, "invoke", args -> {
                if ((Integer) args[0] != 2) return popupCallback.invoke(oldCallback, args);
                settings.selectMinute();
                setArrowText.invoke(row, minute);
                return kotlinUnit.get(null);
            });
            return chain.proceed(new Object[]{row, entries, settings.usesMinute() ? 2 : selected, extendedCallback});
        }));
        handles.add(module.hook(panelCreated).intercept(chain -> {
            Object result = chain.proceed();
            safely(() -> addOverlayRows((View) chain.getArg(0)));
            return result;
        }));
        // The vendor enables and disables the duration row as retroactive recording is toggled.
        handles.add(module.hook(setRowEnabled).intercept(chain -> {
            Object result = chain.proceed();
            View row = (View) chain.getThisObject();
            if (row.getId() == DURATION_VIEW_ID) syncOverlayEnabled(row);
            return result;
        }));
        handles.add(module.hook(preferencesCreated).intercept(chain -> {
            Object result = chain.proceed();
            safely(() -> addPreferences(chain.getThisObject()));
            return result;
        }));
        handles.add(module.hook(preferencesResumed).intercept(chain -> {
            Object result = chain.proceed();
            safely(() -> {
                Object duration = findPreference.invoke(chain.getThisObject(), DURATION_KEY);
                if (duration != null && settings.usesMinute()) refreshPreference(duration, MINUTE);
            });
            return result;
        }));
    }

    private void addOverlayRows(View root) throws ReflectiveOperationException {
        View duration = root.findViewById(DURATION_VIEW_ID);
        if (!rowType.isInstance(duration) || !(duration.getParent() instanceof LinearLayout)) return;
        LinearLayout parent = (LinearLayout) duration.getParent();
        if (parent.findViewWithTag(RESOLUTION) != null) return;

        Context context = duration.getContext();
        CaptureText text = CaptureText.forLocale(NativeCaptureMenu.locale(context));
        if (settings.usesMinute()) {
            setArrowText.invoke(duration, minuteLabel(context, context.getString(0x7f120991)));
        }
        CaptureSettings current = CaptureSettings.read(preferences.getAll());
        View resolution = overlayRow(context, RESOLUTION, text.resolution, settings.displayedResolution() + "p", false);
        View fps = overlayRow(context, FPS, text.fpsLabel, current.fps + " FPS", false);
        View bitrate = overlayRow(context, BITRATE, text.bitrateLabel, bitrateValue(current.bitrate, text), true);

        setItemClick.invoke(resolution, callback(function1, "invoke", args -> {
            Object onChoice = callback(function2, "invoke", choice -> {
                settings.selectResolution((Integer) choice[0] == 0 ? 720 : 1080);
                setArrowText.invoke(resolution, settings.displayedResolution() + "p");
                return kotlinUnit.get(null);
            });
            popup.invoke(null, resolution, Arrays.asList(RESOLUTION_LABELS),
                    settings.displayedResolution() == 1080 ? 1 : 0, onChoice);
            return kotlinUnit.get(null);
        }));
        editOverlayOnClick(fps, true);
        editOverlayOnClick(bitrate, false);

        setGravity.invoke(duration, 2);
        setDivider.invoke(duration, true);
        int index = parent.indexOfChild(duration) + 1;
        for (View row : Arrays.asList(resolution, fps, bitrate)) {
            row.setEnabled(duration.isEnabled());
            row.setVisibility(duration.getVisibility());
            parent.addView(row, index++, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }
    }

    private View overlayRow(Context context, String tag, String title, String value, boolean last)
            throws ReflectiveOperationException {
        View row = (View) createRow.newInstance(context);
        row.setTag(tag);
        setTitle.invoke(row, title);
        setArrowText.invoke(row, value);
        setArrowDrawable.invoke(row, SELECTOR_ARROW);
        setArrowVisible.invoke(row, true);
        setGravity.invoke(row, last ? 3 : 2);
        setDivider.invoke(row, !last);
        return row;
    }

    private void editOverlayOnClick(View row, boolean fps) throws ReflectiveOperationException {
        setItemClick.invoke(row, callback(function1, "invoke", args -> {
            editNumber(row.getContext(), row, fps, value -> setArrowText.invoke(row, value));
            return kotlinUnit.get(null);
        }));
    }

    private void syncOverlayEnabled(View duration) {
        if (!(duration.getParent() instanceof LinearLayout)) return;
        LinearLayout parent = (LinearLayout) duration.getParent();
        for (String tag : Arrays.asList(RESOLUTION, FPS, BITRATE)) {
            View row = parent.findViewWithTag(tag);
            if (row != null) row.setEnabled(duration.isEnabled());
        }
    }

    private void addPreferences(Object fragment) throws ReflectiveOperationException {
        Object duration = findPreference.invoke(fragment, DURATION_KEY);
        if (duration == null || findPreference.invoke(fragment, RESOLUTION) != null) return;
        Object group = parentGroup.get(duration);
        if (group == null) return;
        Context context = (Context) requireContext.invoke(fragment);
        CaptureText text = CaptureText.forLocale(NativeCaptureMenu.locale(context));
        CharSequence[] originalLabels = (CharSequence[]) selectedLabelEntries.get(duration);
        if (originalLabels != null && originalLabels.length == 2) {
            extendDurationPreference(duration, context, originalLabels);
        }

        Object quality = createMenuPreference.newInstance(context);
        setupPreference(quality, RESOLUTION, text.resolution);
        setEntries.invoke(quality, (Object) RESOLUTION_LABELS);
        setEntryValues.invoke(quality, (Object) RESOLUTION_VALUES);
        refreshPreference(quality, Integer.toString(settings.displayedResolution()));
        preferenceChange.set(quality, callback(preferenceChange.getType(), "onPreferenceChange", args -> {
            String selection = (String) args[1];
            settings.selectResolution(Integer.parseInt(selection));
            setMenuSummary.invoke(null, quality, selection);
            return true;
        }));
        addPreference.invoke(group, quality);
        addNumberPreference(group, context, text, true);
        addNumberPreference(group, context, text, false);
    }

    private void extendDurationPreference(Object duration, Context context, CharSequence[] originalLabels)
            throws ReflectiveOperationException {
        Object original = preferenceChange.get(duration);
        setEntries.invoke(duration, (Object) new CharSequence[]{originalLabels[0], originalLabels[1],
                minuteLabel(context, originalLabels[1])});
        setEntryValues.invoke(duration, (Object) new String[]{"15", "30", MINUTE});
        Method onChange = preferenceChange.getType().getMethod("onPreferenceChange", preferenceChange.getDeclaringClass(),
                Object.class);
        preferenceChange.set(duration, callback(preferenceChange.getType(), "onPreferenceChange", args -> {
            if (!MINUTE.equals(args[1])) return onChange.invoke(original, args);
            settings.selectMinute();
            setMenuSummary.invoke(null, duration, MINUTE);
            return true;
        }));
        if (settings.usesMinute()) refreshPreference(duration, MINUTE);
    }

    private void refreshPreference(Object preference, String value) throws ReflectiveOperationException {
        setValue.invoke(preference, value);
        setMenuSummary.invoke(null, preference, value);
    }

    private void addNumberPreference(Object group, Context context, CaptureText text, boolean fps)
            throws ReflectiveOperationException {
        Object row = createJumpPreference.newInstance(context);
        setupPreference(row, fps ? FPS : BITRATE, fps ? text.fpsLabel : text.bitrateLabel);
        CaptureSettings current = CaptureSettings.read(preferences.getAll());
        setPreferenceSummary.invoke(row, fps ? current.fps + " FPS" : bitrateValue(current.bitrate, text));
        preferenceClick.set(row, callback(preferenceClick.getType(), "onPreferenceClick", args -> {
            editNumber(context, null, fps, value -> setPreferenceSummary.invoke(row, value));
            return true;
        }));
        addPreference.invoke(group, row);
    }

    private void setupPreference(Object preference, String key, String title) throws ReflectiveOperationException {
        persistent.setBoolean(preference, false);
        setPreferenceKey.invoke(preference, key);
        setPreferenceTitle.invoke(preference, title);
    }

    private void editNumber(Context context, View anchor, boolean fps, UpdateValue update) {
        CaptureText text = CaptureText.forLocale(NativeCaptureMenu.locale(context));
        CaptureSettings current = CaptureSettings.read(preferences.getAll());
        NativeCaptureMenu.editNumber(context, anchor, fps ? text.frameRate : text.videoBitrate,
                fps ? CaptureSettings.MIN_FPS + "–" + CaptureSettings.MAX_FPS : text.automaticHint,
                fps ? current.fps : current.bitrate, fps ? CaptureSettings.MIN_FPS : 1,
                fps ? CaptureSettings.MAX_FPS : CaptureSettings.MAX_BITRATE, !fps, value -> {
                    preferences.edit().putInt(fps ? CaptureSettings.FPS : CaptureSettings.BITRATE, value).apply();
                    safely(() -> update.accept(fps ? value + " FPS" : bitrateValue(value, text)));
                });
    }

    private static String minuteLabel(Context context, CharSequence thirty) {
        return CaptureText.forLocale(NativeCaptureMenu.locale(context))
                .minuteLabel(NativeCaptureMenu.locale(context), thirty.toString());
    }

    private static String bitrateValue(int value, CaptureText text) {
        return value == CaptureSettings.AUTO_BITRATE ? text.automatic : value + " Mb/s";
    }

    private Object callback(Class<?> type, String name, Choice choose) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return "Flashback " + name;
                default:
                    if (!name.equals(method.getName())) throw new UnsupportedOperationException(method.getName());
                    try {
                        return choose.accept(args);
                    } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                        reportError.accept(error);
                        return method.getReturnType() == boolean.class ? Boolean.FALSE : kotlinUnit.get(null);
                    }
            }
        };
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    private void safely(ReflectiveAction action) {
        try {
            action.run();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            reportError.accept(error);
        }
    }

    private interface Choice {
        Object accept(Object[] args) throws ReflectiveOperationException;
    }

    private interface UpdateValue {
        void accept(String value) throws ReflectiveOperationException;
    }

    private interface ReflectiveAction {
        void run() throws ReflectiveOperationException;
    }
}
