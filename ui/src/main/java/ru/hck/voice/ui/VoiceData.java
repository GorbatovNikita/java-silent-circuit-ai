package ru.hck.voice.ui;

import java.util.List;

/** Read-only state supplied to the UI by whatever is hosting it. */
public interface VoiceData {
    List<PreviewModel.Recording> recordings();
    List<PreviewModel.Task> tasks();
    PreviewModel.Settings settings();
    PreviewModel.RecordingState recordingState();
}
