package com.aistudyplanner.app.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.ui.adapter.StudySessionAdapter;

public class DashboardFragment extends Fragment {

    private DashboardViewModel vm;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup c,
                             Bundle s) {
        return inflater.inflate(R.layout.fragment_dashboard, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(this).get(DashboardViewModel.class);

        TextView studyTime = v.findViewById(R.id.study_time);
        TextView sessions = v.findViewById(R.id.sessions);
        TextView pendingAssignments = v.findViewById(R.id.pending_assignments);
        TextView upcomingExams = v.findViewById(R.id.upcoming_exams);
        RecyclerView rv = v.findViewById(R.id.recent_sessions);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        StudySessionAdapter adapter = new StudySessionAdapter();
        rv.setAdapter(adapter);

        vm.getStudyTime().observe(getViewLifecycleOwner(), t -> {
            studyTime.setText(t + " min");
            studyTime.animate().alpha(1f).setDuration(300).start();
        });
        vm.getSessions().observe(getViewLifecycleOwner(), c -> {
            sessions.setText(String.valueOf(c));
            sessions.animate().alpha(1f).setDuration(300).start();
        });
        vm.getPendingAssignments().observe(getViewLifecycleOwner(), c -> {
            pendingAssignments.setText(String.valueOf(c));
            pendingAssignments.animate().alpha(1f).setDuration(300).start();
        });
        vm.getUpcomingExams().observe(getViewLifecycleOwner(), c -> {
            upcomingExams.setText(String.valueOf(c));
            upcomingExams.animate().alpha(1f).setDuration(300).start();
        });
        vm.getRecentSessions().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            rv.animate().alpha(1f).setDuration(400).setStartDelay(600).start();
        });

        animateEntrance(v);
    }

    private void animateEntrance(View root) {
        View[] cards = {
                root.findViewById(R.id.card_study_time),
                root.findViewById(R.id.card_sessions),
                root.findViewById(R.id.card_tasks),
                root.findViewById(R.id.card_exams)
        };

        View[] quickActions = {
                root.findViewById(R.id.quick_timer),
                root.findViewById(R.id.quick_notes),
                root.findViewById(R.id.quick_analytics)
        };

        for (int i = 0; i < cards.length; i++) {
            cards[i].setAlpha(0f);
            cards[i].setTranslationY(30f);
            cards[i].animate()
                    .alpha(1f).translationY(0f)
                    .setDuration(400).setStartDelay(100 + i * 80)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }

        for (int i = 0; i < quickActions.length; i++) {
            quickActions[i].setAlpha(0f);
            quickActions[i].setTranslationY(20f);
            quickActions[i].animate()
                    .alpha(1f).translationY(0f)
                    .setDuration(350).setStartDelay(450 + i * 60)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }
    }
}
