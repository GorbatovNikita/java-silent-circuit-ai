package ru.hck.voice.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import ru.hck.voice.database.entity.Task;
import ru.hck.voice.repository.TaskRepository;

public class TasksViewModel extends AndroidViewModel {

    private final TaskRepository repository;
    private final LiveData<List<Task>> allTasks;

    public TasksViewModel(@NonNull Application application) {
        super(application);

        repository = new TaskRepository(application);
        allTasks = repository.getAllTasks();
    }

    public LiveData<List<Task>> getAllTasks() {
        return allTasks;
    }

    public LiveData<List<Task>> getTasksByTranscription(long transcriptionId) {
        return repository.getTasksByTranscription(transcriptionId);
    }

    public LiveData<Task> getTaskById(long id) {
        return repository.getTaskById(id);
    }

    public long insert(Task task) {
        return repository.insert(task);
    }

    public List<Long> insertAll(List<Task> tasks) {
        return repository.insertAll(tasks);
    }

    public void update(Task task) {
        repository.update(task);
    }

    public void delete(Task task) {
        repository.delete(task);
    }

    public void setDone(long taskId, boolean done) {
        repository.setDone(taskId, done);
    }

    public void deleteByTranscription(long transcriptionId) {
        repository.deleteByTranscription(transcriptionId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.shutdown();
    }
}