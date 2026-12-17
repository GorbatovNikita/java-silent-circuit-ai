package ru.hck.voice.ui;

import java.util.List;

/** Immutable data that the UI can render. It contains no persistence or domain behaviour. */
public final class PreviewModel {
    private PreviewModel() {}

    public static final int STATE_IDLE = 0;
    public static final int STATE_RECORDING = 1;
    public static final int STATE_PAUSED = 2;

    public static final class Recording {
        public final long id;
        public final String title;
        public final long createdAt;
        public final long durationMs;
        public final String transcript;
        public final String statusLabel;
        public final int statusColor;
        public final boolean finished;
        public final boolean busy;
        public final int progress;
        public final int speakers;
        public final int tasks;

        public Recording(long id, String title, long createdAt, long durationMs, String transcript,
                         String statusLabel, int statusColor, boolean finished, boolean busy,
                         int progress, int speakers, int tasks) {
            this.id = id;
            this.title = title;
            this.createdAt = createdAt;
            this.durationMs = durationMs;
            this.transcript = transcript;
            this.statusLabel = statusLabel;
            this.statusColor = statusColor;
            this.finished = finished;
            this.busy = busy;
            this.progress = progress;
            this.speakers = speakers;
            this.tasks = tasks;
        }
    }

    public static final class Task {
        public final long id;
        public final long recordingId;
        public final String recordingTitle;
        public final String speaker;
        public final long startMs;
        public final String text;
        public final boolean done;
        public final String deadline;

        public Task(long id, long recordingId, String recordingTitle, String speaker, long startMs,
                    String text, boolean done, String deadline) {
            this.id = id;
            this.recordingId = recordingId;
            this.recordingTitle = recordingTitle;
            this.speaker = speaker;
            this.startMs = startMs;
            this.text = text;
            this.done = done;
            this.deadline = deadline;
        }
    }

    public static final class Settings {
        public final int languageIndex;
        public final int speakerCount;
        public final boolean denoise;
        public final boolean autoTranscribe;
        public final boolean speakerColors;
        public final boolean modelsInstalled;
        public final boolean modelsBusy;
        public final String modelsLabel;
        public final String modelsError;
        public final int modelsPercent;
        public final String modelsSize;

        public Settings(int languageIndex, int speakerCount, boolean denoise, boolean autoTranscribe,
                        boolean speakerColors, boolean modelsInstalled, boolean modelsBusy,
                        String modelsLabel, String modelsError, int modelsPercent, String modelsSize) {
            this.languageIndex = languageIndex;
            this.speakerCount = speakerCount;
            this.denoise = denoise;
            this.autoTranscribe = autoTranscribe;
            this.speakerColors = speakerColors;
            this.modelsInstalled = modelsInstalled;
            this.modelsBusy = modelsBusy;
            this.modelsLabel = modelsLabel;
            this.modelsError = modelsError;
            this.modelsPercent = modelsPercent;
            this.modelsSize = modelsSize;
        }
    }

    public static final class RecordingState {
        public final int state;
        public final long elapsedMs;

        public RecordingState(int state, long elapsedMs) {
            this.state = state;
            this.elapsedMs = elapsedMs;
        }
    }
}
