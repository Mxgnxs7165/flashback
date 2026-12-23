package local.mint.flashback60;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;
import android.widget.ImageView;

import org.json.JSONException;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.error.XposedFrameworkError;

public final class FlashbackTrial extends XposedModule {
    private static final String TAG = "Flashback60Trial";
    private static final String RECORDER_API = "com.oplus.mmediakit.recorder.export.IRecorder";
    private static final String RECORD_REQUEST = "com.oplus.mmediakit.recorder.export.RecordRequest";
    private static final String FEATURE = "business.module.gamephoto.GamePhotoFeature";
    private static final String CAPTURE = "business.module.gamephoto.back.ScreenBackCapImpl";

    private String process;
    private boolean installed;
    private boolean bootstrapRegistered;

    @Override
    public void onModuleLoaded(ModuleLoadedParam param) {
        process = param.getProcessName();
        if (TrialPolicy.PACKAGE.equals(process)) {
            log(Log.INFO, TAG, "LSPosed cargó Flashback en el Asistente.");
        }
    }

    @Override
    public void onPackageLoaded(PackageLoadedParam app) {
        if (!isTarget(app)) return;
        registerBootstrap(app.getDefaultClassLoader());
    }

    @Override
    public void onPackageReady(PackageReadyParam app) {
        if (!isTarget(app) || bootstrapRegistered) return;
        registerBootstrap(app.getClassLoader());
    }

    private boolean isTarget(PackageLoadedParam app) {
        return TrialPolicy.isTarget(app.getPackageName(), process, app.isFirstPackage());
    }

    private void registerBootstrap(ClassLoader loader) {
        if (bootstrapRegistered) return;
        try {
            Method create = load(loader, "business.GameSpaceApplication").getDeclaredMethod("onCreate");
            hook(create).intercept(chain -> {
                try {
                    Application context = (Application) chain.getThisObject();
                    long version = context.getPackageManager()
                            .getPackageInfo(TrialPolicy.PACKAGE, 0).getLongVersionCode();
                    if (!installed) {
                        if (TrialPolicy.supportsAssistantVersion(version)) {
                            if (version == TrialPolicy.ASSISTANT_11_0_9) {
                                install(loader, context);
                            } else {
                                new Assistant1124(this, loader, context, this::logSkipped).install();
                                log(Log.INFO, TAG, "Ajustes de Flashback disponibles para el Asistente 11.2.4.");
                            }
                            installed = true;
                        } else {
                            log(Log.WARN, TAG, "Versión del Asistente fuera del alcance: " + version);
                        }
                    }
                } catch (PackageManager.NameNotFoundException | ReflectiveOperationException
                         | RuntimeException | LinkageError | XposedFrameworkError error) {
                    log(Log.WARN, TAG, "No se pudo iniciar Flashback en el Asistente.", error);
                }
                return chain.proceed();
            });
            bootstrapRegistered = true;
            log(Log.INFO, TAG, "Inicio del Asistente interceptado en onCreate.");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError | XposedFrameworkError error) {
            log(Log.WARN, TAG, "No se pudo preparar el inicio de Flashback.", error);
        }
    }

    private void install(ClassLoader loader, Context context) throws ReflectiveOperationException {
        SharedPreferences preferences = context.getSharedPreferences(CaptureSettings.GROUP, Context.MODE_PRIVATE);
        NativeCaptureMenu menu = new NativeCaptureMenu(loader, preferences, this::logSkipped);
        Class<?> featureClass = load(loader, FEATURE);
        Field instance = featureClass.getField("INSTANCE");
        Method retro = featureClass.getMethod("getScreenBackCapSwitch");
        Method motion = featureClass.getMethod("getLivePhotoCapSwitch");
        Method replay = featureClass.getMethod("getScreenReplayOfDeathSwitch");
        Method supportVersion = featureClass.getDeclaredMethod("getSupportVersion");

        Class<?> recorderApi = load(loader, RECORDER_API);
        Class<?> listener = load(loader, RECORDER_API + "$RecordListener");
        Class<?> request = load(loader, RECORD_REQUEST);
        Method capture = load(loader, CAPTURE).getDeclaredMethod("K", recorderApi, int.class, int.class,
                boolean.class, HashMap.class, listener);
        Method start = load(loader, "oge").getDeclaredMethod("startRecord", request, listener);

        // These fields and consumers were checked in the installed DEX.
        Field fps = request.getDeclaredField("g");
        Field profile = request.getDeclaredField("d");
        Field bitrate = request.getDeclaredField("h");
        if (fps.getType() != int.class || profile.getType() != int.class || bitrate.getType() != float.class) {
            throw new NoSuchFieldException("Tipos inesperados en los parámetros de grabación del Asistente");
        }
        fps.setAccessible(true);
        profile.setAccessible(true);
        bitrate.setAccessible(true);
        ThreadLocal<Object> scopedRecorder = new ThreadLocal<>();

        HookHandle startup = hook(start).intercept(chain -> {
            Object scoped = scopedRecorder.get();
            if (scoped != null && scoped == chain.getThisObject()) {
                Object parameters = chain.getArg(0);
                if (parameters != null && parameters.getClass() == request) {
                    configure(parameters, fps, profile, bitrate, preferences);
                }
            }
            return chain.proceed();
        });
        HookHandle captureHook = null;
        HookHandle menuHook = null;
        HookHandle overlayHook = null;
        try {
            captureHook = hook(capture).intercept(chain -> {
                Object previous = scopedRecorder.get();
                scopedRecorder.remove();
                try {
                    try {
                        Object feature = instance.get(null);
                        if (TrialPolicy.isRetroOnly((Boolean) retro.invoke(feature),
                                (Boolean) motion.invoke(feature), (Boolean) replay.invoke(feature))) {
                            scopedRecorder.set(chain.getArg(0));
                        }
                    } catch (ReflectiveOperationException | RuntimeException error) {
                        logSkipped(error);
                    }
                    return chain.proceed();
                } finally {
                    if (previous == null) scopedRecorder.remove();
                    else scopedRecorder.set(previous);
                }
            });
            menuHook = hook(menu.initialize).intercept(chain -> {
                Object result = chain.proceed();
                try {
                    if (menu.addTo(chain.getThisObject())) {
                        log(Log.INFO, TAG, "Fila de Flashback añadida a los ajustes del Asistente.");
                    }
                } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                    logSkipped(error);
                }
                return result;
            });
            overlayHook = hook(menu.initializeOverlay).intercept(chain -> {
                Object result = chain.proceed();
                try {
                    if (menu.addToOverlay(chain.getThisObject())) {
                        log(Log.INFO, TAG, "Fila de Flashback añadida al panel dentro del juego.");
                    }
                } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                    logSkipped(error);
                }
                return result;
            });
            hook(supportVersion).intercept(chain -> {
                Object result = chain.proceed();
                if (result instanceof Integer) {
                    int stock = (Integer) result;
                    int selected = TrialPolicy.withQualitySelector(stock);
                    if (selected != stock) {
                        return selected;
                    }
                }
                return result;
            });
        } catch (RuntimeException | LinkageError | XposedFrameworkError error) {
            if (overlayHook != null) overlayHook.unhook();
            if (menuHook != null) menuHook.unhook();
            if (captureHook != null) captureHook.unhook();
            startup.unhook();
            throw error;
        }
        log(Log.INFO, TAG, "Ajustes de Flashback disponibles para el Asistente 11.0.9.");
        try {
            RetroDuration duration = new RetroDuration(loader, featureClass, preferences, this::logSkipped);
            installDuration(loader, recorderApi, menu, duration);
            try {
                installMinutePlayback(loader, duration);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError | XposedFrameworkError error) {
                log(Log.WARN, TAG, "No se pudo habilitar el icono de 60 s.", error);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError | XposedFrameworkError error) {
            log(Log.WARN, TAG, "No se pudo habilitar la duración de 60 s.", error);
        }
    }

    private void installMinutePlayback(ClassLoader loader, RetroDuration duration)
            throws ReflectiveOperationException {
        MinutePlayback playback = new MinutePlayback(loader, this::logSkipped);
        // Let the native item finish its own drawable setup before applying the 60-second icon.
        hook(playback.setResource).intercept(chain -> {
            int resource = (Integer) chain.getArg(0);
            Object result = chain.proceed();
            if (playback.isPlaybackIcon(resource) && minuteSelected(duration)) {
                try {
                    playback.showMinuteIcon(chain.getThisObject());
                } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                    logSkipped(error);
                }
            }
            return result;
        });
        duration.onChoiceChanged(() -> playback.refresh(() -> minuteSelected(duration)));
        try {
            MinutePlayback.Animation animation = new MinutePlayback.Animation(loader);
            hook(animation.setAnimation).intercept(chain -> {
                int resource = (Integer) chain.getArg(0);
                if (animation.isPlaybackAnimation(resource) && minuteSelected(duration)) {
                    try {
                        animation.showMinute((ImageView) chain.getThisObject());
                        return null;
                    } catch (IOException | JSONException | ReflectiveOperationException | RuntimeException
                             | LinkageError error) {
                        logSkipped(error);
                    }
                }
                return chain.proceed();
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError | XposedFrameworkError error) {
            log(Log.WARN, TAG, "No se pudo habilitar la animación de 60 s.", error);
        }
    }

    private boolean minuteSelected(RetroDuration duration) {
        try {
            return duration.usesMinute();
        } catch (ReflectiveOperationException | RuntimeException error) {
            logSkipped(error);
            return false;
        }
    }

    private void installDuration(ClassLoader loader, Class<?> recorderApi, NativeCaptureMenu menu,
                                 RetroDuration duration) throws ReflectiveOperationException {
        Class<?> capture = load(loader, CAPTURE);
        Field recorder = capture.getField("b");
        Method save = capture.getDeclaredMethod("r", long.class);
        Class<?> listener = load(loader, recorderApi.getName() + "$FetchBackVideoListener");
        Method export = load(loader, "oge").getDeclaredMethod("fetchBackVideo",
                String.class, long.class, listener);
        ThreadLocal<Object> scopedExport = new ThreadLocal<>();
        List<HookHandle> handles = new ArrayList<>();
        try {
            handles.add(hook(export).intercept(chain -> {
                Object target = scopedExport.get();
                long original = (Long) chain.getArg(1);
                if (target != null && target == chain.getThisObject()
                        && (original == 15_000_000L || original == 30_000_000L)) {
                    log(Log.INFO, TAG, "Solicitando 60 s del búfer de retrospectiva.");
                    return chain.proceed(new Object[]{chain.getArg(0), RetroDuration.MINUTE_US, chain.getArg(2)});
                }
                return chain.proceed();
            }));
            handles.add(hook(save).intercept(chain -> {
                Object previous = scopedExport.get();
                scopedExport.remove();
                try {
                    try {
                        if (duration.usesMinute()) scopedExport.set(recorder.get(null));
                    } catch (ReflectiveOperationException | RuntimeException error) {
                        logSkipped(error);
                    }
                    return chain.proceed();
                } finally {
                    if (previous == null) scopedExport.remove();
                    else scopedExport.set(previous);
                }
            }));
            handles.add(hook(menu.initializeOverlay).intercept(chain -> {
                Object result = chain.proceed();
                try {
                    duration.refreshOverlay(chain.getThisObject());
                } catch (ReflectiveOperationException | RuntimeException error) {
                    logSkipped(error);
                }
                return result;
            }));
            handles.add(hook(duration.standaloneInit).intercept(chain -> {
                Object result = chain.proceed();
                try {
                    duration.addStandaloneChoice(chain.getThisObject());
                } catch (ReflectiveOperationException | RuntimeException error) {
                    logSkipped(error);
                }
                return result;
            }));
            handles.add(hook(duration.standaloneRefresh).intercept(chain -> {
                Object result = chain.proceed();
                try {
                    duration.refreshStandalone(chain.getThisObject());
                } catch (ReflectiveOperationException | RuntimeException error) {
                    logSkipped(error);
                }
                return result;
            }));
            handles.add(hook(duration.overlayPopup).intercept(chain -> {
                try {
                    if (duration.showOverlay(chain.getThisObject())) return null;
                } catch (ReflectiveOperationException | RuntimeException error) {
                    logSkipped(error);
                }
                return chain.proceed();
            }));
        } catch (RuntimeException | LinkageError | XposedFrameworkError error) {
            for (int index = handles.size() - 1; index >= 0; index--) {
                handles.get(index).unhook();
            }
            throw error;
        }
    }

    private void configure(Object request, Field fps, Field profile, Field bitrate,
                           SharedPreferences preferences) {
        try {
            int stockRate = fps.getInt(request);
            int stockProfile = profile.getInt(request);
            float stockBitrate = bitrate.getFloat(request);
            if (!TrialPolicy.isBaseline(stockRate, stockProfile, stockBitrate)) return;

            CaptureSettings selected = CaptureSettings.read(preferences.getAll());
            float selectedBitrate = selected.requestedBitrate(stockBitrate);
            // The per-game resolution is owned by the Assistant. Only set FPS and bitrate.
            try {
                bitrate.setFloat(request, selectedBitrate);
                fps.setInt(request, selected.fps);
            } catch (ReflectiveOperationException | RuntimeException error) {
                bitrate.setFloat(request, stockBitrate);
                fps.setInt(request, stockRate);
                throw error;
            }
            log(Log.INFO, TAG, "Retrospectiva: " + (stockProfile == 1 ? "1080p" : "720p")
                    + ", " + selectedBitrate + " Mb/s, objetivo de " + selected.fps + " FPS.");
        } catch (ReflectiveOperationException | RuntimeException error) {
            logSkipped(error);
        }
    }

    private static Class<?> load(ClassLoader loader, String name) throws ClassNotFoundException {
        return Class.forName(name, false, loader);
    }

    private void logSkipped(Throwable error) {
        log(Log.WARN, TAG, "Ajuste de Flashback omitido.", error);
    }
}
