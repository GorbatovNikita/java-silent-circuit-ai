package ru.hck.voice.ui;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.Locale;

import ru.hck.voice.ui.themes.Palette;

/** Recording screen rendered entirely from supplied state; every action is delegated. */
final class RecordScreen extends PreviewScreen {
    private static final String[] MODE_HINTS = {
            "Звук без обработки телефона, максимум деталей. Лучше всего в тихой комнате",
            "Компактные файлы и быстрая обработка. Для чёткой речи рядом с микрофоном",
            "Для шумных мест: подавление шума при записи и перед расшифровкой"
    };
    private static final int[] BITRATES = {192000, 64000, 128000};

    private final ScrollView scroll;
    private final PreviewModel.RecordingState state;

    RecordScreen(Context context, VoiceData data, VoiceActions actions) {
        super(context, data, actions);
        state = data.recordingState();
        scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        scroll.addView(build(), new FrameLayout.LayoutParams(-1, -2));
    }

    @Override View view() {
        return scroll;
    }

    private View build() {
        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(16), dp(20), dp(24));

        page.addView(Ui.bold(ctx, "Запись", 28, Palette.TEXT));
        page.addView(Ui.space(ctx, 18));

        LinearLayout card = Ui.card(ctx);
        card.setPadding(dp(18), dp(18), dp(18), dp(20));

        int color = stateColor();
        boolean idle = state.state == PreviewModel.STATE_IDLE;
        boolean paused = state.state == PreviewModel.STATE_PAUSED;

        LinearLayout status = new LinearLayout(ctx);
        status.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(ctx);
        dot.setBackground(Ui.oval(color));
        status.addView(dot, new LinearLayout.LayoutParams(dp(10), dp(10)));
        TextView stateLabel = Ui.text(ctx, idle ? "Микрофон готов" : paused ? "Пауза" : "Идёт запись",
                14, Palette.TEXT);
        status.addView(stateLabel, Ui.margins(Ui.lp(0, -2, 1f), ctx, 10, 0, 0, 0));
        status.addView(Ui.mono(ctx, "— dB", 13, Palette.MUTED));
        card.addView(status);

        TextView timer = Ui.mono(ctx, Fmt.clock(state.elapsedMs), 56, Palette.TEXT);
        timer.setGravity(Gravity.CENTER);
        card.addView(timer, Ui.margins(Ui.lp(-1, -2), ctx, 0, 20, 0, 12));

        Ui.Waveform wave = new Ui.Waveform(ctx);
        wave.setActiveColor(paused ? Palette.ORANGE : idle ? Palette.MUTED : Palette.RECORD);
        wave.clear();
        card.addView(wave, new LinearLayout.LayoutParams(-1, dp(64)));

        LinearLayout controls = new LinearLayout(ctx);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout pauseButton = Ui.iconButton(ctx, paused ? R.drawable.ic_play : R.drawable.ic_pause,
                Palette.TEXT, Palette.SURFACE_2, 56, 26, "Пауза", v -> {
                    if (state.state == PreviewModel.STATE_RECORDING) actions.pauseRecording();
                    else if (state.state == PreviewModel.STATE_PAUSED) actions.resumeRecording();
                });
        pauseButton.setEnabled(!idle);
        pauseButton.setAlpha(idle ? 0.35f : 1f);

        FrameLayout recordButton = Ui.iconButton(ctx, idle ? R.drawable.ic_mic : R.drawable.ic_stop,
                0xFFFFFFFF, Palette.RECORD, 84, 38, "Запись",
                v -> {
                    if (state.state == PreviewModel.STATE_IDLE) actions.startRecording();
                    else actions.stopRecording();
                });
        FrameLayout importButton = Ui.iconButton(ctx, R.drawable.ic_import, Palette.TEXT,
                Palette.SURFACE_2, 56, 26, "Импорт аудио", v -> actions.pickAudio());

        controls.addView(column(pauseButton, Ui.text(ctx, paused ? "Продолжить" : "Пауза", 12, Palette.MUTED)),
                Ui.lp(0, -2, 1f));
        controls.addView(column(recordButton, Ui.text(ctx, idle ? "Начать запись" : "Остановить и сохранить",
                12, Palette.TEXT)), Ui.lp(0, -2, 1.3f));
        controls.addView(column(importButton, Ui.text(ctx, "Импорт", 12, Palette.MUTED)), Ui.lp(0, -2, 1f));
        card.addView(controls, Ui.margins(Ui.lp(-1, -2), ctx, 0, 20, 0, 0));

        page.addView(card);

        page.addView(Ui.space(ctx, 16));
        LinearLayout preset = Ui.card(ctx);
        LinearLayout head = new LinearLayout(ctx);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(Ui.icon(ctx, R.drawable.ic_tune, Palette.ACCENT_SOFT, 20));
        head.addView(Ui.bold(ctx, "Настройка звука", 16, Palette.TEXT),
                Ui.margins(Ui.lp(-2, -2), ctx, 10, 0, 0, 0));
        preset.addView(head);
        preset.addView(Ui.text(ctx, "Режим", 12, Palette.MUTED), Ui.margins(Ui.lp(-2, -2), ctx, 0, 16, 0, 8));

        final TextView modeHint = Ui.text(ctx, MODE_HINTS[0], 12, Palette.MUTED);
        final TextView sizeHint = Ui.text(ctx, sizeText(BITRATES[0]), 12, Palette.MUTED);
        Ui.Segmented modeChoice = new Ui.Segmented(ctx, new String[]{"Точный", "Быстрый", "Real-life"},
                0, index -> {
                    actions.setRecordMode(index);
                    modeHint.setText(MODE_HINTS[index]);
                    sizeHint.setText(sizeText(BITRATES[index]));
                });
        modeChoice.setEnabled(idle);
        preset.addView(modeChoice);
        modeHint.setLineSpacing(dp(1), 1f);
        preset.addView(modeHint, Ui.margins(Ui.lp(-1, -2), ctx, 2, 8, 0, 0));
        preset.addView(sizeHint, Ui.margins(Ui.lp(-2, -2), ctx, 2, 4, 0, 0));

        LinearLayout autoRow = new LinearLayout(ctx);
        autoRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout autoText = new LinearLayout(ctx);
        autoText.setOrientation(LinearLayout.VERTICAL);
        autoText.addView(Ui.text(ctx, "Расшифровать после записи", 15, Palette.TEXT));
        autoText.addView(Ui.text(ctx, "Запустится в фоне сразу после остановки", 12, Palette.MUTED),
                Ui.margins(Ui.lp(-2, -2), ctx, 0, 3, 0, 0));
        autoRow.addView(autoText, Ui.lp(0, -2, 1f));
        Switch autoSwitch = Ui.toggle(ctx, data.settings().autoTranscribe,
                (b, on) -> actions.setAutoTranscribe(on));
        autoRow.addView(autoSwitch);
        preset.addView(autoRow, Ui.margins(Ui.lp(-1, -2), ctx, 0, 18, 0, 0));
        page.addView(preset);
        return page;
    }

    private int stateColor() {
        if (state.state == PreviewModel.STATE_IDLE) return Palette.MUTED;
        if (state.state == PreviewModel.STATE_PAUSED) return Palette.ORANGE;
        return Palette.RECORD;
    }

    private LinearLayout column(View top, TextView label) {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(top);
        col.addView(label, Ui.margins(Ui.lp(-2, -2), ctx, 0, 8, 0, 0));
        return col;
    }

    private static String sizeText(int bitrate) {
        double mbPerHour = bitrate * 3600.0 / 8.0 / 1_000_000.0;
        return String.format(Locale.ROOT, "≈ %.0f МБ на час записи", mbPerHour);
    }
}
