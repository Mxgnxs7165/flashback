package local.mint.flashback60;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

final class MinutePlayback {
    // Each point contains the position and the incoming and outgoing Bézier tangents.
    private static final float[][] OUTLINE = {
            {.91f, .10f, 0, 0, -.12f, -.07f},
            {.54f, 0, .14f, 0, -.32f, 0},
            {.02f, .55f, 0, -.34f, 0, .28f},
            {.52f, 1, -.33f, 0, .28f, 0},
            {.98f, .65f, 0, .20f, 0, -.19f},
            {.59f, .32f, .25f, 0, -.12f, 0},
            {.29f, .42f, .07f, -.06f, .03f, -.16f},
            {.55f, .188f, -.15f, 0, .10f, 0},
            {.82f, .26f, -.08f, -.047f, 0, 0}
    };
    private static final float[][] COUNTER = {
            {.51f, .50f, -.12f, 0, .13f, 0},
            {.72f, .66f, 0, -.10f, 0, .10f},
            {.51f, .83f, .13f, 0, -.12f, 0},
            {.30f, .66f, 0, .10f, 0, -.10f}
    };

    final Method setResource;
    private final int icon15;
    private final int icon30;
    private final Field playbackItem;
    private final Method itemBinding;
    private final Field itemImage;
    private final Method isAnimating;
    private final Field managerInstance;
    private final Method refreshImage;
    private final Consumer<Throwable> reportError;

    MinutePlayback(ClassLoader loader, Consumer<Throwable> reportError) throws ReflectiveOperationException {
        this(loader, reportError, false);
    }

    MinutePlayback(ClassLoader loader, Consumer<Throwable> reportError, boolean assistant1124)
            throws ReflectiveOperationException {
        this.reportError = reportError;
        if (assistant1124) {
            icon15 = 0x7f080c83;
            icon30 = 0x7f080c84;
        } else {
            Class<?> drawables = loader.loadClass("gvd");
            icon15 = drawables.getField("B0").getInt(null);
            icon30 = drawables.getField("C0").getInt(null);
        }
        Class<?> manager = loader.loadClass("business.module.gamephoto.floatview.GamePhotoFloatManager");
        managerInstance = manager.getField("INSTANCE");
        playbackItem = manager.getDeclaredField("playbackView");
        playbackItem.setAccessible(true);
        refreshImage = manager.getDeclaredMethod("setPlayBackDrawable");
        refreshImage.setAccessible(true);
        setResource = playbackItem.getType().getMethod("setImageResource", int.class);
        itemBinding = playbackItem.getType().getDeclaredMethod("getBinding");
        itemBinding.setAccessible(true);
        itemImage = itemBinding.getReturnType().getField(assistant1124 ? "f" : "s");
        isAnimating = itemImage.getType().getMethod("isAnimating");
    }

    boolean isPlaybackIcon(int resource) {
        return resource == icon15 || resource == icon30;
    }

    void refresh(BooleanSupplier usesMinute) {
        try {
            Object item = playbackItem.get(null);
            if (item == null) return;
            ImageView view = viewOf(item);
            view.post(() -> {
                try {
                    if (playbackItem.get(null) != item || (Boolean) isAnimating.invoke(view)) return;
                    if (usesMinute.getAsBoolean()) {
                        showMinuteIcon(item);
                    } else {
                        refreshImage.invoke(managerInstance.get(null));
                    }
                } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                    reportError.accept(error);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            reportError.accept(error);
        }
    }

    private ImageView viewOf(Object item) throws ReflectiveOperationException {
        return (ImageView) itemImage.get(itemBinding.invoke(item));
    }

    Method itemAnimation() throws NoSuchMethodException {
        return playbackItem.getType().getDeclaredMethod("setAnimation", int.class);
    }

    ImageView playbackAnimationView(Object item) throws ReflectiveOperationException {
        return playbackItem.get(null) == item ? viewOf(item) : null;
    }

    void showMinuteIcon(Object item) throws ReflectiveOperationException {
        ImageView view = viewOf(item);
        // Always use the stock 30-second artwork as the base, even when the native choice is 15.
        Drawable original = view.getContext().getDrawable(icon30);
        if (original != null) view.setImageDrawable(new Icon(original));
    }

    static final class Animation {
        final Method setAnimation;
        private final int animation15;
        private final int animation30;
        private final Method setAnimationFromJson;
        private String minute;

        Animation(ClassLoader loader) throws ReflectiveOperationException {
            this(loader, false);
        }

        Animation(ClassLoader loader, boolean assistant1124) throws ReflectiveOperationException {
            Class<?> view = loader.loadClass("com.oplus.anim.EffectiveAnimationView");
            setAnimation = view.getMethod("setAnimation", int.class);
            setAnimationFromJson = view.getMethod("setAnimationFromJson", String.class, String.class);
            if (assistant1124) {
                animation15 = 0x7f110028;
                animation30 = 0x7f110029;
            } else {
                Class<?> raw = loader.loadClass("y3e");
                animation15 = raw.getField("r").getInt(null);
                animation30 = raw.getField("s").getInt(null);
            }
        }

        boolean isPlaybackAnimation(int resource) {
            return resource == animation15 || resource == animation30;
        }

        void showMinute(ImageView view) throws IOException, JSONException, ReflectiveOperationException {
            if (minute == null) minute = minuteAnimation(view.getResources(), animation30);
            setAnimationFromJson.invoke(view, minute, "mint_flashback_playback_60");
        }
    }

    private static String minuteAnimation(Resources resources, int animation30) throws IOException, JSONException {
        String original;
        try (InputStream stream = resources.openRawResource(animation30);
             ByteArrayOutputStream data = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            for (int count; (count = stream.read(buffer)) != -1; ) data.write(buffer, 0, count);
            original = new String(data.toByteArray(), StandardCharsets.UTF_8);
        }
        JSONObject composition = new JSONObject(original);
        JSONArray layers = composition.getJSONArray("layers");
        // In this Assistant build, the first digit is layer 3 and the adjacent zero is layer 4.
        JSONObject three = layers.getJSONObject(2);
        JSONObject zero = layers.getJSONObject(3);
        if (three.getInt("ind") != 3 || zero.getInt("ind") != 4) {
            throw new JSONException("Unexpected Flashback digit layers");
        }
        JSONObject group = three.getJSONArray("shapes").getJSONObject(0);
        JSONArray items = group.getJSONArray("it");
        JSONArray zeroItems = zero.getJSONArray("shapes").getJSONObject(0).getJSONArray("it");
        if (!"sh".equals(items.getJSONObject(0).getString("ty"))
                || !"mm".equals(zeroItems.getJSONObject(2).getString("ty"))) {
            throw new JSONException("Unexpected Flashback digit shapes");
        }
        JSONArray updated = new JSONArray();
        updated.put(withContour(items.getJSONObject(0), OUTLINE));
        updated.put(withContour(zeroItems.getJSONObject(1), COUNTER));
        updated.put(zeroItems.getJSONObject(2));
        for (int i = 1; i < items.length(); i++) updated.put(items.getJSONObject(i));
        group.put("it", updated);
        return composition.toString();
    }

    private static JSONObject withContour(JSONObject template, float[][] points) throws JSONException {
        JSONObject shape = new JSONObject(template.toString());
        JSONObject outline = shape.getJSONObject("ks").getJSONObject("k");
        JSONArray vertices = new JSONArray();
        JSONArray incoming = new JSONArray();
        JSONArray outgoing = new JSONArray();
        for (float[] point : points) {
            vertices.put(pair((point[0] - .5) * 3.05, (point[1] - .5) * 4.15));
            incoming.put(pair(point[2] * 3.05, point[3] * 4.15));
            outgoing.put(pair(point[4] * 3.05, point[5] * 4.15));
        }
        outline.put("v", vertices).put("i", incoming).put("o", outgoing).put("c", true);
        return shape;
    }

    private static JSONArray pair(double x, double y) throws JSONException {
        return new JSONArray().put(x).put(y);
    }

    private static final class Icon extends Drawable {
        private final Drawable original;
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path digit = new Path();

        Icon(Drawable original) {
            this.original = original;
            ink.setColor(Color.WHITE);
            digit.setFillType(Path.FillType.EVEN_ODD);
            addContour(digit, OUTLINE);
            addContour(digit, COUNTER);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float x = bounds.width() / 26f;
            float y = bounds.height() / 26f;
            int clip = canvas.save();
            canvas.clipOutRect(bounds.left + 7.2f * x, bounds.top + 15.05f * y,
                    bounds.left + 10.94f * x, bounds.top + 19.68f * y);
            original.draw(canvas);
            canvas.restoreToCount(clip);
            int label = canvas.save();
            canvas.translate(bounds.left + 7.515f * x, bounds.top + 15.25f * y);
            canvas.scale(3.05f * x, 4.2f * y);
            canvas.drawPath(digit, ink);
            canvas.restoreToCount(label);
        }

        @Override protected void onBoundsChange(Rect bounds) {
            original.setBounds(bounds);
        }

        @Override public int getIntrinsicWidth() { return original.getIntrinsicWidth(); }
        @Override public int getIntrinsicHeight() { return original.getIntrinsicHeight(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

        @Override public void setAlpha(int alpha) {
            original.setAlpha(alpha);
            ink.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public void setColorFilter(ColorFilter filter) {
            original.setColorFilter(filter);
            ink.setColorFilter(filter);
            invalidateSelf();
        }

        private static void addContour(Path path, float[][] points) {
            path.moveTo(points[0][0], points[0][1]);
            for (int i = 0; i < points.length; i++) {
                float[] start = points[i];
                float[] end = points[(i + 1) % points.length];
                path.cubicTo(start[0] + start[4], start[1] + start[5],
                        end[0] + end[2], end[1] + end[3], end[0], end[1]);
            }
            path.close();
        }
    }
}
