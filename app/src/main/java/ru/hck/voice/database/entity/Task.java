package ru.hck.voice.database.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(
        tableName = "tasks",
        foreignKeys = {
                @ForeignKey(
                        entity = Transcription.class,
                        parentColumns = "id",
                        childColumns = "transcription_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Segment.class,
                        parentColumns = "id",
                        childColumns = "segment_id",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {
                @Index("transcription_id"),
                @Index("segment_id")
        }
)
public class Task {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "transcription_id")
    public long transcriptionId;

    @Nullable
    @ColumnInfo(name = "segment_id")
    public Long segmentId;

    @ColumnInfo(name = "start_ms")
    public long startMs;

    public int speaker;

    @NonNull
    public String text;

    @NonNull
    public String deadline;

    public boolean done;

    public Task(long transcriptionId, @Nullable Long segmentId,
                long startMs, int speaker, @NonNull String text,
                @NonNull String deadline, boolean done) {
        this.transcriptionId = transcriptionId;
        this.segmentId = segmentId;
        this.startMs = startMs;
        this.speaker = speaker;
        this.text = text;
        this.deadline = deadline;
        this.done = done;
    }
}