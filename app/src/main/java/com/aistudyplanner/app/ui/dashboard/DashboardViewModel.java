package com.aistudyplanner.app.ui.dashboard;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.entity.StudySessionEntity;
import com.aistudyplanner.app.data.repository.AssignmentRepository;
import com.aistudyplanner.app.data.repository.ExamRepository;
import com.aistudyplanner.app.data.repository.StudyRepository;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.utils.DateUtils;

import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final StudyRepository studyRepo;
    private final AssignmentRepository assignmentRepo;
    private final ExamRepository examRepo;
    private final long userId;
    private final long dayStart, dayEnd;

    public DashboardViewModel(Application app) {
        super(app);
        studyRepo = new StudyRepository(app);
        assignmentRepo = new AssignmentRepository(app);
        examRepo = new ExamRepository(app);
        userId = new UserRepository(app).getSessionManager().getLocalUserId();
        dayStart = DateUtils.getDayStart(System.currentTimeMillis());
        dayEnd = DateUtils.getDayEnd(System.currentTimeMillis());
    }

    public LiveData<Integer> getStudyTime() {
        return studyRepo.getTotalMinutesInRange(userId, dayStart, dayEnd);
    }
    public LiveData<Integer> getSessions() {
        return studyRepo.getCountInRange(userId, dayStart, dayEnd);
    }
    public LiveData<Integer> getPendingAssignments() {
        return assignmentRepo.getPendingCount(userId);
    }
    public LiveData<Integer> getUpcomingExams() {
        return examRepo.getUpcomingCount(userId);
    }
    public LiveData<List<StudySessionEntity>> getRecentSessions() {
        return studyRepo.getByUser(userId);
    }
}
