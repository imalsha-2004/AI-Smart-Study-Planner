package com.aistudyplanner.app.ui.profile;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aistudyplanner.app.data.repository.StudyRepository;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.util.SessionManager;
import com.aistudyplanner.app.utils.DateUtils;

public class ProfileViewModel extends AndroidViewModel {

    private final UserRepository userRepo;
    private final StudyRepository studyRepo;
    private final SessionManager sessionManager;
    private final long userId;

    private final MutableLiveData<String> userName = new MutableLiveData<>();
    private final MutableLiveData<String> userEmail = new MutableLiveData<>();

    public ProfileViewModel(Application app) {
        super(app);
        userRepo = new UserRepository(app);
        studyRepo = new StudyRepository(app);
        sessionManager = userRepo.getSessionManager();
        userId = sessionManager.getLocalUserId();

        userName.setValue(sessionManager.getUserName());
        userEmail.setValue(sessionManager.getUserEmail());
    }

    public LiveData<String> getUserName() { return userName; }
    public LiveData<String> getUserEmail() { return userEmail; }

    public LiveData<Integer> getTotalHours() {
        return studyRepo.getTotalMinutes(userId);
    }

    public LiveData<Integer> getTotalSessions() {
        long start = DateUtils.getDayStart(System.currentTimeMillis());
        long end = DateUtils.getDayEnd(System.currentTimeMillis());
        return studyRepo.getCountInRange(userId, start, end);
    }

    public void signOut() {
        userRepo.logout();
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }
}
