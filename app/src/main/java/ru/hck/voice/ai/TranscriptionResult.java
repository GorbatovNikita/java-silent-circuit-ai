package ru.hck.voice.ai;

import androidx.annotation.Nullable;

import java.util.List;

import ru.hck.voice.database.entity.Transcription;
import ru.hck.voice.json.Segment;

public class TranscriptionResult {
    public List<Segment> segments;
    public String errorMessage;

    private boolean completed;

    public TranscriptionResult(List<Segment> segments)
    {
        this.segments = segments;
        this.completed = false;
    }

    public TranscriptionResult(@Nullable String errrorMessage)
    {
        this.completed = false;
        this.errorMessage = errrorMessage;
    }

    public boolean isCompleted(){
        return completed;
    }
}
