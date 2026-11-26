package ru.hck.voice;

import ru.hck.voice.ui.themes.Palette;

/** Коды статуса записи. В базе хранятся коды, подписи и цвета выводятся только в интерфейсе. */
public final class Status {
    public static final String RECORDED = "recorded";
    public static final String QUEUED = "queued";
    public static final String MODELS = "models";
    public static final String DECODING = "decoding";
    public static final String RECOGNIZING = "recognizing";
    public static final String DONE = "done";
    public static final String DONE_NO_SPEAKERS = "done_no_speakers";
    public static final String ERROR = "error";

    private Status() {}

    public static String label(String code) {
        if (code == null) return "";
        switch (code) {
            case RECORDED: return "Не расшифровано";
            case QUEUED: return "В очереди";
            case MODELS: return "Загрузка моделей";
            case DECODING: return "Подготовка аудио";
            case RECOGNIZING: return "Расшифровка";
            case DONE: return "Готово";
            case DONE_NO_SPEAKERS: return "Без разметки говорящих";
            case ERROR: return "Ошибка";
            default: return code;
        }
    }

    public static boolean isBusy(String code) {
        return QUEUED.equals(code) || MODELS.equals(code) || DECODING.equals(code) || RECOGNIZING.equals(code);
    }

    public static boolean isFinished(String code) {
        return DONE.equals(code) || DONE_NO_SPEAKERS.equals(code);
    }

    public static int color(String code) {
        if (isFinished(code)) return Palette.GREEN;
        if (isBusy(code)) return Palette.ACCENT_SOFT;
        if (ERROR.equals(code)) return Palette.RED;
        return Palette.MUTED;
    }
}