package ru.hck.voice.ui;

import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

import ru.hck.voice.ui.themes.Palette;

/** Settings screen backed only by immutable display state and delegated intents. */
final class SettingsScreen extends PreviewScreen {
    private static final int MAX_SPEAKERS = 20;
    private static final long MODELS_BYTES = 639387718L + 6958444L + 39593761L;

    private final ScrollView scroll;

    SettingsScreen(Context context, VoiceData data, VoiceActions actions) {
        super(context, data, actions);
        scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        scroll.addView(build(), new FrameLayout.LayoutParams(-1, -2));
    }

    @Override View view() {
        return scroll;
    }

    private View build() {
        PreviewModel.Settings s = data.settings();
        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(16), dp(20), dp(24));
        page.addView(Ui.bold(ctx, "Настройки", 28, Palette.TEXT));
        page.addView(Ui.space(ctx, 18));

        LinearLayout recognition = section("Распознавание");
        recognition.addView(Ui.text(ctx, "Язык речи", 12, Palette.MUTED),
                Ui.margins(Ui.lp(-2, -2), ctx, 0, 14, 0, 8));
        Ui.Segmented language = new Ui.Segmented(ctx, new String[]{"Русский", "English", "Авто"},
                Math.max(0, Math.min(2, s.languageIndex)), index -> actions.setLanguage(index));
        recognition.addView(language);

        recognition.addView(Ui.text(ctx, "Число говорящих", 12, Palette.MUTED),
                Ui.margins(Ui.lp(-2, -2), ctx, 0, 18, 0, 8));
        final EditText speakerInput = new EditText(ctx);
        speakerInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        speakerInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2)});
        speakerInput.setSingleLine(true);
        speakerInput.setText(String.valueOf(Math.max(2, s.speakerCount)));
        speakerInput.setTextColor(Palette.TEXT);
        speakerInput.setHintTextColor(Palette.MUTED);
        speakerInput.setTextSize(15);
        speakerInput.setBackground(Ui.box(ctx, Palette.SURFACE_2, 12, Palette.BORDER));
        speakerInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        speakerInput.setVisibility(s.speakerCount > 0 ? View.VISIBLE : View.GONE);
        speakerInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence c, int a, int b, int d) {}
            @Override public void afterTextChanged(Editable e) {
                if (speakerInput.getVisibility() != View.VISIBLE) return;
                actions.setSpeakerCount(Math.max(1, parseOr(speakerInput, 2)));
            }
        });
        Ui.Segmented speakers = new Ui.Segmented(ctx, new String[]{"Авто", "Указать"},
                s.speakerCount > 0 ? 1 : 0, index -> {
                    boolean manual = index == 1;
                    speakerInput.setVisibility(manual ? View.VISIBLE : View.GONE);
                    actions.setSpeakerCount(manual ? Math.max(1, parseOr(speakerInput, 2)) : 0);
                });
        recognition.addView(speakers);
        recognition.addView(speakerInput, Ui.margins(Ui.lp(dp(96), -2), ctx, 0, 10, 0, 0));
        TextView speakersHint = Ui.text(ctx, "«Авто» подходит для большинства записей. Если знаете точное число "
                + "(от 1 до " + MAX_SPEAKERS + "), укажите его: разделение станет заметно точнее. "
                + "Действует на новые расшифровки.", 12, Palette.MUTED);
        speakersHint.setLineSpacing(dp(1), 1f);
        recognition.addView(speakersHint, Ui.margins(Ui.lp(-1, -2), ctx, 2, 8, 0, 0));
        recognition.addView(switchRow("Шумоподавление",
                "Очищать звук от шума перед расшифровкой. Небольшая модель (около 0,5 МБ) скачается при первом использовании.",
                s.denoise, actions::setDenoise));
        recognition.addView(switchRow("Расшифровать после записи",
                "Запускается в фоне сразу после остановки записи.",
                s.autoTranscribe, actions::setAutoTranscribe));
        page.addView(recognition);

        page.addView(Ui.space(ctx, 16));
        LinearLayout display = section("Отображение");
        display.addView(switchRow("Цвета говорящих",
                "Выделять реплики разных людей цветом. Выключено — чистый markdown.",
                s.speakerColors, actions::setSpeakerColors));
        page.addView(display);

        page.addView(Ui.space(ctx, 16));
        LinearLayout models = section("Модели распознавания");
        LinearLayout modelsBody = new LinearLayout(ctx);
        modelsBody.setOrientation(LinearLayout.VERTICAL);
        buildModels(modelsBody, s);
        models.addView(modelsBody, Ui.margins(Ui.lp(-1, -2), ctx, 0, 10, 0, 0));
        page.addView(models);
        return page;
    }

    private void buildModels(LinearLayout body, PreviewModel.Settings s) {
        if (s.modelsBusy) {
            body.addView(Ui.text(ctx, s.modelsLabel == null || s.modelsLabel.isEmpty() ? "Загрузка" : s.modelsLabel,
                    13, Palette.ACCENT_SOFT));
            Ui.ProgressLine line = new Ui.ProgressLine(ctx);
            line.set(s.modelsPercent);
            body.addView(line, Ui.margins(Ui.lp(-1, dp(4)), ctx, 0, 10, 0, 0));
            return;
        }
        if (s.modelsInstalled) {
            body.addView(Ui.text(ctx, "Установлены · " + s.modelsSize, 14, Palette.GREEN));
            body.addView(Ui.text(ctx, "Whisper Small, сегментация и распознавание голосов. Работают без интернета.",
                    12, Palette.MUTED), Ui.margins(Ui.lp(-1, -2), ctx, 0, 6, 0, 0));
            return;
        }
        body.addView(Ui.text(ctx, "Не установлены", 14, Palette.ORANGE));
        body.addView(Ui.text(ctx, String.format(Locale.ROOT,
                "Нужны для расшифровки. Загрузка один раз, около %.0f МБ; дальше всё работает без сети.",
                MODELS_BYTES / (1024.0 * 1024.0)), 12, Palette.MUTED),
                Ui.margins(Ui.lp(-1, -2), ctx, 0, 6, 0, 0));
        if (s.modelsError != null && !s.modelsError.isEmpty()) {
            body.addView(Ui.text(ctx, s.modelsError, 12, Palette.RED),
                    Ui.margins(Ui.lp(-1, -2), ctx, 0, 8, 0, 0));
        }
        body.addView(Ui.primaryButton(ctx,
                s.modelsError == null || s.modelsError.isEmpty() ? "Скачать модели" : "Повторить загрузку",
                v -> actions.downloadModels()), Ui.margins(Ui.lp(-1, -2), ctx, 0, 14, 0, 0));
    }

    private LinearLayout section(String title) {
        LinearLayout card = Ui.card(ctx);
        card.addView(Ui.bold(ctx, title, 16, Palette.TEXT));
        return card;
    }

    private View switchRow(String title, String subtitle, boolean checked,
                           java.util.function.Consumer<Boolean> change) {
        LinearLayout row = new LinearLayout(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout text = new LinearLayout(ctx);
        text.setOrientation(LinearLayout.VERTICAL);
        text.addView(Ui.text(ctx, title, 15, Palette.TEXT));
        TextView sub = Ui.text(ctx, subtitle, 12, Palette.MUTED);
        sub.setLineSpacing(dp(1), 1f);
        text.addView(sub, Ui.margins(Ui.lp(-1, -2), ctx, 0, 3, 0, 0));
        row.addView(text, Ui.margins(Ui.lp(0, -2, 1f), ctx, 0, 0, 12, 0));
        row.addView(Ui.toggle(ctx, checked, (b, on) -> change.accept(on)));
        row.setLayoutParams(Ui.margins(Ui.lp(-1, -2), ctx, 0, 18, 0, 0));
        return row;
    }

    private static int parseOr(EditText field, int fallback) {
        try {
            return Integer.parseInt(field.getText().toString().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
