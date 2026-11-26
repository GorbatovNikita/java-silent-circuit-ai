package ru.hck.voice.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "segments",
        foreignKeys = @ForeignKey(
                entity = Transcription.class,
                parentColumns = "id",
                childColumns = "transcription_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("transcription_id")}
)
public class Segment {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "transcription_id")
    public long transcriptionId;

    @ColumnInfo(name = "start_ms")
    public long startMs;

    @ColumnInfo(name = "end_ms")
    public long endMs;

    public int speaker;

    @NonNull
    public String text;

    public Segment(long transcriptionId, long startMs,
                   long endMs, int speaker, @NonNull String text) {
        this.transcriptionId = transcriptionId;
        this.startMs = startMs;
        this.endMs = endMs;
        this.speaker = speaker;
        this.text = text;
    }
}