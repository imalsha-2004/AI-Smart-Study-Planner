package com.aistudyplanner.app.ui.reminder;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.local.entity.ReminderEntity;
import com.aistudyplanner.app.ui.adapter.ReminderAdapter;
import com.aistudyplanner.app.ui.adapter.ReminderHistoryAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ReminderActivity extends AppCompatActivity {

    private ReminderViewModel vm;
    private RecyclerView rv, historyRv;
    private ReminderAdapter adapter;
    private ReminderHistoryAdapter historyAdapter;
    private TextView emptyText, historyEmptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        rv = findViewById(R.id.reminder_rv);
        historyRv = findViewById(R.id.reminder_history_rv);
        emptyText = findViewById(R.id.empty_reminders);
        historyEmptyText = findViewById(R.id.empty_history);
        MaterialButton addBtn = findViewById(R.id.add_reminder_btn);
        MaterialButton backBtn = findViewById(R.id.back_btn);

        rv.setLayoutManager(new LinearLayoutManager(this));
        historyRv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReminderAdapter();
        historyAdapter = new ReminderHistoryAdapter();
        rv.setAdapter(adapter);
        historyRv.setAdapter(historyAdapter);

        vm = new ViewModelProvider(this).get(ReminderViewModel.class);

        vm.getAllReminders().observe(this, list -> {
            adapter.submitList(list);
            emptyText.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        vm.getHistory().observe(this, list -> {
            historyAdapter.submitList(list);
            historyEmptyText.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        adapter.setOnReminderActionListener(new ReminderAdapter.OnReminderActionListener() {
            @Override
            public void onToggle(ReminderEntity r, boolean active) {
                vm.toggleActive(r);
            }

            @Override
            public void onEdit(ReminderEntity r) {
                showDialog(r);
            }

            @Override
            public void onDelete(ReminderEntity r) {
                new MaterialAlertDialogBuilder(ReminderActivity.this)
                        .setTitle("Delete Reminder")
                        .setMessage("Delete \"" + r.getTitle() + "\"?")
                        .setPositiveButton("Delete", (d, w) -> vm.deleteReminder(r))
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        addBtn.setOnClickListener(v -> showDialog(null));
        backBtn.setOnClickListener(v -> finish());
    }

    private void showDialog(ReminderEntity existing) {
        BottomSheetDialog d = new BottomSheetDialog(this);
        View sheet = getLayoutInflater().inflate(R.layout.dialog_reminder, null);
        d.setContentView(sheet);

        TextInputEditText title = sheet.findViewById(R.id.reminder_title_input);
        TextInputEditText message = sheet.findViewById(R.id.reminder_message_input);
        ChipGroup repeatGroup = sheet.findViewById(R.id.repeat_group);
        ChipGroup categoryGroup = sheet.findViewById(R.id.category_group);
        MaterialButton dateBtn = sheet.findViewById(R.id.date_btn);
        MaterialButton timeBtn = sheet.findViewById(R.id.time_btn);
        MaterialButton saveBtn = sheet.findViewById(R.id.save_btn);

        final long[] reminderTime = {existing != null ? existing.getReminderTime() : System.currentTimeMillis() + 3600000L};
        final int[] repeatType = {existing != null ? existing.getRepeatType() : ReminderEntity.REPEAT_NONE};
        final int[] category = {existing != null ? existing.getCategory() : ReminderEntity.CATEGORY_STUDY};

        if (existing != null) {
            title.setText(existing.getTitle());
            message.setText(existing.getMessage());
            if (repeatGroup.getChildCount() > existing.getRepeatType()) {
                ((Chip) repeatGroup.getChildAt(existing.getRepeatType())).setChecked(true);
            }
            if (categoryGroup.getChildCount() > existing.getCategory()) {
                ((Chip) categoryGroup.getChildAt(existing.getCategory())).setChecked(true);
            }
        }

        updateDateTimeButtons(dateBtn, timeBtn, reminderTime[0]);

        dateBtn.setOnClickListener(v -> {
            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                    .setSelection(reminderTime[0]).build();
            picker.addOnPositiveButtonClickListener(sel -> {
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(reminderTime[0]);
                Calendar selCal = Calendar.getInstance();
                selCal.setTimeInMillis(sel);
                cal.set(Calendar.YEAR, selCal.get(Calendar.YEAR));
                cal.set(Calendar.MONTH, selCal.get(Calendar.MONTH));
                cal.set(Calendar.DAY_OF_MONTH, selCal.get(Calendar.DAY_OF_MONTH));
                reminderTime[0] = cal.getTimeInMillis();
                updateDateTimeButtons(dateBtn, timeBtn, reminderTime[0]);
            });
            picker.show(getSupportFragmentManager(), "date");
        });

        timeBtn.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(reminderTime[0]);
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_12H)
                    .setHour(cal.get(Calendar.HOUR_OF_DAY))
                    .setMinute(cal.get(Calendar.MINUTE))
                    .build();
            picker.addOnPositiveButtonClickListener(sel -> {
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(reminderTime[0]);
                c.set(Calendar.HOUR_OF_DAY, picker.getHour());
                c.set(Calendar.MINUTE, picker.getMinute());
                c.set(Calendar.SECOND, 0);
                c.set(Calendar.MILLISECOND, 0);
                reminderTime[0] = c.getTimeInMillis();
                updateDateTimeButtons(dateBtn, timeBtn, reminderTime[0]);
            });
            picker.show(getSupportFragmentManager(), "time");
        });

        repeatGroup.setOnCheckedStateChangeListener((g, ids) -> {
            if (!ids.isEmpty()) {
                int id = ids.get(0);
                if (id == R.id.repeat_none) repeatType[0] = ReminderEntity.REPEAT_NONE;
                else if (id == R.id.repeat_daily) repeatType[0] = ReminderEntity.REPEAT_DAILY;
                else if (id == R.id.repeat_weekly) repeatType[0] = ReminderEntity.REPEAT_WEEKLY;
                else if (id == R.id.repeat_monthly) repeatType[0] = ReminderEntity.REPEAT_MONTHLY;
                else if (id == R.id.repeat_custom) repeatType[0] = ReminderEntity.REPEAT_CUSTOM;
            }
        });

        categoryGroup.setOnCheckedStateChangeListener((g, ids) -> {
            if (!ids.isEmpty()) {
                int id = ids.get(0);
                if (id == R.id.cat_study) category[0] = ReminderEntity.CATEGORY_STUDY;
                else if (id == R.id.cat_break) category[0] = ReminderEntity.CATEGORY_BREAK;
                else if (id == R.id.cat_review) category[0] = ReminderEntity.CATEGORY_REVIEW;
                else if (id == R.id.cat_exam) category[0] = ReminderEntity.CATEGORY_EXAM;
                else if (id == R.id.cat_custom) category[0] = ReminderEntity.CATEGORY_CUSTOM;
            }
        });

        saveBtn.setOnClickListener(v -> {
            String t = title.getText().toString().trim();
            String m = message.getText().toString().trim();
            if (t.isEmpty() || m.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (existing != null) {
                vm.updateReminder(existing.getId(), t, m, reminderTime[0],
                        repeatType[0], 0, category[0]);
            } else {
                vm.addReminder(t, m, reminderTime[0],
                        repeatType[0], 0, category[0]);
            }
            d.dismiss();
        });

        d.show();
    }

    private void updateDateTimeButtons(MaterialButton dateBtn, MaterialButton timeBtn, long millis) {
        SimpleDateFormat df = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        SimpleDateFormat tf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        dateBtn.setText(df.format(millis));
        timeBtn.setText(tf.format(millis));
    }
}
