package com.aistudyplanner.app.ui.summarizer;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aistudyplanner.app.ai.AiNotesSummarizer;
import com.aistudyplanner.app.data.local.entity.NoteEntity;
import com.aistudyplanner.app.data.repository.NoteRepository;
import com.aistudyplanner.app.data.repository.UserRepository;

import java.util.List;

public class AiSummarizerViewModel extends AndroidViewModel {

    private final NoteRepository noteRepo;
    private final long userId;

    private final MutableLiveData<String> inputContent = new MutableLiveData<>("");
    private final MutableLiveData<AiNotesSummarizer.SummarizeResult> result = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<String> savedNoteId = new MutableLiveData<>(null);

    public AiSummarizerViewModel(Application app) {
        super(app);
        noteRepo = new NoteRepository(app);
        userId = new UserRepository(app).getSessionManager().getLocalUserId();
    }

    public LiveData<String> getInputContent() { return inputContent; }
    public LiveData<AiNotesSummarizer.SummarizeResult> getResult() { return result; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getError() { return error; }
    public LiveData<String> getSavedNoteId() { return savedNoteId; }

    public void setInputContent(String content) {
        inputContent.setValue(content);
    }

    public void summarize(String apiKey) {
        String content = inputContent.getValue();
        if (content == null || content.trim().isEmpty()) {
            error.setValue("No content to summarize");
            return;
        }

        isLoading.setValue(true);
        error.setValue(null);
        result.setValue(null);

        AiNotesSummarizer.summarize(apiKey, content, new AiNotesSummarizer.SummarizeCallback() {
            @Override
            public void onResult(AiNotesSummarizer.SummarizeResult r) {
                result.postValue(r);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String msg) {
                error.postValue(msg);
                isLoading.postValue(false);
            }
        });
    }

    public void saveSummary(String title, String subject, AiNotesSummarizer.SummarizeResult r) {
        String content = inputContent.getValue();
        if (content == null) content = "";

        StringBuilder summaryText = new StringBuilder();
        summaryText.append("=== AI SUMMARY ===\n").append(r.summary).append("\n\n");
        summaryText.append("=== BULLET POINTS ===\n");
        for (String b : r.bulletPoints) summaryText.append("- ").append(b).append("\n");
        summaryText.append("\n=== KEY POINTS ===\n");
        for (String k : r.keyPoints) summaryText.append("- ").append(k).append("\n");

        NoteEntity note = new NoteEntity(userId,
                title.isEmpty() ? "AI Summary: " + subject : title,
                content, subject.isEmpty() ? "General" : subject);
        note.setSummary(summaryText.toString());
        long id = noteRepo.insertSync(note);
        savedNoteId.setValue(String.valueOf(id));
    }
}
