package local.mint.flashback60;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

final class NativeCaptureMenu {
    private static final String CATEGORY = "game_photo_record_category";
    private static final String KEY = "mint_flashback_fps_bitrate";
    private static final int DIALOG_BACKGROUND = 0xff202124;
    private static final int DIALOG_TEXT = 0xfff1f3f4;
    private static final int DIALOG_MUTED = 0xffbdc1c6;
    private static final int DIALOG_ACCENT = 0xffd3bcff;

    final Method initialize;
    final Method initializeOverlay;
    private final SharedPreferences preferences;
    private final Consumer<Throwable> reportError;
    private final Method findPreference;
    private final Method requireContext;
    private final Class<?> group;
    private final Class<?> clickListener;
    private final Constructor<?> createRow;
    private final Method setKey;
    private final Method setTitle;
    private final Method setSummary;
    private final Method setPersistent;
    private final Method setClickListener;
    private final Method addPreference;
    private final Method overlayBinding;
    private final Field qualityRow;
    private final Constructor<?> createOverlayRow;
    private final Method setOverlayTitle;
    private final Method setOverlaySummary;
    private final Method setOverlayItemGravity;
    private final Method setOverlayDivider;

    NativeCaptureMenu(ClassLoader loader, SharedPreferences preferences, Consumer<Throwable> reportError)
            throws ReflectiveOperationException {
        this.preferences = preferences;
        this.reportError = reportError;
        Class<?> fragment = loader.loadClass("business.module.gamephoto.panel.GamePhotoSettingFragment");
        Class<?> preference = loader.loadClass("androidx.preference.Preference");
        group = loader.loadClass("androidx.preference.PreferenceGroup");
        clickListener = loader.loadClass("androidx.preference.Preference$OnPreferenceClickListener");
        Class<?> row = loader.loadClass("com.coui.appcompat.preference.COUIJumpPreference");

        initialize = fragment.getDeclaredMethod("initRecordSetting");
        findPreference = fragment.getMethod("findPreference", CharSequence.class);
        requireContext = fragment.getMethod("requireContext");
        createRow = row.getConstructor(Context.class);
        // The vendor APK renames the AndroidX setters and the group insertion method.
        setKey = preference.getMethod("s0", String.class);
        setTitle = preference.getMethod("D0", CharSequence.class);
        setSummary = preference.getMethod("A0", CharSequence.class);
        setPersistent = preference.getMethod("y0", boolean.class);
        setClickListener = preference.getMethod("w0", clickListener);
        addPreference = group.getMethod("L0", preference);

        Class<?> overlay = loader.loadClass("business.module.gamephoto.panel.GamePhotoFragment");
        Class<?> overlayRow = loader.loadClass("business.components.GameSpaceNormalOptionItem");
        initializeOverlay = overlay.getDeclaredMethod("initView", Context.class);
        overlayBinding = overlay.getDeclaredMethod("getChildBinding");
        overlayBinding.setAccessible(true);
        qualityRow = overlayBinding.getReturnType().getField("u0");
        createOverlayRow = overlayRow.getConstructor(Context.class);
        setOverlayTitle = overlayRow.getMethod("setTitle", CharSequence.class);
        setOverlaySummary = overlayRow.getMethod("setSummary", CharSequence.class);
        setOverlayItemGravity = overlayRow.getMethod("setItemGravity", int.class);
        setOverlayDivider = overlayRow.getMethod("setShowDividerBottom", boolean.class);
    }

    boolean addTo(Object fragment) throws ReflectiveOperationException {
        Object category = findPreference.invoke(fragment, CATEGORY);
        if (!group.isInstance(category) || findPreference.invoke(fragment, KEY) != null) return false;

        Context context = (Context) requireContext.invoke(fragment);
        CaptureText text = CaptureText.forLocale(locale(context));
        Object row = createRow.newInstance(context);
        setKey.invoke(row, KEY);
        setTitle.invoke(row, text.title);
        setPersistent.invoke(row, false);
        setSummary.invoke(row, summary(CaptureSettings.read(preferences.getAll()), text));

        Object listener = Proxy.newProxyInstance(clickListener.getClassLoader(),
                new Class<?>[]{clickListener}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "onPreferenceClick":
                            try {
                                showSettings((Context) requireContext.invoke(fragment), null, row, setSummary);
                            } catch (ReflectiveOperationException | RuntimeException error) {
                                reportError.accept(error);
                            }
                            return true;
                        case "equals":
                            return proxy == args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "toString":
                            return KEY;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        setClickListener.invoke(row, listener);
        return (Boolean) addPreference.invoke(category, row);
    }

    boolean addToOverlay(Object fragment) throws ReflectiveOperationException {
        View anchor = (View) qualityRow.get(overlayBinding.invoke(fragment));
        if (!(anchor.getParent() instanceof LinearLayout)) return false;
        LinearLayout parent = (LinearLayout) anchor.getParent();
        if (parent.findViewWithTag(KEY) != null) return false;

        Context context = anchor.getContext();
        CaptureText text = CaptureText.forLocale(locale(context));
        View row = (View) createOverlayRow.newInstance(context);
        row.setTag(KEY);
        setOverlayItemGravity.invoke(row, 1);
        setOverlayDivider.invoke(row, true);
        setOverlayTitle.invoke(row, text.title);
        setOverlaySummary.invoke(row, summary(CaptureSettings.read(preferences.getAll()), text));
        row.setFocusable(true);
        row.setOnClickListener(view -> {
            try {
                showSettings(view.getContext(), view, view, setOverlaySummary);
            } catch (RuntimeException error) {
                reportError.accept(error);
            }
        });
        parent.addView(row, parent.indexOfChild(anchor) + 1, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return true;
    }

    private void showSettings(Context context, View anchor, Object row, Method summarySetter) {
        CaptureSettings current = CaptureSettings.read(preferences.getAll());
        Locale locale = locale(context);
        CaptureText text = CaptureText.forLocale(locale);
        AlertDialog.Builder builder = new AlertDialog.Builder(context, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(text.title);
        Context themed = builder.getContext();
        LinearLayout fields = new LinearLayout(themed);
        fields.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(24 * themed.getResources().getDisplayMetrics().density);
        fields.setPadding(padding, padding / 2, padding, padding / 3);
        fields.setFocusableInTouchMode(true);

        EditText fps = addNumberField(fields, text.frameRate,
                CaptureSettings.MIN_FPS + "–" + CaptureSettings.MAX_FPS, Integer.toString(current.fps));
        EditText bitrate = addNumberField(fields, text.videoBitrate,
                text.automaticHint, current.bitrate == CaptureSettings.AUTO_BITRATE
                        ? "" : Integer.toString(current.bitrate));

        AlertDialog dialog = showDialog(builder, fields, anchor, text);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            Integer savedFps = validatedNumber(fps, CaptureSettings.MIN_FPS, CaptureSettings.MAX_FPS, text, locale);
            if (savedFps == null) return;
            Integer savedBitrate = bitrate.getText().toString().trim().isEmpty()
                    ? Integer.valueOf(CaptureSettings.AUTO_BITRATE)
                    : validatedNumber(bitrate, 1, CaptureSettings.MAX_BITRATE, text, locale);
            if (savedBitrate == null) return;

            CaptureSettings settings = new CaptureSettings(savedFps, savedBitrate);
            preferences.edit().putInt(CaptureSettings.FPS, settings.fps)
                    .putInt(CaptureSettings.BITRATE, settings.bitrate).apply();
            try {
                summarySetter.invoke(row, summary(settings, text));
            } catch (ReflectiveOperationException | RuntimeException error) {
                reportError.accept(error);
            }
            dialog.dismiss();
            Toast.makeText(context, text.savedNotice, Toast.LENGTH_SHORT).show();
        });
    }

    static void editNumber(Context context, View anchor, String title, String hint, int current,
                           int minimum, int maximum, boolean allowAuto, IntConsumer save) {
        Locale locale = locale(context);
        CaptureText text = CaptureText.forLocale(locale);
        AlertDialog.Builder builder = new AlertDialog.Builder(context, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(title);
        Context themed = builder.getContext();
        LinearLayout fields = new LinearLayout(themed);
        fields.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(24 * themed.getResources().getDisplayMetrics().density);
        fields.setPadding(padding, padding / 2, padding, padding / 3);
        fields.setFocusableInTouchMode(true);
        EditText input = addNumberField(fields, title, hint, allowAuto && current == CaptureSettings.AUTO_BITRATE
                ? "" : Integer.toString(current));
        AlertDialog dialog = showDialog(builder, fields, anchor, text);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            Integer value = allowAuto && input.getText().toString().trim().isEmpty()
                    ? Integer.valueOf(CaptureSettings.AUTO_BITRATE)
                    : validatedNumber(input, minimum, maximum, text, locale);
            if (value == null) return;
            save.accept(value);
            dialog.dismiss();
            Toast.makeText(context, text.savedNotice, Toast.LENGTH_SHORT).show();
        });
    }

    private static AlertDialog showDialog(AlertDialog.Builder builder, LinearLayout fields, View anchor,
                                          CaptureText text) {
        ScrollView scroll = new ScrollView(builder.getContext());
        scroll.addView(fields);
        scroll.setForceDarkAllowed(false);
        AlertDialog dialog = builder.setView(scroll)
                .setNegativeButton(text.cancel, null)
                .setPositiveButton(text.save, null)
                .create();
        Window window = dialog.getWindow();
        GradientDrawable background = new GradientDrawable();
        background.setColor(DIALOG_BACKGROUND);
        background.setCornerRadius(Math.round(12 * fields.getResources().getDisplayMetrics().density));
        window.setBackgroundDrawable(background);
        if (anchor != null) {
            // The in-game panel owns a window rather than an activity.
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
            attributes.token = anchor.getWindowToken();
            window.setAttributes(attributes);
        }
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(DIALOG_MUTED);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(DIALOG_ACCENT);
        fields.requestFocus();
        return dialog;
    }

    static Locale locale(Context context) {
        return context.getResources().getConfiguration().getLocales().get(0);
    }

    private static String summary(CaptureSettings settings, CaptureText text) {
        String bitrate = settings.bitrate == CaptureSettings.AUTO_BITRATE
                ? text.automaticBitrate : settings.bitrate + " Mb/s";
        return settings.fps + " FPS · " + bitrate;
    }

    private static EditText addNumberField(LinearLayout fields, String title, String hint, String value) {
        Context context = fields.getContext();
        EditText input = new EditText(context);
        input.setId(EditText.generateViewId());
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setTextColor(DIALOG_TEXT);
        input.setHintTextColor(DIALOG_MUTED);
        input.setBackgroundTintList(ColorStateList.valueOf(DIALOG_ACCENT));
        input.setText(value);
        input.setHint(hint);
        TextView label = new TextView(context);
        label.setText(title);
        label.setTextColor(DIALOG_TEXT);
        label.setLabelFor(input.getId());
        fields.addView(label);
        fields.addView(input);
        return input;
    }

    private static Integer validatedNumber(EditText field, int minimum, int maximum, CaptureText text,
                                           Locale locale) {
        try {
            int number = Integer.parseInt(field.getText().toString().trim());
            if (number >= minimum && number <= maximum) return number;
        } catch (NumberFormatException invalidNumber) {
            // Show the same range error for empty, malformed, and oversized input.
        }
        field.setError(text.rangeError(locale, minimum, maximum));
        field.requestFocus();
        return null;
    }
}
