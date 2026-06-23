package com.aistudyplanner.app.ui.reminder;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.entity.ReminderEntity;
import com.aistudyplanner.app.data.local.entity.ReminderHistoryEntity;
import com.aistudyplanner.app.data.repository.ReminderRepository;
import com.aistudyplanner.app.data.repository.UserRepository;

import java.util.List;

public class ReminderViewModel extends AndroidViewModel {

    private final ReminderRepository repo;
    private final long userId;

    public ReminderViewModel(Application app) {
        super(app);
        repo = new ReminderRepository(app);
        userId = new UserRepository(app).getUserId();
    }

    public LiveData<List<ReminderEntity>> getAllReminders() { return repo.getByUser(userId); }
    public LiveData<List<ReminderEntity>> getActiveReminders() { return repo.getActive(userId); }
    public LiveData<List<ReminderEntity>> getRepeatingReminders() { return repo.getRepeating(userId); }
    public LiveData<List<ReminderEntity>> getByCategory(int cat) { return repo.getByCategory(userId, cat); }
    public LiveData<List<ReminderHistoryEntity>> getHistory() { return repo.getHistory(userId); }

    public void addReminder(String title, String message, long remindAt,
                            int repeatType, int repeatDaysOfWeek, int category) {
        ReminderEntity r = new ReminderEntity(userId, title, message, remindAt);
        r.setRepeatType(repeatType);
        r.setRepeatDaysOfWeek(repeatDaysOfWeek);
        r.setCategory(category);
        repo.insert(r);
    }

    public void updateReminder(long id, String title, String message, long remindAt,
                               int repeatType, int repeatDaysOfWeek, int category) {
        ReminderEntity existing = repo.getByIdSync(id);
        if (existing != null) {
            existing.setTitle(title);
            existing.setMessage(message);
            existing.setReminderTime(remindAt);
            existing.setRepeatType(repeatType);
            existing.setRepeatDaysOfWeek(repeatDaysOfWeek);
            existing.setCategory(category);
            repo.update(existing);
        }
    }

    public void toggleActive(ReminderEntity r) {
        repo.toggleActive(r, !r.isActive());
    }

    public void deleteReminder(ReminderEntity r) {
        repo.delete(r);
    }

    public void snoozeReminder(ReminderEntity r, long until) {
        repo.snooze(r, until);
    }

    public void addHistoryEntry(long reminderId, String title, String message, int status) {
        repo.addHistory(new ReminderHistoryEntity(
                reminderId, userId, title, message,
                System.currentTimeMillis(), status
        ));
    }
}
