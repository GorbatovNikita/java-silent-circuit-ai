package ru.hck.voice.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

import ru.hck.voice.database.entity.Segment;

@Dao
public interface SegmentDao {

    @Query("SELECT * FROM segments WHERE transcription_id = :transcriptionId ORDER BY start_ms")
    LiveData<List<Segment>> getByTranscription(long transcriptionId);

    @Query("SELECT * FROM segments WHERE id = :id LIMIT 1")
    LiveData<Segment> getById(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Segment segment);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<Segment> segments);

    @Update
    void update(Segment segment);

    @Delete
    void delete(Segment segment);

    @Query("DELETE FROM segments WHERE transcription_id = :transcriptionId")
    void deleteByTranscription(long transcriptionId);
}