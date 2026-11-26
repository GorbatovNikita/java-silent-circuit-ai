package ru.hck.voice.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.hck.voice.database.AppDatabase;
import ru.hck.voice.database.dao.SegmentDao;
import ru.hck.voice.database.entity.Segment;

public class SegmentRepository {

    private final SegmentDao segmentDao;

    private final ExecutorService executorService =
            Executors.newSingleThreadExecutor();

    public SegmentRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);

        segmentDao = database.segmentDao();
    }

    public List<Segment> getByTranscription(long transcriptionId) {
        return new ArrayList<Segment>(); //PLACEHOLDER TODO: MAKE GOOD
    }

    public LiveData<Segment> getById(long id) {
        return segmentDao.getById(id);
    }

    // Вызывать только из фонового потока.
    public long insert(Segment segment) {
        return segmentDao.insert(segment);
    }

    // Вызывать только из фонового потока.
    public List<Long> insertAll(List<Segment> segments) {
        return segmentDao.insertAll(segments);
    }

    public void update(Segment segment) {
        executorService.execute(() -> segmentDao.update(segment));
    }

    public void delete(Segment segment) {
        executorService.execute(() -> segmentDao.delete(segment));
    }

    public void deleteByTranscription(long transcriptionId) {
        executorService.execute(() ->
                segmentDao.deleteByTranscription(transcriptionId));
    }

    public void shutdown() {
        executorService.shutdown();
    }
}