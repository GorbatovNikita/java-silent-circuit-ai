package ru.hck.voice.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

import ru.hck.voice.database.entity.Task;

@Dao
public interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY start_ms")
    LiveData<List<Task>> getAllTasks();

    @Query("SELECT * FROM tasks WHERE transcription_id = :transcriptionId ORDER BY start_ms")
    LiveData<List<Task>> getTasksByTranscription(long transcriptionId);

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    LiveData<Task> getTaskById(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Task task);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<Task> tasks);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("UPDATE tasks SET done = :done WHERE id = :taskId")
    void setDone(long taskId, boolean done);

    @Query("DELETE FROM tasks WHERE transcription_id = :transcriptionId")
    void deleteByTranscription(long transcriptionId);
}