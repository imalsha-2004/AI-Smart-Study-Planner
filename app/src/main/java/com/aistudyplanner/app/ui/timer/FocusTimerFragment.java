package com.aistudyplanner.app.ui.timer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.ui.adapter.PomodoroSessionAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.slider.Slider;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.concurrent.TimeUnit;

public class FocusTimerFragment extends Fragment {

    private FocusTimerViewModel vm;
    private TextView timerText, timerLabel, totalFocusTime, sessionsDone, streakCount,
            totalAllTimeLabel, totalPomodorosLabel, streakDaysLabel;
    private CircularProgressIndicator timerProgress;
    private MaterialButton startPauseBtn, stopBtn;
    private MaterialButton chipFocus, chipShortBreak, chipLongBreak, chipCustom;
    private RecyclerView sessionRv;
    private PomodoroSessionAdapter adapter;
    private View emptySessions;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup c, Bundle s) {
        return inflater.inflate(R.layout.fragment_focus_timer, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle s) {
        super.onViewCreated(v, s);

        timerText = v.findViewById(R.id.timer_text);
        timerLabel = v.findViewById(R.id.timer_label);
        timerProgress = v.findViewById(R.id.timer_progress);
        totalFocusTime = v.findViewById(R.id.total_focus_time);
        sessionsDone = v.findViewById(R.id.sessions_done);
        streakCount = v.findViewById(R.id.streak_count);
        totalAllTimeLabel = v.findViewById(R.id.total_all_time);
        totalPomodorosLabel = v.findViewById(R.id.total_pomodoros);
        streakDaysLabel = v.findViewById(R.id.streak_days);
        startPauseBtn = v.findViewById(R.id.btn_start_pause);
        stopBtn = v.findViewById(R.id.btn_stop);
        chipFocus = v.findViewById(R.id.chip_focus);
        chipShortBreak = v.findViewById(R.id.chip_short_break);
        chipLongBreak = v.findViewById(R.id.chip_long_break);
        chipCustom = v.findViewById(R.id.chip_custom);
        sessionRv = v.findViewById(R.id.session_rv);
        emptySessions = v.findViewById(R.id.empty_sessions);

        sessionRv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PomodoroSessionAdapter();
        sessionRv.setAdapter(adapter);

        vm = new ViewModelProvider(this).get(FocusTimerViewModel.class);

        vm.getRemainingMillis().observe(getViewLifecycleOwner(), millis -> {
            if (millis == null) return;
            long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
            long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;
            timerText.setText(String.format("%02d:%02d", minutes, seconds));

            long total = getTotalForMode();
            if (total > 0) {
                int progress = (int) ((total - millis) * 100 / total);
                timerProgress.setProgressCompat(progress, true);
            }
        });

        vm.getMode().observe(getViewLifecycleOwner(), mode -> {
            switch (mode) {
                case FOCUS: timerLabel.setText(R.string.focus); break;
                case SHORT_BREAK: timerLabel.setText(R.string.short_break); break;
                case LONG_BREAK: timerLabel.setText(R.string.long_break); break;
                case CUSTOM: timerLabel.setText(R.string.custom); break;
            }
            updateChipSelection(mode);
        });

        vm.getState().observe(getViewLifecycleOwner(), state -> {
            switch (state) {
                case RUNNING:
                    startPauseBtn.setIconResource(R.drawable.ic_pause);
                    break;
                case PAUSED:
                    startPauseBtn.setIconResource(R.drawable.ic_play);
                    break;
                case FINISHED:
                    startPauseBtn.setIconResource(R.drawable.ic_restart);
                    break;
                default:
                    startPauseBtn.setIconResource(R.drawable.ic_play);
                    break;
            }
        });

        vm.getPomodoroCount().observe(getViewLifecycleOwner(), count ->
                streakCount.setText(String.valueOf(count)));

        vm.getSoundTrigger().observe(getViewLifecycleOwner(), trigger -> {
            if ("play".equals(trigger)) {
                showSessionComplete();
            }
        });

        vm.getTodaySessions().observe(getViewLifecycleOwner(), list -> {
            if (adapter != null) adapter.submitList(list);
            emptySessions.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        vm.getTodayFocusMinutes().observe(getViewLifecycleOwner(), mins -> {
            int m = mins != null ? mins : 0;
            totalFocusTime.setText(m + " min");
        });

        vm.getTodayPomodoros().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            sessionsDone.setText(String.valueOf(c));
        });

        vm.getTotalMinutesAllTime().observe(getViewLifecycleOwner(), mins -> {
            int m = mins != null ? mins : 0;
            totalAllTimeLabel.setText(m + " min");
        });

        vm.getTotalPomodorosAllTime().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            totalPomodorosLabel.setText(String.valueOf(c));
        });

        vm.getStreakDays().observe(getViewLifecycleOwner(), days -> {
            int d = days != null ? days : 0;
            streakDaysLabel.setText(d + " " + getString(R.string.days));
        });

        startPauseBtn.setOnClickListener(v1 -> vm.startPause());
        stopBtn.setOnClickListener(v1 -> vm.stop());
        chipFocus.setOnClickListener(v1 -> vm.setMode(FocusTimerViewModel.TimerMode.FOCUS));
        chipShortBreak.setOnClickListener(v1 -> vm.setMode(FocusTimerViewModel.TimerMode.SHORT_BREAK));
        chipLongBreak.setOnClickListener(v1 -> vm.setMode(FocusTimerViewModel.TimerMode.LONG_BREAK));
        chipCustom.setOnClickListener(v1 -> showCustomTimerDialog());
    }

    private long getTotalForMode() {
        FocusTimerViewModel.TimerMode m = vm.getMode().getValue();
        if (m == null) return 25 * 60 * 1000L;
        switch (m) {
            case FOCUS: return 25 * 60 * 1000L;
            case SHORT_BREAK: return 5 * 60 * 1000L;
            case LONG_BREAK: return 15 * 60 * 1000L;
            case CUSTOM: return vm.getRemainingMillis().getValue() != null ?
                    vm.getRemainingMillis().getValue() : 25 * 60 * 1000L;
        }
        return 25 * 60 * 1000L;
    }

    private void updateChipSelection(FocusTimerViewModel.TimerMode mode) {
        chipFocus.setChecked(mode == FocusTimerViewModel.TimerMode.FOCUS);
        chipShortBreak.setChecked(mode == FocusTimerViewModel.TimerMode.SHORT_BREAK);
        chipLongBreak.setChecked(mode == FocusTimerViewModel.TimerMode.LONG_BREAK);
        chipCustom.setChecked(mode == FocusTimerViewModel.TimerMode.CUSTOM);
    }

    private void showCustomTimerDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_custom_timer, null);
        dialog.setContentView(view);

        Slider slider = view.findViewById(R.id.timer_slider);
        TextView valueLabel = view.findViewById(R.id.slider_value);
        MaterialButton applyBtn = view.findViewById(R.id.btn_apply_custom);

        slider.setValue(25);
        valueLabel.setText("25 min");

        slider.addOnChangeListener((sl, val, fromUser) -> {
            int minutes = Math.round(val);
            valueLabel.setText(minutes + " min");
        });

        applyBtn.setOnClickListener(v -> {
            int minutes = Math.round(slider.getValue());
            vm.setCustomMinutes(minutes);
            vm.setMode(FocusTimerViewModel.TimerMode.CUSTOM);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showSessionComplete() {
        if (!isAdded()) return;
        try {
            android.widget.Toast.makeText(getContext(),
                    R.string.session_complete, android.widget.Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {}
        vm.dismissSound();
    }
}
