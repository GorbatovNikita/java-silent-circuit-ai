package ru.hck.voice.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import ru.hck.voice.database.entity.Segment;
import ru.hck.voice.repository.SegmentRepository;

public class SegmentsViewModel extends AndroidViewModel {

    private final SegmentRepository repository;

    public SegmentsViewModel(@NonNull Application application) {
        super(application);

        repository = new SegmentRepository(application);
    }

    public LiveData<List<Segment>> getByTranscription(long transcriptionId) {
        return repository.getByTranscription(transcriptionId);
    }

    public LiveData<Segment> getById(long id) {
        return repository.getById(id);
    }

    public long insert(Segment segment) {
        return repository.insert(segment);
    }

    public List<Long> insertAll(List<Segment> segments) {
        return repository.insertAll(segments);
    }

    public void update(Segment segment) {
        repository.update(segment);
    }

    public void delete(Segment segment) {
        repository.delete(segment);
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