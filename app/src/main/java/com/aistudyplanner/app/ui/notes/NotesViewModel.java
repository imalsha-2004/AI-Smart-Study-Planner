package com.aistudyplanner.app.ui.notes;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.entity.NoteEntity;
import com.aistudyplanner.app.data.repository.NoteRepository;
import com.aistudyplanner.app.data.repository.UserRepository;

import java.util.List;

public class NotesViewModel extends AndroidViewModel {

    private final NoteRepository repo;
    private final long userId;
    private final LiveData<List<NoteEntity>> notes;

    public NotesViewModel(Application app) {
        super(app);
        repo = new NoteRepository(app);
        userId = new UserRepository(app).getUserId();
        notes = repo.getByUser(userId);
    }

    public LiveData<List<NoteEntity>> getNotes() { return notes; }

    public void addNote(String title, String content, String subject) {
        repo.insert(new NoteEntity(userId, title, content,
                subject.isEmpty() ? "General" : subject));
    }

    public void addVoiceNote(String text) {
        String title = text.length() > 50 ? text.substring(0, 50) + "..." : text;
        NoteEntity note = new NoteEntity(userId, title, text, "Voice Notes");
        note.setVoiceNote(true);
        repo.insert(note);
    }
}
