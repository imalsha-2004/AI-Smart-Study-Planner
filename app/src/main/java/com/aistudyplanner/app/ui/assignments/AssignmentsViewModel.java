package com.aistudyplanner.app.ui.assignments;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aistudyplanner.app.data.local.entity.AssignmentEntity;
import com.aistudyplanner.app.data.repository.AssignmentRepository;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.utils.DateUtils;
import com.aistudyplanner.app.utils.NotificationHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AssignmentsViewModel extends AndroidViewModel {

    private final AssignmentRepository repo;
    private final long userId;
    private final LiveData<List<AssignmentEntity>> allAssignments;
    private final MutableLiveData<List<AssignmentEntity>> filteredAssignments = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> activeFilter = new MutableLiveData<>("All");
    private final MutableLiveData<String> filterLabel = new MutableLiveData<>("All Assignments");
    private final MutableLiveData<Integer> overdueCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> pendingCount = new MutableLiveData<>(0);

    private final MutableLiveData<Integer> calendarYear = new MutableLiveData<>();
    private final MutableLiveData<Integer> calendarMonth = new MutableLiveData<>();
    private final MutableLiveData<List<CalendarDay>> calendarDays = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Long> selectedDate = new MutableLiveData<>(0L);

    private Calendar currentCalendar = Calendar.getInstance();

    public static class CalendarDay {
        public long dateMillis;
        public int day;
        public boolean hasAssignment;
        public boolean isToday;
        public boolean isSelected;
        public boolean isCurrentMonth;
        public CalendarDay(long dateMillis, int day, boolean hasAssignment,
                           boolean isToday, boolean isSelected, boolean isCurrentMonth) {
            this.dateMillis = dateMillis;
            this.day = day;
            this.hasAssignment = hasAssignment;
            this.isToday = isToday;
            this.isSelected = isSelected;
            this.isCurrentMonth = isCurrentMonth;
        }
    }

    public AssignmentsViewModel(Application app) {
        super(app);
        repo = new AssignmentRepository(app);
        userId = new UserRepository(app).getUserId();
        allAssignments = repo.getByUser(userId);

        calendarYear.setValue(currentCalendar.get(Calendar.YEAR));
        calendarMonth.setValue(currentCalendar.get(Calendar.MONTH));

        allAssignments.observeForever(new androidx.lifecycle.Observer<List<AssignmentEntity>>() {
            @Override
            public void onChanged(List<AssignmentEntity> list) {
                if (list == null) list = new ArrayList<>();
                applyFilter(list);
                buildCalendar(list);
                computeCounts(list);
            }
        });

        repo.getOverdue(userId).observeForever(new androidx.lifecycle.Observer<List<AssignmentEntity>>() {
            @Override
            public void onChanged(List<AssignmentEntity> list) {
                overdueCount.setValue(list != null ? list.size() : 0);
            }
        });

        repo.getPendingCount(userId).observeForever(new androidx.lifecycle.Observer<Integer>() {
            @Override
            public void onChanged(Integer count) {
                pendingCount.setValue(count != null ? count : 0);
            }
        });
    }

    public LiveData<List<AssignmentEntity>> getFilteredAssignments() { return filteredAssignments; }
    public LiveData<String> getActiveFilter() { return activeFilter; }
    public LiveData<String> getFilterLabel() { return filterLabel; }
    public LiveData<Integer> getOverdueCount() { return overdueCount; }
    public LiveData<Integer> getPendingCount() { return pendingCount; }
    public LiveData<Integer> getCalendarYear() { return calendarYear; }
    public LiveData<Integer> getCalendarMonth() { return calendarMonth; }
    public LiveData<List<CalendarDay>> getCalendarDays() { return calendarDays; }
    public LiveData<Long> getSelectedDate() { return selectedDate; }

    public void addAssignment(String title, String desc, String subject, long dueDate, int priority) {
        repo.insert(new AssignmentEntity(userId, title, desc,
                subject.isEmpty() ? "General" : subject, dueDate, priority));
    }

    public void updateAssignment(AssignmentEntity entity) {
        entity.setUpdatedAt(System.currentTimeMillis());
        repo.update(entity);
    }

    public void deleteAssignment(AssignmentEntity entity) {
        cancelReminder(entity);
        repo.delete(entity);
    }

    public void markComplete(AssignmentEntity entity) {
        repo.updateStatus(entity.getId(), 2, 100);
        cancelReminder(entity);
    }

    public void markInProgress(AssignmentEntity entity) {
        repo.updateStatus(entity.getId(), 1, entity.getProgress() > 0 ? entity.getProgress() : 25);
    }

    public void markPending(AssignmentEntity entity) {
        repo.updateStatus(entity.getId(), 0, 0);
    }

    public void markSubmitted(AssignmentEntity entity) {
        repo.markSubmitted(entity.getId(), System.currentTimeMillis());
        cancelReminder(entity);
    }

    public void updateProgress(AssignmentEntity entity, int progress) {
        int status = entity.getStatus();
        if (progress >= 100) { progress = 100; status = 2; cancelReminder(entity); }
        else if (progress > 0 && status == 0) status = 1;
        repo.updateStatus(entity.getId(), status, progress);
    }

    public void updateAttachment(long id, String uri, String name) {
        repo.updateAttachment(id, uri, name);
    }

    public void setReminder(long id, long reminderTime, boolean enabled) {
        repo.updateReminder(id, reminderTime, enabled);
    }

    public void setFilter(String filter) {
        activeFilter.setValue(filter);
        filterLabel.setValue(filter.equals("All") ? "All Assignments" : filter);
        List<AssignmentEntity> current = allAssignments.getValue();
        if (current == null) current = new ArrayList<>();
        applyFilter(current);
    }

    public void nextMonth() {
        currentCalendar.add(Calendar.MONTH, 1);
        calendarYear.setValue(currentCalendar.get(Calendar.YEAR));
        calendarMonth.setValue(currentCalendar.get(Calendar.MONTH));
        rebuildCalendar();
    }

    public void prevMonth() {
        currentCalendar.add(Calendar.MONTH, -1);
        calendarYear.setValue(currentCalendar.get(Calendar.YEAR));
        calendarMonth.setValue(currentCalendar.get(Calendar.MONTH));
        rebuildCalendar();
    }

    public void selectDate(long dateMillis) {
        selectedDate.setValue(dateMillis);
        setFilter("All");
        if (dateMillis > 0) {
            List<AssignmentEntity> current = allAssignments.getValue();
            if (current == null) current = new ArrayList<>();
            long start = DateUtils.getDayStart(dateMillis);
            long end = DateUtils.getDayEnd(dateMillis);
            List<AssignmentEntity> filtered = new ArrayList<>();
            for (AssignmentEntity a : current) {
                if (a.getDueDate() >= start && a.getDueDate() <= end) filtered.add(a);
            }
            filteredAssignments.setValue(filtered);
            filterLabel.setValue(DateUtils.formatDate(dateMillis));
        }
        rebuildCalendar();
    }

    private void applyFilter(List<AssignmentEntity> list) {
        String filter = activeFilter.getValue();
        List<AssignmentEntity> result = new ArrayList<>();
        if ("All".equals(filter)) {
            result.addAll(list);
        } else if ("Overdue".equals(filter)) {
            long now = System.currentTimeMillis();
            for (AssignmentEntity a : list) {
                if (a.getDueDate() < now && a.getStatus() < 2) result.add(a);
            }
        } else {
            int statusFilter = "Pending".equals(filter) ? 0 : "In Progress".equals(filter) ? 1 : 2;
            for (AssignmentEntity a : list) {
                if (a.getStatus() == statusFilter) result.add(a);
            }
        }
        result.sort((a, b) -> Long.compare(a.getDueDate(), b.getDueDate()));
        filteredAssignments.setValue(result);
    }

    private void buildCalendar(List<AssignmentEntity> assignments) {
        Calendar cal = (Calendar) currentCalendar.clone();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);

        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        int daysFromPrevMonth = firstDayOfWeek - cal.getFirstDayOfWeek();
        if (daysFromPrevMonth < 0) daysFromPrevMonth += 7;

        Calendar today = Calendar.getInstance();
        long todayStart = DateUtils.getDayStart(today.getTimeInMillis());
        long todayEnd = DateUtils.getDayEnd(today.getTimeInMillis());

        List<CalendarDay> days = new ArrayList<>();

        Calendar prevCal = (Calendar) cal.clone();
        prevCal.add(Calendar.MONTH, -1);
        int prevDaysInMonth = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = daysFromPrevMonth - 1; i >= 0; i--) {
            int day = prevDaysInMonth - i;
            prevCal.set(Calendar.DAY_OF_MONTH, day);
            long millis = prevCal.getTimeInMillis();
            days.add(new CalendarDay(millis, day, false,
                    false, false, false));
        }

        for (int d = 1; d <= daysInMonth; d++) {
            cal.set(Calendar.DAY_OF_MONTH, d);
            long millis = DateUtils.getDayStart(cal.getTimeInMillis());
            long millisEnd = DateUtils.getDayEnd(cal.getTimeInMillis());
            boolean hasAssignment = false;
            for (AssignmentEntity a : assignments) {
                if (a.getDueDate() >= millis && a.getDueDate() <= millisEnd) {
                    hasAssignment = true;
                    break;
                }
            }
            boolean isToday = millis >= todayStart && millis <= todayEnd;
            boolean isSelected = selectedDate.getValue() != null &&
                    millis == DateUtils.getDayStart(selectedDate.getValue());
            days.add(new CalendarDay(millis, d, hasAssignment, isToday, isSelected, true));
        }

        int remaining = 42 - days.size();
        Calendar nextCal = (Calendar) cal.clone();
        nextCal.add(Calendar.MONTH, 1);
        nextCal.set(Calendar.DAY_OF_MONTH, 1);
        for (int d = 1; d <= remaining; d++) {
            nextCal.set(Calendar.DAY_OF_MONTH, d);
            long millis = nextCal.getTimeInMillis();
            days.add(new CalendarDay(millis, d, false, false, false, false));
        }

        calendarDays.setValue(days);
    }

    private void rebuildCalendar() {
        List<AssignmentEntity> list = allAssignments.getValue();
        if (list == null) list = new ArrayList<>();
        buildCalendar(list);
    }

    private void computeCounts(List<AssignmentEntity> list) {
        int pending = 0, overdue = 0;
        long now = System.currentTimeMillis();
        for (AssignmentEntity a : list) {
            if (a.getStatus() == 0) pending++;
            if (a.getDueDate() < now && a.getStatus() < 2) overdue++;
        }
        pendingCount.setValue(pending);
        overdueCount.setValue(overdue);
    }

    public void scheduleReminder(AssignmentEntity entity) {
        if (!entity.isReminderEnabled() || entity.getReminderTime() <= 0) return;
        try {
            NotificationHelper.schedule(
                    getApplication(),
                    entity.getReminderTime(),
                    "Assignment Due: " + entity.getTitle(),
                    entity.getSubject() + " - Due " + DateUtils.formatDate(entity.getDueDate()),
                    (int) (entity.getId() + 1000),
                    NotificationHelper.CH_REMINDER
            );
        } catch (Exception ignored) {}
    }

    private void cancelReminder(AssignmentEntity entity) {
        try {
            NotificationHelper.cancelScheduled(getApplication(), (int) (entity.getId() + 1000));
        } catch (Exception ignored) {}
    }
}
