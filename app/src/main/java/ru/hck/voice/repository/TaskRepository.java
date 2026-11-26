package ru.hck.voice.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.hck.voice.database.AppDatabase;
import ru.hck.voice.database.dao.TaskDao;
import ru.hck.voice.database.entity.Segment;
import ru.hck.voice.database.entity.Task;

public class TaskRepository {

    private final TaskDao taskDao;
    private final LiveData<List<Task>> allTasks;

    private final ExecutorService executorService =
            Executors.newSingleThreadExecutor();

    public TaskRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);

        taskDao = database.taskDao();
        allTasks = taskDao.getAllTasks();
    }

    public LiveData<List<Task>> getAllTasks() {
        return allTasks;
    }

    public List<Task> getTasksByTranscription(long transcriptionId) {
        return new ArrayList<Task>();
    }

    public LiveData<Task> getTaskById(long id) {
        return taskDao.getTaskById(id);
    }

    // Вызывать только из фонового потока.
    public long insert(Task task) {
        return taskDao.insert(task);
    }

    // Вызывать только из фонового потока.
    public List<Long> insertAll(List<Task> tasks) {
        return taskDao.insertAll(tasks);
    }

    public void update(Task task) {
        executorService.execute(() -> taskDao.update(task));
    }

    public void delete(Task task) {
        executorService.execute(() -> taskDao.delete(task));
    }

    public void setDone(long taskId, boolean done) {
        executorService.execute(() -> taskDao.setDone(taskId, done));
    }

    public void deleteByTranscription(long transcriptionId) {
        executorService.execute(() ->
                taskDao.deleteByTranscription(transcriptionId));
    }

    public void shutdown() {
        executorService.shutdown();
    }
}