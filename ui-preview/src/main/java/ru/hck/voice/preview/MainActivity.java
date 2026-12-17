package ru.hck.voice.preview;

import android.os.Bundle;

import androidx.activity.ComponentActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import ru.hck.voice.ui.VoiceShell;

/** Thin launcher for the UI-only build. It wires fixed data and inert actions only. */
public final class MainActivity extends ComponentActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        setContentView(new VoiceShell(this, new PreviewData(), new PreviewActions()).view());
    }
}
