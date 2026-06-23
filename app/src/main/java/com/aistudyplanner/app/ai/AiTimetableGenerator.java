package com.aistudyplanner.app.ai;

import com.aistudyplanner.app.data.local.entity.SubjectEntity;
import com.aistudyplanner.app.data.local.entity.TimetableEntryEntity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AiTimetableGenerator {

    public static List<TimetableEntryEntity> generateWeekly(long userId, List<SubjectEntity> subjects,
                                                             int dailyHours, int startHour) {
        List<TimetableEntryEntity> result = new ArrayList<>();
        if (subjects == null || subjects.isEmpty()) return result;

        Collections.sort(subjects, (a, b) -> {
            int p = Integer.compare(b.getPriority(), a.getPriority());
            if (p != 0) return p;
            int d = Integer.compare(a.getDifficulty(), b.getDifficulty());
            if (d != 0) return d;
            if (a.getExamDate() != null && b.getExamDate() != null)
                return Long.compare(a.getExamDate(), b.getExamDate());
            return a.getExamDate() != null ? -1 : (b.getExamDate() != null ? 1 : 0);
        });

        float totalTarget = 0;
        for (SubjectEntity s : subjects) totalTarget += s.getTargetHoursPerWeek();

        int sessionLength = 50;
        int breakLength = 10;
        int availableMinutes = dailyHours * 60;
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());

        for (int day = 0; day < 7; day++) {
            cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek() + day);
            long dayStart = getDayStart(cal.getTimeInMillis());
            int dayMinutes = availableMinutes;
            int currentMinute = startHour * 60;

            for (SubjectEntity subject : subjects) {
                float ratio = totalTarget > 0 ? subject.getTargetHoursPerWeek() / totalTarget : 1f / subjects.size();
                int allocated = Math.round(dayMinutes * ratio);
                allocated = Math.max(sessionLength, Math.min(allocated, dayMinutes));

                while (allocated >= sessionLength && currentMinute + sessionLength + breakLength <= (startHour + dailyHours) * 60) {
                    int sessionMinutes = Math.min(sessionLength, allocated);
                    long startTime = dayStart + currentMinute * 60000L;
                    long endTime = startTime + sessionMinutes * 60000L;

                    result.add(new TimetableEntryEntity(
                            userId, subject.getName(), dayStart,
                            startTime, endTime, sessionMinutes,
                            subject.getPriority(), true, subject.getColor()
                    ));

                    currentMinute += sessionMinutes + breakLength;
                    allocated -= sessionMinutes;
                }
            }
        }

        return result;
    }

    public static String summarizeNotes(String content) {
        if (content == null || content.isEmpty()) return "";
        String[] sentences = content.split("[.!?]");
        if (sentences.length <= 3) return content;

        StringBuilder summary = new StringBuilder();
        summary.append(sentences[0].trim()).append(". ");
        summary.append(sentences[sentences.length / 2].trim()).append(". ");
        summary.append(sentences[sentences.length - 1].trim()).append(".");
        return summary.toString();
    }

    private static long getDayStart(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
