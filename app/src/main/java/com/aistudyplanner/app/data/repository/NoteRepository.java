package com.aistudyplanner.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.AppDatabase;
import com.aistudyplanner.app.data.local.dao.NoteDao;
import com.aistudyplanner.app.data.local.entity.NoteEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NoteRepository {

    private final NoteDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public NoteRepository(Context context) {
        this.dao = AppDatabase.getInstance(context).noteDao();
    }

    public void insert(NoteEntity n) { executor.execute(() -> dao.insert(n)); }
    public long insertSync(NoteEntity n) { return dao.insert(n); }
    public void update(NoteEntity n) { executor.execute(() -> dao.update(n)); }
    public void delete(NoteEntity n) { executor.execute(() -> dao.delete(n)); }
    public LiveData<List<NoteEntity>> getByUser(long userId) { return dao.getByUser(userId); }
    public LiveData<List<NoteEntity>> search(long userId, String q) { return dao.search(userId, q); }
    public LiveData<Integer> getCount(long userId) { return dao.getCount(userId); }
}
