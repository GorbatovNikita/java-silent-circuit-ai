package ru.hck.voice.ui;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import ru.hck.voice.ui.themes.Palette;

/**
 * Complete visual shell: four tabs, their content and bottom navigation.
 * It has no Activity, service, storage or permission dependency.
 */
public final class VoiceShell {
    private static final String[] TAB_LABELS = {"Запись", "Записи", "Задачи", "Настройки"};
    private static final int[] TAB_ICONS = {R.drawable.ic_mic, R.drawable.ic_list,
            R.drawable.ic_tasks, R.drawable.ic_settings};

    private final Context ctx;
    private final LinearLayout root;
    private final LinearLayout navBar;
    private final FrameLayout content;
    private final PreviewScreen[] screens = new PreviewScreen[4];
    private final FrameLayout[] navPills = new FrameLayout[4];
    private final ImageView[] navIcons = new ImageView[4];
    private final TextView[] navLabels = new TextView[4];
    private int tab = -1;

    public VoiceShell(Context context, VoiceData data, VoiceActions actions) {
        ctx = context;
        screens[0] = new RecordScreen(ctx, data, actions);
        screens[1] = new LibraryScreen(ctx, data, actions);
        screens[2] = new TasksScreen(ctx, data, actions);
        screens[3] = new SettingsScreen(ctx, data, actions);

        root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Palette.BG);

        content = new FrameLayout(ctx);
        for (PreviewScreen screen : screens) {
            screen.view().setVisibility(View.GONE);
            content.addView(screen.view(), new FrameLayout.LayoutParams(-1, -1));
        }
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));

        navBar = new LinearLayout(ctx);
        navBar.setOrientation(LinearLayout.VERTICAL);
        navBar.setBackgroundColor(Palette.SURFACE);
        View divider = new View(ctx);
        divider.setBackgroundColor(Palette.BORDER);
        navBar.addView(divider, new LinearLayout.LayoutParams(-1, Math.max(1, Ui.dp(ctx, 1))));

        LinearLayout navRow = new LinearLayout(ctx);
        navRow.setPadding(Ui.dp(ctx, 8), Ui.dp(ctx, 8), Ui.dp(ctx, 8), Ui.dp(ctx, 8));
        for (int i = 0; i < TAB_LABELS.length; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(ctx);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setOnClickListener(v -> showTab(index));

            FrameLayout pill = new FrameLayout(ctx);
            ImageView icon = new ImageView(ctx);
            icon.setImageResource(TAB_ICONS[i]);
            pill.addView(icon, new FrameLayout.LayoutParams(Ui.dp(ctx, 24), Ui.dp(ctx, 24), Gravity.CENTER));
            item.addView(pill, new LinearLayout.LayoutParams(Ui.dp(ctx, 60), Ui.dp(ctx, 32)));

            TextView label = Ui.text(ctx, TAB_LABELS[i], 11, Palette.MUTED);
            label.setGravity(Gravity.CENTER);
            item.addView(label, Ui.margins(Ui.lp(-2, -2), ctx, 0, 4, 0, 0));

            navPills[i] = pill;
            navIcons[i] = icon;
            navLabels[i] = label;
            navRow.addView(item, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        navBar.addView(navRow);
        root.addView(navBar, new LinearLayout.LayoutParams(-1, -2));

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            boolean imeShown = ime.bottom > bars.bottom;
            view.setPadding(bars.left, bars.top, bars.right, imeShown ? ime.bottom : 0);
            navBar.setPadding(0, 0, 0, imeShown ? 0 : bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        showTab(0);
    }

    public View view() {
        return root;
    }

    private void showTab(int index) {
        if (tab >= 0) screens[tab].onShow();
        tab = index;
        for (int i = 0; i < screens.length; i++) {
            screens[i].view().setVisibility(i == index ? View.VISIBLE : View.GONE);
        }
        screens[index].onShow();
        for (int i = 0; i < TAB_LABELS.length; i++) {
            boolean selected = i == tab;
            navPills[i].setBackground(selected
                    ? Ui.box(ctx, Palette.alpha(Palette.ACCENT, 0x40), 16)
                    : Ui.transparent());
            navIcons[i].setColorFilter(selected ? Palette.ACCENT_SOFT : Palette.MUTED);
            navLabels[i].setTextColor(selected ? Palette.TEXT : Palette.MUTED);
        }
    }
}
