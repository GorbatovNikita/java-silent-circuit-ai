package ru.hck.voice.preview;

import java.util.Arrays;
import java.util.List;

import ru.hck.voice.ui.PreviewModel;
import ru.hck.voice.ui.VoiceData;
import ru.hck.voice.ui.themes.Palette;

/** Fixed sample state for the UI-only build. Nothing here reads or writes application data. */
final class PreviewData implements VoiceData {
    private static final long SAMPLE_TIME = 1766000000000L;

    private final List<PreviewModel.Recording> recordings = Arrays.asList(
            recording(1, "Встреча команды", SAMPLE_TIME, 1840000, 2, 2,
                    "Обсудили сроки запуска и распределили задачи между участниками."),
            recording(2, "Идеи для проекта", SAMPLE_TIME - 86400000L, 542000, 1, 0,
                    "Записали несколько идей для следующей версии приложения."),
            recording(3, "Заметка о звонке", SAMPLE_TIME - 172800000L, 0, 0, 0, "")
    );

    private final List<PreviewModel.Task> tasks = Arrays.asList(
            new PreviewModel.Task(1, 1, "Встреча команды", "Анна", 320000,
                    "Подготовить план запуска", false, "до пятницы"),
            new PreviewModel.Task(2, 1, "Встреча команды", "Михаил", 780000,
                    "Проверить макеты экранов", false, ""),
            new PreviewModel.Task(3, 2, "Идеи для проекта", "", 120000,
                    "Собрать список идей", true, "")
    );

    private final PreviewModel.Settings settings = new PreviewModel.Settings(
            0, 0, false, true, true, false, false, "", "", 0, "0 МБ");

    private final PreviewModel.RecordingState recordingState =
            new PreviewModel.RecordingState(PreviewModel.STATE_IDLE, 0);

    private static PreviewModel.Recording recording(long id, String title, long createdAt, long durationMs,
                                                    int speakers, int tasks, String transcript) {
        return new PreviewModel.Recording(id, title, createdAt, durationMs, transcript,
                "Готово", Palette.GREEN, true, false, -1, speakers, tasks);
    }

    @Override public List<PreviewModel.Recording> recordings() { return recordings; }
    @Override public List<PreviewModel.Task> tasks() { return tasks; }
    @Override public PreviewModel.Settings settings() { return settings; }
    @Override public PreviewModel.RecordingState recordingState() { return recordingState; }
}
