package ru.hck.voice.ui;

import android.content.Context;
import android.view.View;

/** A screen that only renders supplied state and reports intents through {@link VoiceActions}. */
abstract class PreviewScreen {
    protected final Context ctx;
    protected final VoiceData data;
    protected final VoiceActions actions;

    PreviewScreen(Context context, VoiceData data, VoiceActions actions) {
        this.ctx = context;
        this.data = data;
        this.actions = actions;
    }

    abstract View view();

    void onShow() {}

    protected int dp(float value) {
        return Ui.dp(ctx, value);
    }
}
