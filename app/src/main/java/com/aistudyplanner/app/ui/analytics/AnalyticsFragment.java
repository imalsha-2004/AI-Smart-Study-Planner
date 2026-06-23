package com.aistudyplanner.app.ui.analytics;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.local.entity.StudySessionEntity;
import com.aistudyplanner.app.ui.adapter.StudySessionAdapter;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.ArrayList;
import java.util.List;

public class AnalyticsFragment extends Fragment {

    private AnalyticsViewModel vm;
    private TextView totalHours, totalSessions, avgSession, completionPercent, streakValue,
            productivityPercent, focusTodayLabel, pomodorosTodayLabel, focusTotalLabel, pomodorosTotalLabel;
    private CircularProgressIndicator completionCircular, productivityCircular;
    private MaterialButton btnWeek, btnMonth;
    private BarChart barChart;
    private RecyclerView rv;
    private StudySessionAdapter adapter;
    private View emptySessions;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup c, Bundle s) {
        return inflater.inflate(R.layout.fragment_analytics, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle s) {
        super.onViewCreated(v, s);

        totalHours = v.findViewById(R.id.total_hours);
        totalSessions = v.findViewById(R.id.total_sessions);
        avgSession = v.findViewById(R.id.avg_session);
        completionPercent = v.findViewById(R.id.completion_percent);
        streakValue = v.findViewById(R.id.streak_value);
        productivityPercent = v.findViewById(R.id.productivity_percent);
        completionCircular = v.findViewById(R.id.completion_circular);
        productivityCircular = v.findViewById(R.id.productivity_circular);
        focusTodayLabel = v.findViewById(R.id.focus_today);
        pomodorosTodayLabel = v.findViewById(R.id.pomodoros_today);
        focusTotalLabel = v.findViewById(R.id.focus_total);
        pomodorosTotalLabel = v.findViewById(R.id.pomodoros_total);

        btnWeek = v.findViewById(R.id.btn_week);
        btnMonth = v.findViewById(R.id.btn_month);
        barChart = v.findViewById(R.id.study_bar_chart);
        rv = v.findViewById(R.id.analytics_rv);
        emptySessions = v.findViewById(R.id.empty_sessions);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new StudySessionAdapter();
        rv.setAdapter(adapter);

        vm = new ViewModelProvider(this).get(AnalyticsViewModel.class);

        setupBarChart();

        vm.getTotalMinutes().observe(getViewLifecycleOwner(), mins -> {
            int m = mins != null ? mins : 0;
            totalHours.setText(String.format("%dh %dm", m / 60, m % 60));
        });

        vm.getSessionCount().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            totalSessions.setText(String.valueOf(c));
        });

        vm.getAvgSessionMinutes().observe(getViewLifecycleOwner(), mins -> {
            int m = mins != null ? mins : 0;
            avgSession.setText(m + "m");
        });

        vm.getCompletionRate().observe(getViewLifecycleOwner(), pct -> {
            int p = pct != null ? pct : 0;
            completionPercent.setText(p + "%");
            completionCircular.setProgressCompat(p, true);
        });

        vm.getStreakDays().observe(getViewLifecycleOwner(), days -> {
            int d = days != null ? days : 0;
            streakValue.setText(String.valueOf(d));
        });

        vm.getProductivityScore().observe(getViewLifecycleOwner(), score -> {
            int s = score != null ? score : 0;
            productivityPercent.setText(s + "%");
            productivityCircular.setProgressCompat(s, true);
        });

        vm.getFocusMinutesToday().observe(getViewLifecycleOwner(), mins -> {
            int m = mins != null ? mins : 0;
            focusTodayLabel.setText(m + "m");
        });

        vm.getPomodorosToday().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            pomodorosTodayLabel.setText(String.valueOf(c));
        });

        vm.getFocusMinutesAllTime().observe(getViewLifecycleOwner(), mins -> {
            int m = mins != null ? mins : 0;
            int hours = m / 60;
            focusTotalLabel.setText(hours + "h");
        });

        vm.getTotalPomodorosAllTime().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            pomodorosTotalLabel.setText(String.valueOf(c));
        });

        vm.getChartData().observe(getViewLifecycleOwner(), data -> updateBarChart(data));

        vm.getSessions().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            emptySessions.setVisibility(empty ? View.VISIBLE : View.GONE);
            rv.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        vm.getPeriodLabel().observe(getViewLifecycleOwner(), label -> {
            btnWeek.setChecked("This Week".equals(label));
            btnMonth.setChecked("This Month".equals(label));
        });

        btnWeek.setOnClickListener(v1 -> vm.setPeriodWeekly());
        btnMonth.setOnClickListener(v1 -> vm.setPeriodMonthly());
    }

    private void setupBarChart() {
        barChart.setFitBars(true);
        barChart.setDrawGridBackground(false);
        barChart.getDescription().setEnabled(false);
        barChart.setPinchZoom(false);
        barChart.setScaleEnabled(false);
        barChart.setDoubleTapToZoomEnabled(false);
        barChart.setDragEnabled(false);
        barChart.setTouchEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setExtraBottomOffset(8f);
        barChart.setExtraTopOffset(8f);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        xAxis.setTextSize(10f);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, false);

        barChart.getAxisLeft().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
    }

    private void updateBarChart(List<Integer> data) {
        if (data == null || data.isEmpty()) return;

        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            entries.add(new BarEntry(i, data.get(i).floatValue()));
        }

        int primaryColor = ContextCompat.getColor(requireContext(), R.color.accent);
        int secondaryColor = ContextCompat.getColor(requireContext(), R.color.secondary);

        BarDataSet set = new BarDataSet(entries, "");
        set.setColors(primaryColor, secondaryColor, primaryColor, secondaryColor,
                primaryColor, secondaryColor, primaryColor);
        set.setDrawValues(true);
        set.setValueTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        set.setValueTextSize(9f);
        set.setValueTypeface(Typeface.DEFAULT_BOLD);

        int barWidth = isWeekly() ? 0.5f : 0.3f;
        BarData barData = new BarData(set);
        barData.setBarWidth(barWidth);
        barData.setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return value > 0 ? String.valueOf((int) value) : "";
            }
        });

        barChart.setData(barData);

        List<String> labels = vm.getChartLabels().getValue();
        if (labels != null && !labels.isEmpty()) {
            if (labels.size() <= 7) {
                barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
                barChart.getXAxis().setLabelCount(labels.size(), false);
            } else {
                int step = Math.max(1, labels.size() / 7);
                List<String> filtered = new ArrayList<>();
                for (int i = 0; i < labels.size(); i++) {
                    filtered.add(i % step == 0 || i == labels.size() - 1 ? labels.get(i) : "");
                }
                barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(filtered));
                barChart.getXAxis().setLabelCount(7, false);
            }
        }

        barChart.invalidate();
    }

    private boolean isWeekly() {
        String label = vm.getPeriodLabel().getValue();
        return label == null || "This Week".equals(label);
    }
}
