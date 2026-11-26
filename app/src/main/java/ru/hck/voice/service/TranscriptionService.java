package ru.hck.voice.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import ru.hck.voice.MainActivity;
import ru.hck.voice.R;
import ru.hck.voice.Settings;
import ru.hck.voice.Status;
import ru.hck.voice.ai.LocalTranscriptionEngine;
import ru.hck.voice.ai.TranscriptionResult;
import ru.hck.voice.database.entity.Transcription;
import ru.hck.voice.json.Converter;
import ru.hck.voice.json.Segment;
import ru.hck.voice.repository.ModelRepository;
import ru.hck.voice.repository.TranscriptionRepository;
import ru.hck.voice.utils.AudioDecoder;
import ru.hck.voice.utils.ProgressTracker;
import ru.hck.voice.viewmodel.TranscriptionViewModel;

/**
 * Фоновая обработка записей: загрузка моделей, декодирование, шумоподавление, диаризация и расшифровка.
 * Работает как служба переднего плана, поэтому не прерывается при сворачивании приложения и блокировке экрана.
 */
public class TranscriptionService extends Service {
    public static final String EXTRA_ID = "recording_id";
    public static final String EXTRA_OPEN = "open_recording";
    public static final String ACTION_MODELS = "com.example.action.DOWNLOAD_MODELS";

    private static final String CHANNEL_PROGRESS = "transcription";
    private static final String CHANNEL_DONE = "transcription_done";
    private static final int PROGRESS_NOTIFICATION = 42;

    private static final AtomicInteger PENDING = new AtomicInteger(0);
    private static volatile long activeId = -1;
    private static volatile ProgressTracker activeTracker = null;
    private static volatile boolean modelsBusy = false;
    private static volatile String modelsLabel = "";
    private static volatile int modelsPercent = -1;
    private static volatile String modelsError = "";

    private TranscriptionRepository transcriptionRepository;

    private final Handler main = new Handler(Looper.getMainLooper());
    private ExecutorService worker;
    private ModelRepository models;
    private Settings settings;

    /** Есть ли сейчас задачи в очереди или в работе. */
    public static boolean isActive() {
        return PENDING.get() > 0;
    }

    /** Строка прогресса для записи, которая обрабатывается сейчас: этап, «N из M», процент, время до конца. */
    public static String progressLabel(long recordingId) {
        ProgressTracker tracker = activeTracker;
        return recordingId == activeId && tracker != null ? tracker.label() : "";
    }

    /** Общая доля выполнения 0..100 для записи в работе или -1, если неизвестна. */
    public static int progressPercent(long recordingId) {
        ProgressTracker tracker = activeTracker;
        return recordingId == activeId && tracker != null ? tracker.percent() : -1;
    }

    public static boolean isDownloadingModels() { return modelsBusy; }

    public static String modelsLabel() { return modelsLabel; }

    public static int modelsPercent() { return modelsPercent; }

    /** Текст последней ошибки загрузки моделей; пустая строка, если ошибок не было. */
    public static String modelsError() { return modelsError; }

    /** Скачивает модели в фоне, без привязки к конкретной записи. */
    public static void downloadModels(Context context) {
        Intent intent = new Intent(context, TranscriptionService.class).setAction(ACTION_MODELS);
        ContextCompat.startForegroundService(context, intent);
    }

    /** Ставит запись в очередь. Бросает исключение, если система не разрешает запуск из фона. */
    public static void enqueue(Context context, long recordingId) {
        Intent intent = new Intent(context, TranscriptionService.class).putExtra(EXTRA_ID, recordingId);
        ContextCompat.startForegroundService(context, intent);
    }

    @Override public void onCreate() {
        super.onCreate();
        models = new ModelRepository(this);
        settings = new Settings(this);
        worker = Executors.newSingleThreadExecutor();

        transcriptionRepository = new TranscriptionRepository(getApplication());

        createChannels();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {

        boolean modelsAction = intent != null && ACTION_MODELS.equals(intent.getAction());
        ServiceCompat.startForeground(
                this,
                PROGRESS_NOTIFICATION,
                modelsAction ? progressNotification("Загрузка моделей", "Подготовка", -1)
                        : progressNotification("Расшифровка записи", "Подготовка к расшифровке", -1),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        );

        if (modelsAction) {
            if (!modelsBusy) startModelsDownload();
            else main.post(this::finishIfIdle);
            return START_NOT_STICKY;
        }
        final long id = intent == null ? -1 : intent.getLongExtra(EXTRA_ID, -1);
        if (id < 0) {
            finishIfIdle();
            return START_NOT_STICKY;
        }
        PENDING.incrementAndGet();
        worker.execute(() -> {
            try {
                process(id);
            } finally {
                activeId = -1;
                activeTracker = null;
                PENDING.decrementAndGet();
                main.post(this::finishIfIdle);
            }
        });
        return START_NOT_STICKY;
    }

    private void startModelsDownload() {
        modelsBusy = true;
        modelsError = "";
        modelsLabel = "Подготовка";
        modelsPercent = -1;
        PENDING.incrementAndGet();
        worker.execute(() -> {
            try {
                models.ensure(this::reportModels);
            } catch (Throwable e) {
                modelsError = e.getMessage() == null || e.getMessage().trim().isEmpty()
                        ? e.getClass().getSimpleName() : e.getMessage();
            } finally {
                modelsBusy = false;
                PENDING.decrementAndGet();
                main.post(this::finishIfIdle);
            }
        });
    }

    private void reportModels(String label, int percent) {
        modelsLabel = label;
        modelsPercent = percent;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(PROGRESS_NOTIFICATION, progressNotification("Загрузка моделей", label, percent));
        }
    }

    private void finishIfIdle() {
        if (PENDING.get() == 0) {
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
        }
    }

    private void process(long id) {
        try {

            Transcription transcription = transcriptionRepository.getTranscriptionByIdSync(id);

            if (transcription == null) return;
            File audio = new File(transcription.audioPath);
            if (!audio.isFile()) throw new IOException("Аудиофайл не найден");

            final boolean denoise = settings.denoise();
            final ProgressTracker tracker = new ProgressTracker(denoise);
            activeId = id;
            activeTracker = tracker;
            tracker.update(ProgressTracker.Stage.DECODE, -1f, "");
            report(id);

            ModelRepository.Models files = models.ensure((label, percent) -> {
                tracker.setNote(label, percent);
                report(id);
            });
            File denoiseModel = denoise ? models.ensureDenoiser((label, percent) -> {
                tracker.setNote(label, percent);
                report(id);
            }) : null;
            tracker.setNote(null, -1);
            tracker.update(ProgressTracker.Stage.DECODE, -1f, "");

            report(id);

            File pcmFile = new File(getCacheDir(), "pcm_" + id + ".raw");
            TranscriptionResult result;

            try {
                long durationMs;

                AudioDecoder.Pcm pcm = AudioDecoder.decodeToPcm(transcription.audioPath, pcmFile);
                durationMs = pcm.durationMs();

                if (denoise) {
                    tracker.update(ProgressTracker.Stage.DENOISE, 0f, "");
                    report(id);

                    File denoiceModel = new File("path");
                    //TODO: pull out denoiceModel path
                    pcm = LocalTranscriptionEngine.denoise(denoiceModel, pcm);
                }

                result = LocalTranscriptionEngine.process(pcm, files);
            } finally {
                //noinspection ResultOfMethodCallIgnored
                pcmFile.delete();
            }

            List<Segment> segments = result.segments;
            boolean withSpeakers = result.isCompleted();

            transcription = Converter.fillTranscriptionWithResult(transcription, result);

            notifyDone(transcription.title, id);
        } catch (Throwable e) {
            String message = e instanceof OutOfMemoryError
                    ? "Не хватило памяти. Запись слишком длинная для этого устройства: закройте другие приложения или разделите запись на части"
                    : e.getMessage() == null || e.getMessage().trim().isEmpty()
                    ? e.getClass().getSimpleName() : e.getMessage();
        }
    }

    /** Обновляет интерфейс и уведомление по текущему состоянию трекера. */
    private void report(long id) {
        ProgressTracker tracker = activeTracker;
        if (tracker == null) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(PROGRESS_NOTIFICATION,
                    progressNotification("Расшифровка записи", tracker.label(), tracker.percent()));
        }
    }

    private Notification progressNotification(String title, String text, int percent) {
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_PROGRESS) : new Notification.Builder(this);
        builder.setContentTitle(title)
                .setContentText(text)
                .setSmallIcon(R.drawable.ic_notification)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(openApp(-1));
        if (percent >= 0) builder.setProgress(100, percent, false);
        else builder.setProgress(0, 0, true);
        return builder.build();
    }

    private void notifyDone(String title, long id) {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager == null) return;
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_DONE) : new Notification.Builder(this);
        builder.setContentTitle("Расшифровка готова")
                .setContentText(title)
                .setSmallIcon(R.drawable.ic_notification)
                .setAutoCancel(true)
                .setContentIntent(openApp(id));
        manager.notify((int) (1000 + id % 100000), builder.build());
    }

    private PendingIntent openApp(long recordingId) {
        Intent intent = new Intent(this, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (recordingId >= 0) intent.putExtra(EXTRA_OPEN, recordingId);
        return PendingIntent.getActivity(this, (int) (recordingId + 1), intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private void createChannels() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL_PROGRESS, "Ход расшифровки",
                NotificationManager.IMPORTANCE_LOW));
        manager.createNotificationChannel(new NotificationChannel(CHANNEL_DONE, "Расшифровка готова",
                NotificationManager.IMPORTANCE_DEFAULT));
    }

    @Override public void onDestroy() {
        if (worker != null) worker.shutdownNow();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}