package ru.hck.voice.preview;

import ru.hck.voice.ui.VoiceActions;

/** Every in-screen action is deliberately inert in the UI-only build. */
final class PreviewActions implements VoiceActions {
    @Override public void startRecording() {}
    @Override public void stopRecording() {}
    @Override public void pauseRecording() {}
    @Override public void resumeRecording() {}
    @Override public void pickAudio() {}
    @Override public void openRecording(long id) {}
    @Override public void deleteRecording(long id) {}
    @Override public void setRecordMode(int mode) {}
    @Override public void setLanguage(int index) {}
    @Override public void setSpeakerCount(int count) {}
    @Override public void setDenoise(boolean enabled) {}
    @Override public void setAutoTranscribe(boolean enabled) {}
    @Override public void setSpeakerColors(boolean enabled) {}
    @Override public void downloadModels() {}
    @Override public void setTaskDone(long id, boolean done) {}
}
