package com.aistudyplanner.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.ui.auth.LoginActivity;
import com.aistudyplanner.app.ui.reminder.ReminderActivity;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    private ProfileViewModel vm;
    private TextView userName, userEmail, totalHours, totalSessions, streakDays;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup c, Bundle s) {
        return inflater.inflate(R.layout.fragment_profile, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle s) {
        super.onViewCreated(v, s);

        userName = v.findViewById(R.id.user_name);
        userEmail = v.findViewById(R.id.user_email);
        totalHours = v.findViewById(R.id.total_hours);
        totalSessions = v.findViewById(R.id.total_sessions);
        streakDays = v.findViewById(R.id.streak_days);
        MaterialButton signOutBtn = v.findViewById(R.id.sign_out_btn);

        View menuAssignments = v.findViewById(R.id.menu_assignments);
        View menuExams = v.findViewById(R.id.menu_exams);
        View menuReminders = v.findViewById(R.id.menu_reminders);
        View menuAnalytics = v.findViewById(R.id.menu_analytics);
        View menuSettings = v.findViewById(R.id.menu_settings);
        View menuExport = v.findViewById(R.id.menu_export);

        vm = new ViewModelProvider(this).get(ProfileViewModel.class);

        vm.getUserName().observe(getViewLifecycleOwner(), name ->
                userName.setText(name != null ? name : "Student"));
        vm.getUserEmail().observe(getViewLifecycleOwner(), email ->
                userEmail.setText(email != null ? email : "student@email.com"));

        vm.getTotalHours().observe(getViewLifecycleOwner(), mins -> {
            int m = mins != null ? mins : 0;
            totalHours.setText(String.valueOf(m / 60));
        });

        vm.getTotalSessions().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            totalSessions.setText(String.valueOf(c));
        });

        signOutBtn.setOnClickListener(v1 -> {
            vm.signOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            if (getActivity() != null) getActivity().finishAffinity();
        });

        menuAssignments.setOnClickListener(v1 ->
                Toast.makeText(getContext(), "Switch to Assignments tab", Toast.LENGTH_SHORT).show());

        menuExams.setOnClickListener(v1 ->
                Toast.makeText(getContext(), "Switch to Exams tab", Toast.LENGTH_SHORT).show());

        menuReminders.setOnClickListener(v1 -> {
            if (getActivity() != null) {
                startActivity(new Intent(getActivity(), ReminderActivity.class));
            }
        });

        menuAnalytics.setOnClickListener(v1 ->
                Toast.makeText(getContext(), "Analytics coming soon", Toast.LENGTH_SHORT).show());

        menuSettings.setOnClickListener(v1 -> {
            int current = AppCompatDelegate.getDefaultNightMode();
            if (current == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                Toast.makeText(getContext(), "Light mode enabled", Toast.LENGTH_SHORT).show();
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                Toast.makeText(getContext(), "Dark mode enabled", Toast.LENGTH_SHORT).show();
            }
        });

        menuExport.setOnClickListener(v1 ->
                Toast.makeText(getContext(), "Export data to PDF", Toast.LENGTH_SHORT).show());
    }
}
