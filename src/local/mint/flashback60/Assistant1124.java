package local.mint.flashback60;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaCodec;
import android.media.MediaCrypto;
import android.media.MediaFormat;
import android.util.Log;
import android.view.Surface;
import android.widget.ImageView;

import org.json.JSONException;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

import io.github.libxposed.api.XposedInterface.Chain;
import io.github.libxposed.api.XposedInterface.HookHandle;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.error.XposedFrameworkError;

final class Assistant1124 {
    private static final String RECORDER_API = "com.oplus.mmediakit.recorder.export.IRecorder";
    private static final String MINUTE = "v1124_duration_minute";
    private static final String RESOLUTION = "v1124_resolution";

    private final XposedModule module;
    private final ClassLoader loader;
    private final SharedPreferences preferences;
    private final Consumer<Throwable> reportError;
    private final Field feature;
    private final Method setDuration;
    private final Method getResolution;
    private final Method retro;
    private final Method motion;
    private final Method replay;
    private final Method highlights;
    private final Method gameState;
    private final Field gamePackage;
    private final MinutePlayback playback;
    private final ThreadLocal<CaptureSettings> scopedStart = new ThreadLocal<>();
    // Recorder callbacks may rebuild the encoder on another thread using this same configuration.
    private final Map<Object, Integer> frameRates = Collections.synchronizedMap(new WeakHashMap<>());
    private final ThreadLocal<Object> scopedConfig = new ThreadLocal<>();

    Assistant1124(XposedModule module, ClassLoader loader, Context context, Consumer<Throwable> reportError)
            throws ReflectiveOperationException {
        this.module = module;
        this.loader = loader;
        this.reportError = reportError;
        preferences = context.getSharedPreferences(CaptureSettings.GROUP, Context.MODE_PRIVATE);
        Class<?> featureClass = loader.loadClass("business.module.gamephoto.GamePhotoFeature");
        feature = featureClass.getField("INSTANCE");
        setDuration = featureClass.getMethod("setScreenBackCapTime", int.class);
        getResolution = featureClass.getMethod("getRecordResolution");
        retro = featureClass.getMethod("getScreenBackCapSwitch");
        motion = featureClass.getMethod("getLivePhotoCapSwitch");
        replay = featureClass.getMethod("getScreenReplayOfDeathSwitch");
        highlights = featureClass.getMethod("getSmartHighlightSwitch");
        Class<?> games = loader.loadClass("ne3");
        gameState = games.getMethod("a");
        gamePackage = games.getField("g");
        playback = new MinutePlayback(loader, reportError, true);
    }

    void install() throws ReflectiveOperationException {
        Class<?> recorder = loader.loadClass("qyc");
        Class<?> request = loader.loadClass("myc");
        Class<?> encoderConfig = loader.loadClass("nyc");
        Class<?> recordListener = loader.loadClass(RECORDER_API + "$RecordListener");
        Class<?> exportListener = loader.loadClass(RECORDER_API + "$FetchBackVideoListener");
        Class<?> backRecorderListener = loader.loadClass("zpd");
        Class<?> manualExportListener = loader.loadClass(
                "business.module.gamephoto.back.ScreenBackCapImpl$fetchScreenBackVideo$1");
        Method start = recorder.getDeclaredMethod("startRecord", request, recordListener);
        Method convert = recorder.getDeclaredMethod("a", request);
        Method export = recorder.getDeclaredMethod("fetchBackVideo", String.class, long.class, exportListener);
        Field bufferLength = request.getField("b");
        Field profile = request.getField("c");
        Field bitrate = request.getField("f");
        if (convert.getReturnType() != encoderConfig || bufferLength.getType() != int.class
                || profile.getType() != int.class || bitrate.getType() != float.class) {
            throw new NoSuchFieldException("Parámetros de grabación inesperados en el Asistente 11.2.4");
        }
        Assistant1124Menu menu = new Assistant1124Menu(loader, preferences, this, reportError);
        MinutePlayback.Animation animation = new MinutePlayback.Animation(loader, true);
        Method configure = MediaCodec.class.getMethod("configure", MediaFormat.class, Surface.class,
                MediaCrypto.class, int.class);
        Method display = loader.loadClass("e61").getDeclaredMethod("c", encoderConfig);
        Class<?> builder = loader.loadClass("android.hardware.display.VirtualDisplayConfig$Builder");
        Method refreshRate = loader.loadClass("d61").getDeclaredMethod("s", builder, float.class);
        List<HookHandle> handles = new ArrayList<>();
        try {
            handles.add(module.hook(configure).intercept(this::configureEncoder));
            // The vendor requests 30 Hz on the display independently of both MediaFormat keys.
            handles.add(module.hook(refreshRate).intercept(chain -> {
                Integer fps = frameRates.get(scopedConfig.get());
                if (fps == null || (Float) chain.getArg(1) != 30f) return chain.proceed();
                return chain.proceed(new Object[]{chain.getArg(0), fps.floatValue()});
            }));
            module.deoptimize(display); // Its one-line refreshRate bridge can be inlined by ART.
            handles.add(module.hook(display).intercept(this::withFrameRate));
            for (Method encoder : encoderMethods(encoderConfig)) {
                module.deoptimize(encoder);
                handles.add(module.hook(encoder).intercept(this::withFrameRate));
            }
            module.deoptimize(start);
            handles.add(module.hook(start).intercept(chain -> {
                CaptureSettings previous = scopedStart.get();
                scopedStart.remove();
                try {
                    Object parameters = chain.getArg(0);
                    Object listener = chain.getArg(1);
                    try {
                        if (backRecorderListener.isInstance(listener) && request.isInstance(parameters)
                                && bufferLength.getInt(parameters) == RetroDuration.MINUTE_US && retroOnly()) {
                            scopedStart.set(CaptureSettings.read(preferences.getAll()));
                        }
                    } catch (ReflectiveOperationException | RuntimeException error) {
                        reportError.accept(error);
                    }
                    return chain.proceed();
                } finally {
                    if (previous == null) scopedStart.remove();
                    else scopedStart.set(previous);
                }
            }));
            handles.add(module.hook(convert).intercept(chain -> convertRequest(chain, profile, bitrate)));
            handles.add(module.hook(export).intercept(chain -> {
                long original = (Long) chain.getArg(1);
                if ((original == 15_000_000L || original == 30_000_000L)
                        && manualExportListener.isInstance(chain.getArg(2)) && usesMinute()) {
                    return chain.proceed(new Object[]{chain.getArg(0), RetroDuration.MINUTE_US, chain.getArg(2)});
                }
                return chain.proceed();
            }));
            handles.add(module.hook(setDuration).intercept(chain -> {
                Object result = chain.proceed();
                int duration = (Integer) chain.getArg(0);
                if (duration == 15 || duration == 30) {
                    preferences.edit().putBoolean(MINUTE, false).apply();
                    playback.refresh(this::usesMinute);
                }
                return result;
            }));
            handles.add(module.hook(playback.setResource).intercept(chain -> {
                Object result = chain.proceed();
                if (playback.isPlaybackIcon((Integer) chain.getArg(0)) && usesMinute()) {
                    try {
                        playback.showMinuteIcon(chain.getThisObject());
                    } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                        reportError.accept(error);
                    }
                }
                return result;
            }));
            handles.add(module.hook(animation.setAnimation).intercept(chain -> {
                if (animation.isPlaybackAnimation((Integer) chain.getArg(0)) && usesMinute()) {
                    try {
                        animation.showMinute((ImageView) chain.getThisObject());
                        return null;
                    } catch (IOException | JSONException | ReflectiveOperationException | RuntimeException
                             | LinkageError error) {
                        reportError.accept(error);
                    }
                }
                return chain.proceed();
            }));
            menu.hook(module, handles);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError | XposedFrameworkError error) {
            for (int index = handles.size() - 1; index >= 0; index--) {
                handles.get(index).unhook();
            }
            throw error;
        }
    }

    private Method[] encoderMethods(Class<?> config) throws ReflectiveOperationException {
        return new Method[]{
                loader.loadClass("drg").getDeclaredMethod("start", config),
                loader.loadClass("ln3").getDeclaredMethod("f", config, int.class),
                loader.loadClass("peb").getDeclaredMethod("b", config),
                loader.loadClass("brg").getDeclaredMethod("start", config),
                loader.loadClass("sk9").getDeclaredMethod("b", config)
        };
    }

    private Object convertRequest(Chain chain, Field profile, Field bitrate) throws Throwable {
        CaptureSettings selected = scopedStart.get();
        if (selected == null) return chain.proceed();

        Object request = chain.getArg(0);
        int stockProfile;
        float stockBitrate;
        try {
            stockProfile = profile.getInt(request);
            stockBitrate = bitrate.getFloat(request);
        } catch (IllegalAccessException | RuntimeException error) {
            reportError.accept(error);
            return chain.proceed();
        }
        if (stockProfile != 0 && stockProfile != 1) return chain.proceed();

        int selectedProfile = displayedResolution() == 1080 ? 1 : 0;
        float selectedBitrate = selected.requestedBitrate(selectedProfile == stockProfile
                ? stockBitrate : TrialPolicy.factoryBitrate(selectedProfile));
        Object config;
        try {
            try {
                profile.setInt(request, selectedProfile);
                bitrate.setFloat(request, selectedBitrate);
            } catch (IllegalAccessException | RuntimeException error) {
                reportError.accept(error);
                restoreRequest(request, profile, bitrate, stockProfile, stockBitrate);
                return chain.proceed();
            }
            config = chain.proceed();
        } finally {
            restoreRequest(request, profile, bitrate, stockProfile, stockBitrate);
        }
        if (config != null && selected.fps != CaptureSettings.DEFAULT.fps) frameRates.put(config, selected.fps);
        return config;
    }

    private void restoreRequest(Object request, Field profile, Field bitrate, int stockProfile, float stockBitrate) {
        try {
            profile.setInt(request, stockProfile);
            bitrate.setFloat(request, stockBitrate);
        } catch (IllegalAccessException | RuntimeException error) {
            reportError.accept(error);
        }
    }

    private Object withFrameRate(Chain chain) throws Throwable {
        Object previous = scopedConfig.get();
        scopedConfig.set(chain.getArg(0));
        try {
            return chain.proceed();
        } finally {
            if (previous == null) scopedConfig.remove();
            else scopedConfig.set(previous);
        }
    }

    private Object configureEncoder(Chain chain) throws Throwable {
        Object config = scopedConfig.get();
        if (config == null || (Integer) chain.getArg(3) != MediaCodec.CONFIGURE_FLAG_ENCODE) return chain.proceed();
        Integer fps = frameRates.get(config);
        if (fps == null) return chain.proceed();

        MediaFormat format = (MediaFormat) chain.getArg(0);
        MediaCodec encoder = (MediaCodec) chain.getThisObject();
        try {
            String mime = format.getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith("video/")
                    && format.getInteger(MediaFormat.KEY_FRAME_RATE, 0) == 30) {
                if (encoder.getCodecInfo().getCapabilitiesForType(mime).getVideoCapabilities()
                        .areSizeAndRateSupported(format.getInteger(MediaFormat.KEY_WIDTH),
                                format.getInteger(MediaFormat.KEY_HEIGHT), fps)) {
                    format.setInteger(MediaFormat.KEY_FRAME_RATE, fps);
                    format.setInteger(MediaFormat.KEY_CAPTURE_RATE, fps);
                } else {
                    frameRates.remove(config);
                    module.log(Log.WARN, "Flashback60Trial", "El codificador no admite " + fps
                            + " FPS con esta resolución.");
                }
            }
        } catch (RuntimeException error) {
            reportError.accept(error);
        }
        return chain.proceed();
    }

    private boolean retroOnly() throws ReflectiveOperationException {
        Object owner = feature.get(null);
        return TrialPolicy.isRetroOnly((Boolean) retro.invoke(owner), (Boolean) motion.invoke(owner),
                (Boolean) replay.invoke(owner)) && !(Boolean) highlights.invoke(owner);
    }

    boolean usesMinute() {
        try {
            if (preferences.contains(MINUTE)) return preferences.getBoolean(MINUTE, false);
            String game = (String) gamePackage.get(gameState.invoke(null));
            return game != null && preferences.getBoolean("duration_minute." + game, false);
        } catch (ReflectiveOperationException | RuntimeException error) {
            reportError.accept(error);
            return false;
        }
    }

    private int selectedResolution() {
        Object stored = preferences.getAll().get(RESOLUTION);
        return Integer.valueOf(720).equals(stored) ? 720 : Integer.valueOf(1080).equals(stored) ? 1080 : 0;
    }

    int displayedResolution() {
        int resolution = selectedResolution();
        if (resolution != 0) return resolution;
        try {
            return (Integer) getResolution.invoke(feature.get(null)) == 1080 ? 1080 : 720;
        } catch (ReflectiveOperationException | RuntimeException error) {
            reportError.accept(error);
            return 720;
        }
    }

    void selectResolution(int resolution) {
        preferences.edit().putInt(RESOLUTION, resolution).apply();
    }

    void selectMinute() {
        preferences.edit().putBoolean(MINUTE, true).apply();
        playback.refresh(this::usesMinute);
    }
}
