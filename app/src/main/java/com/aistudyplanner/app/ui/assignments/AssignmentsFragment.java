package com.aistudyplanner.app.ui.assignments;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.local.entity.AssignmentEntity;
import com.aistudyplanner.app.ui.adapter.AssignmentAdapter;
import com.aistudyplanner.app.ui.assignments.AssignmentsViewModel.CalendarDay;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.slider.Slider;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AssignmentsFragment extends Fragment {

    private AssignmentsViewModel vm;
    private RecyclerView rv;
    private TextView emptyText, countText, headerTitle;
    private MaterialButton filterAll, filterPending, filterInProgress, filterCompleted, filterOverdue;
    private MaterialButton addBtn, toggleViewBtn, prevMonthBtn, nextMonthBtn;
    private TextView monthYearText;
    private LinearLayout calendarGrid;
    private View calendarSection;
    private boolean showingCalendar = false;

    private ActivityResultLauncher<String> filePicker;
    private Uri pendingAttachmentUri;
    private String pendingAttachmentName;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup c, Bundle s) {
        return inflater.inflate(R.layout.fragment_assignments, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle s) {
        super.onViewCreated(v, s);

        rv = v.findViewById(R.id.assignment_rv);
        emptyText = v.findViewById(R.id.empty_text);
        countText = v.findViewById(R.id.count_text);
        headerTitle = v.findViewById(R.id.header_title);
        filterAll = v.findViewById(R.id.filter_all);
        filterPending = v.findViewById(R.id.filter_pending);
        filterInProgress = v.findViewById(R.id.filter_in_progress);
        filterCompleted = v.findViewById(R.id.filter_completed);
        filterOverdue = v.findViewById(R.id.filter_overdue);
        addBtn = v.findViewById(R.id.add_btn);
        toggleViewBtn = v.findViewById(R.id.toggle_view_btn);
        calendarSection = v.findViewById(R.id.calendar_section);
        calendarGrid = v.findViewById(R.id.calendar_grid);
        prevMonthBtn = v.findViewById(R.id.prev_month);
        nextMonthBtn = v.findViewById(R.id.next_month);
        monthYearText = v.findViewById(R.id.month_year);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        AssignmentAdapter adapter = new AssignmentAdapter(new AssignmentAdapter.Callbacks() {
            @Override public void onEdit(AssignmentEntity a) { showEditDialog(a); }
            @Override public void onDelete(AssignmentEntity a) { vm.deleteAssignment(a); showToast("Assignment deleted"); }
            @Override public void onComplete(AssignmentEntity a) { vm.markComplete(a); showToast("Marked complete!"); }
            @Override public void onProgressUpdate(AssignmentEntity a, int progress) { vm.updateProgress(a, progress); }
        });
        rv.setAdapter(adapter);

        filePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                pendingAttachmentUri = uri;
                pendingAttachmentName = getFileName(uri);
            }
        });

        vm = new ViewModelProvider(this).get(AssignmentsViewModel.class);

        vm.getFilteredAssignments().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
            rv.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        vm.getActiveFilter().observe(getViewLifecycleOwner(), filter ->
                updateFilterChips(filter));

        vm.getPendingCount().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            countText.setText(c + " pending · " + (vm.getOverdueCount().getValue() != null ? vm.getOverdueCount().getValue() : 0) + " overdue");
        });

        vm.getOverdueCount().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            int pending = vm.getPendingCount().getValue() != null ? vm.getPendingCount().getValue() : 0;
            countText.setText(pending + " pending · " + c + " overdue");
        });

        vm.getCalendarYear().observe(getViewLifecycleOwner(), year -> updateMonthYear());
        vm.getCalendarMonth().observe(getViewLifecycleOwner(), month -> updateMonthYear());
        vm.getCalendarDays().observe(getViewLifecycleOwner(), days -> renderCalendar(days));

        filterAll.setOnClickListener(v1 -> vm.setFilter("All"));
        filterPending.setOnClickListener(v1 -> vm.setFilter("Pending"));
        filterInProgress.setOnClickListener(v1 -> vm.setFilter("In Progress"));
        filterCompleted.setOnClickListener(v1 -> vm.setFilter("Completed"));
        filterOverdue.setOnClickListener(v1 -> vm.setFilter("Overdue"));
        addBtn.setOnClickListener(v1 -> showAddDialog());
        toggleViewBtn.setOnClickListener(v1 -> toggleCalendar());
        prevMonthBtn.setOnClickListener(v1 -> vm.prevMonth());
        nextMonthBtn.setOnClickListener(v1 -> vm.nextMonth());
    }

    private void showAddDialog() {
        showAssignmentDialog(null);
    }

    private void showEditDialog(AssignmentEntity entity) {
        showAssignmentDialog(entity);
    }

    private void showAssignmentDialog(AssignmentEntity existing) {
        BottomSheetDialog d = new BottomSheetDialog(requireContext());
        View sheet = getLayoutInflater().inflate(R.layout.dialog_assignment, null);
        d.setContentView(sheet);

        TextInputEditText titleInput = sheet.findViewById(R.id.assignment_title_input);
        TextInputEditText descInput = sheet.findViewById(R.id.assignment_desc_input);
        TextInputEditText subjectInput = sheet.findViewById(R.id.assignment_subject_input);
        MaterialButton dateBtn = sheet.findViewById(R.id.date_btn);
        Slider prioritySlider = sheet.findViewById(R.id.priority_slider);
        MaterialButton attachBtn = sheet.findViewById(R.id.attach_btn);
        TextView attachName = sheet.findViewById(R.id.attachment_name);
        SwitchMaterial reminderSwitch = sheet.findViewById(R.id.reminder_switch);
        MaterialButton reminderTimeBtn = sheet.findViewById(R.id.reminder_time_btn);
        MaterialButton saveBtn = sheet.findViewById(R.id.save_btn);
        TextView dialogTitle = sheet.findViewById(R.id.dialog_title);

        boolean isEdit = existing != null;
        dialogTitle.setText(isEdit ? R.string.edit_assignment : R.string.add_assignment);

        final long[] date = {isEdit ? existing.getDueDate() : System.currentTimeMillis() + 7 * 86400000L};
        final long[] reminderTime = {isEdit ? existing.getReminderTime() : 0};
        final boolean[] reminderEnabled = {isEdit && existing.isReminderEnabled()};

        pendingAttachmentUri = null;
        pendingAttachmentName = null;

        String initialUri = isEdit ? existing.getAttachmentUri() : null;
        String initialName = isEdit ? existing.getAttachmentName() : null;

        if (isEdit) {
            titleInput.setText(existing.getTitle());
            descInput.setText(existing.getDescription());
            subjectInput.setText(existing.getSubject());
            prioritySlider.setValue(existing.getPriority());
            reminderSwitch.setChecked(existing.isReminderEnabled());
            if (initialName != null) {
                attachName.setVisibility(View.VISIBLE);
                attachName.setText(initialName);
            }
        }

        dateBtn.setText(new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date[0]));
        if (reminderTime[0] > 0) {
            reminderTimeBtn.setText(new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(reminderTime[0]));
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

        attachBtn.setOnClickListener(v -> {
            pendingAttachmentUri = null;
            pendingAttachmentName = null;
            filePicker.launch("*/*");
        });

        reminderSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> reminderEnabled[0] = isChecked);

        reminderTimeBtn.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(reminderTime[0] > 0 ? reminderTime[0] : date[0]);
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setSelection(cal.getTimeInMillis()).build();
            datePicker.addOnPositiveButtonClickListener(sel -> {
                cal.setTimeInMillis(sel);
                MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                        .setTimeFormat(TimeFormat.CLOCK_12H)
                        .setHour(cal.get(Calendar.HOUR_OF_DAY))
                        .setMinute(cal.get(Calendar.MINUTE))
                        .build();
                timePicker.addOnPositiveButtonClickListener(t -> {
                    cal.set(Calendar.HOUR_OF_DAY, timePicker.getHour());
                    cal.set(Calendar.MINUTE, timePicker.getMinute());
                    cal.set(Calendar.SECOND, 0);
                    reminderTime[0] = cal.getTimeInMillis();
                    reminderTimeBtn.setText(new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(reminderTime[0]));
                    reminderSwitch.setChecked(true);
                });
                timePicker.show(getParentFragmentManager(), "reminder_time");
            });
            datePicker.show(getParentFragmentManager(), "reminder_date");
        });

        saveBtn.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            if (title.isEmpty()) {
                showToast("Title required");
                return;
            }
            String desc = descInput.getText().toString().trim();
            String subject = subjectInput.getText().toString().trim();
            int priority = Math.round(prioritySlider.getValue());

            String finalUri = initialUri;
            String finalName = initialName;
            if (finalUri == null && pendingAttachmentUri != null) {
                finalUri = pendingAttachmentUri.toString();
                finalName = pendingAttachmentName;
            }

            if (isEdit) {
                existing.setTitle(title);
                existing.setDescription(desc);
                existing.setSubject(subject.isEmpty() ? "General" : subject);
                existing.setDueDate(date[0]);
                existing.setPriority(priority);
                existing.setAttachmentUri(finalUri);
                existing.setAttachmentName(finalName);
                existing.setReminderTime(reminderTime[0]);
                existing.setReminderEnabled(reminderEnabled[0]);
                existing.setUpdatedAt(System.currentTimeMillis());
                vm.updateAssignment(existing);
                if (reminderEnabled[0]) vm.scheduleReminder(existing);
                showToast("Assignment updated");
            } else {
                AssignmentEntity[] ref = new AssignmentEntity[1];
                vm.getFilteredAssignments().observe(getViewLifecycleOwner(), list -> {
                    if (list != null && !list.isEmpty() && ref[0] == null) {
                        AssignmentEntity last = list.get(list.size() - 1);
                        if (title.equals(last.getTitle())) {
                            ref[0] = last;
                            if (finalUri != null) {
                                vm.updateAttachment(last.getId(), finalUri, finalName);
                            }
                            if (reminderEnabled[0]) {
                                vm.setReminder(last.getId(), reminderTime[0], true);
                                last.setReminderTime(reminderTime[0]);
                                last.setReminderEnabled(true);
                                vm.scheduleReminder(last);
                            }
                        }
                    }
                });
                vm.addAssignment(title, desc, subject, date[0], priority);
                showToast("Assignment added");
            }
            d.dismiss();
        });

        d.show();
    }

    private void toggleCalendar() {
        showingCalendar = !showingCalendar;
        calendarSection.setVisibility(showingCalendar ? View.VISIBLE : View.GONE);
        toggleViewBtn.setText(showingCalendar ? R.string.list_view : R.string.calendar_view);
    }

    private void updateMonthYear() {
        Integer year = vm.getCalendarYear().getValue();
        Integer month = vm.getCalendarMonth().getValue();
        if (year != null && month != null) {
            String[] months = {"January","February","March","April","May","June",
                    "July","August","September","October","November","December"};
            monthYearText.setText(months[month] + " " + year);
        }
    }

    private void renderCalendar(List<CalendarDay> days) {
        calendarGrid.removeAllViews();
        if (days == null || days.isEmpty()) return;

        String[] dayHeaders = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
        for (String h : dayHeaders) {
            View cell = getLayoutInflater().inflate(R.layout.calendar_day, calendarGrid, false);
            TextView tv = cell.findViewById(R.id.day_text);
            tv.setText(h);
            tv.setTextSize(10f);
            tv.setTextColor(getResources().getColor(R.color.text_secondary, null));
            tv.setBackground(null);
            cell.findViewById(R.id.dot).setVisibility(View.GONE);
            cell.setOnClickListener(null);
            calendarGrid.addView(cell);
        }

        for (CalendarDay day : days) {
            View cell = getLayoutInflater().inflate(R.layout.calendar_day, calendarGrid, false);
            TextView tv = cell.findViewById(R.id.day_text);
            View dot = cell.findViewById(R.id.dot);

            tv.setText(String.valueOf(day.day));

            if (!day.isCurrentMonth) {
                tv.setTextColor(getResources().getColor(R.color.text_secondary, null));
                tv.setAlpha(0.3f);
            } else if (day.isSelected) {
                tv.setBackgroundResource(R.drawable.bg_circle);
                tv.setTextColor(getResources().getColor(R.color.white, null));
            } else if (day.isToday) {
                tv.setBackgroundResource(R.drawable.bg_circle);
                tv.getBackground().setTint(getResources().getColor(R.color.accent, null));
                tv.setTextColor(getResources().getColor(R.color.white, null));
            } else {
                tv.setTextColor(getResources().getColor(R.color.text_primary, null));
            }

            dot.setVisibility(day.hasAssignment && day.isCurrentMonth ? View.VISIBLE : View.GONE);

            if (day.isCurrentMonth) {
                cell.setOnClickListener(v -> vm.selectDate(day.dateMillis));
            }

            calendarGrid.addView(cell);
        }
    }

    private void updateFilterChips(String filter) {
        filterAll.setChecked("All".equals(filter));
        filterPending.setChecked("Pending".equals(filter));
        filterInProgress.setChecked("In Progress".equals(filter));
        filterCompleted.setChecked("Completed".equals(filter));
        filterOverdue.setChecked("Overdue".equals(filter));
    }

    private String getFileName(Uri uri) {
        String name = "attachment";
        try {
            String path = uri.getPath();
            if (path != null) name = path.substring(path.lastIndexOf('/') + 1);
        } catch (Exception ignored) {}
        return name;
    }

    private void showToast(String msg) {
        if (isAdded()) Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
