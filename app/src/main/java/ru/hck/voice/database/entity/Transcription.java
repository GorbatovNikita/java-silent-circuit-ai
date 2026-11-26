package ru.hck.voice.database.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import ru.hck.voice.Status;

@Entity(tableName = "transcriptions")
public class Transcription {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "title")
    public String title;

    @NonNull
    @ColumnInfo(name = "status")
    public String status;

    @Nullable
    @ColumnInfo(name = "duration_ms")
    public Long durationMs;

    @NonNull
    @ColumnInfo(name = "audio_path")
    public String audioPath;

    @Nullable
    @ColumnInfo(name = "content")
    public String content;

    @Nullable
    @ColumnInfo(name = "tasks")
    public String tasks;

    @NonNull
    @ColumnInfo(name = "created_at")
    public long createdAt;

    public Transcription(@NonNull String title, @NonNull String status, long durationMs, @NonNull String audioPath, @NonNull String content, @NonNull String tasks) {
        this.title = title;
        this.status = status;
        this.durationMs = durationMs;
        this.audioPath = audioPath;
        this.content = content;
        this.tasks = tasks;
        this.createdAt = System.currentTimeMillis();
    }

    public Transcription(@NonNull String title, @NonNull String audioPath)
    {
        this.title = title;
        this.status = "UN";
        this.audioPath = audioPath;

        this.durationMs = null;
        this.content = null;
        this.tasks = null;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getAudioPath() {
        return audioPath;
    }

    public void setAudioPath(@NonNull String audioPath) {
        this.audioPath = audioPath;
    }

    @Nullable
    public String getContent() {
        return content;
    }

    @Nullable
    public long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(@Nullable long durationMs) {
        this.durationMs = durationMs;
    }

    @Nullable
    public String getTasks() {
        return tasks;
    }

    public void setTasks(@NonNull String tasks) {
        this.tasks = tasks;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public void setContent(@NonNull String content) {
        this.content = content;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    @NonNull
    public String getStatus() {
        return status;
    }

    public void setStatus(@NonNull String status) {
        this.status = status;
    }
}
