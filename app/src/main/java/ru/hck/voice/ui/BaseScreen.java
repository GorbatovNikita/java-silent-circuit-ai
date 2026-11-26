package ru.hck.voice.ui;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import ru.hck.voice.MainActivity;
import ru.hck.voice.Settings;

/**
 * Основа экрана. Обновление данных откладывается и склеивается: во время расшифровки база сообщает
 * об изменениях очень часто, а перерисовывать список на каждое из них незачем.
 * Скрытый экран только помечается устаревшим и обновится при показе.
 */
public abstract class BaseScreen {
    protected final MainActivity host;
    protected final Context ctx;
    protected final Settings settings;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean shown = false;
    private boolean dirty = true;
    private boolean scheduled = false;

    public BaseScreen(MainActivity host) {
        this.host = host;
        this.ctx = host;
//        this.db = RecordingDb.get(host);
        this.settings = new Settings(host);
    }

    public abstract View view();

    public void onShow() {
        shown = true;
        if (dirty) {
            handler.removeCallbacksAndMessages(null);
            scheduled = false;
            dirty = false;
        }
    }

    public void onHide() {
        shown = false;
    }

    /** Данные записи изменились; id < 0 — изменились сразу несколько записей или глобальное состояние. */
    public void onDataChanged(long recordingId) {
        if (!shown) {
            dirty = true;
            return;
        }
        if (scheduled) return;
        scheduled = true;
        handler.postDelayed(() -> {
            scheduled = false;
            dirty = false;
        }, 150);
    }

    public void release() {
        handler.removeCallbacksAndMessages(null);
        shown = false;
    }

    protected int dp(float value) {
        return Ui.dp(ctx, value);
    }
}