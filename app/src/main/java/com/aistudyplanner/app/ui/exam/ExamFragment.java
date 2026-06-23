package com.aistudyplanner.app.ui.exam;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.local.entity.ExamEntity;
import com.aistudyplanner.app.ui.adapter.ExamAdapter;
import com.aistudyplanner.app.utils.DateUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class ExamFragment extends Fragment {

    private ExamViewModel vm;
    private RecyclerView rv;
    private TextView emptyText, countText, urgentTitle, urgentDays;
    private View urgentContainer;
    private ExamAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup c, Bundle s) {
        return inflater.inflate(R.layout.fragment_exam, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle s) {
        super.onViewCreated(v, s);

        rv = v.findViewById(R.id.exam_rv);
        emptyText = v.findViewById(R.id.empty_text);
        countText = v.findViewById(R.id.count_text);
        urgentContainer = v.findViewById(R.id.urgent_banner);
        urgentTitle = v.findViewById(R.id.urgent_title);
        urgentDays = v.findViewById(R.id.urgent_days);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ExamAdapter();
        rv.setAdapter(adapter);

        vm = new ViewModelProvider(this).get(ExamViewModel.class);

        vm.getExams().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
            rv.setVisibility(empty ? View.GONE : View.VISIBLE);
            countText.setText((list != null ? list.size() : 0) + " exams");
        });

        vm.getNearestUrgent().observe(getViewLifecycleOwner(), exam -> {
            if (exam != null) {
                urgentContainer.setVisibility(View.VISIBLE);
                urgentTitle.setText(exam.getTitle() + " - " + exam.getSubject());
                long days = DateUtils.getDaysUntil(exam.getExamDate());
                urgentDays.setText(days + " days left!");
            } else {
                urgentContainer.setVisibility(View.GONE);
            }
        });

        adapter.setOnExamActionListener(new ExamAdapter.OnExamActionListener() {
            @Override
            public void onEdit(ExamEntity exam) {
                showDialog(exam);
            }

            @Override
            public void onDelete(ExamEntity exam) {
                vm.deleteExam(exam);
            }

            @Override
            public void onCalendar(ExamEntity exam) {
                vm.addToCalendar(requireContext(), exam);
            }
        });

        v.findViewById(R.id.add_btn).setOnClickListener(v1 -> showDialog(null));
    }

    private void showDialog(ExamEntity existing) {
        BottomSheetDialog d = new BottomSheetDialog(requireContext());
        View sheet = getLayoutInflater().inflate(R.layout.dialog_exam, null);
        d.setContentView(sheet);

        TextInputEditText title = sheet.findViewById(R.id.exam_title_input);
        TextInputEditText subject = sheet.findViewById(R.id.exam_subject_input);
        TextInputEditText duration = sheet.findViewById(R.id.exam_duration_input);
        Button dateBtn = sheet.findViewById(R.id.date_btn);
        Button saveBtn = sheet.findViewById(R.id.save_btn);
        ChipGroup priorityGroup = sheet.findViewById(R.id.priority_group);
        ChipGroup reminderGroup = sheet.findViewById(R.id.reminder_group);

        final long[] date = {existing != null ? existing.getExamDate() : System.currentTimeMillis() + 86400000L};
        final int[] priority = {existing != null ? existing.getPriority() : 2};
        final int[] reminderBefore = {existing != null ? existing.getReminderBeforeMinutes() : 1440};

        if (existing != null) {
            title.setText(existing.getTitle());
            subject.setText(existing.getSubject());
            duration.setText(String.valueOf(existing.getDurationMinutes()));
            dateBtn.setText(new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(existing.getExamDate()));

            if (priorityGroup.getChildCount() > existing.getPriority() - 1) {
                ((Chip) priorityGroup.getChildAt(existing.getPriority() - 1)).setChecked(true);
            }
            if (reminderGroup.getChildCount() > 0) {
                int remIndex = getReminderIndex(existing.getReminderBeforeMinutes());
                if (remIndex >= 0 && remIndex < reminderGroup.getChildCount()) {
                    ((Chip) reminderGroup.getChildAt(remIndex)).setChecked(true);
                }
            }
        }

        dateBtn.setOnClickListener(v -> {
            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                    .setSelection(date[0]).build();
            picker.addOnPositiveButtonClickListener(sel -> {
                date[0] = sel;
                dateBtn.setText(new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(sel));
            });
            picker.show(getParentFragmentManager(), "date");
        });

        priorityGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int id = checkedIds.get(0);
                if (id == R.id.priority_high) priority[0] = 3;
                else if (id == R.id.priority_medium) priority[0] = 2;
                else priority[0] = 1;
            }
        });

        reminderGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int id = checkedIds.get(0);
                if (id == R.id.reminder_1h) reminderBefore[0] = 60;
                else if (id == R.id.reminder_3h) reminderBefore[0] = 180;
                else if (id == R.id.reminder_1d) reminderBefore[0] = 1440;
                else if (id == R.id.reminder_3d) reminderBefore[0] = 4320;
                else if (id == R.id.reminder_1w) reminderBefore[0] = 10080;
            }
        });

        saveBtn.setOnClickListener(v -> {
            String t = title.getText().toString().trim();
            String subj = subject.getText().toString().trim();
            String durStr = duration.getText().toString().trim();
            if (t.isEmpty() || subj.isEmpty() || durStr.isEmpty()) return;
            int dur = Integer.parseInt(durStr);
            String color = getColorForPriority(priority[0]);

            if (existing != null) {
                vm.updateExam(existing.getId(), t, subj, date[0], dur,
                        priority[0], reminderBefore[0], color);
            } else {
                vm.addExam(t, subj, date[0], dur, priority[0], reminderBefore[0], color);
            }
            d.dismiss();
        });
        d.show();
    }

    private int getReminderIndex(int minutes) {
        if (minutes <= 60) return 0;
        if (minutes <= 180) return 1;
        if (minutes <= 1440) return 2;
        if (minutes <= 4320) return 3;
        return 4;
    }

    private String getColorForPriority(int priority) {
        switch (priority) {
            case 3: return "#FFE53935";
            case 2: return "#FFFB8C00";
            default: return "#FF43A047";
        }
    }
}
