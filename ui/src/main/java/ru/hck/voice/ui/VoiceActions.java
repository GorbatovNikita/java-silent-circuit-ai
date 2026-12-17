package ru.hck.voice.ui;

/** User intents emitted by the UI. The UI never performs these operations itself. */
public interface VoiceActions {
    void startRecording();
    void stopRecording();
    void pauseRecording();
    void resumeRecording();
    void pickAudio();
    void openRecording(long id);
    void deleteRecording(long id);
    void setRecordMode(int mode);
    void setLanguage(int index);
    void setSpeakerCount(int count);
    void setDenoise(boolean enabled);
    void setAutoTranscribe(boolean enabled);
    void setSpeakerColors(boolean enabled);
    void downloadModels();
    void setTaskDone(long id, boolean done);
}
