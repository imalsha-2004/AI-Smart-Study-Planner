package com.aistudyplanner.app.ui.timetable;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.local.entity.SubjectEntity;
import com.aistudyplanner.app.ui.adapter.TimetableAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class TimetableFragment extends Fragment {

    private TimetableViewModel vm;
    private TextView weeklyText, progressPercent;
    private RecyclerView rv;
    private TimetableAdapter adapter;
    private View emptyView;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup c, Bundle s) {
        return inflater.inflate(R.layout.fragment_timetable, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle s) {
        super.onViewCreated(v, s);

        weeklyText = v.findViewById(R.id.weekly_text);
        progressPercent = v.findViewById(R.id.progress_percent);
        rv = v.findViewById(R.id.schedule_rv);
        emptyView = v.findViewById(R.id.empty_schedule);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TimetableAdapter();
        rv.setAdapter(adapter);

        View genBtn = v.findViewById(R.id.generate_btn);
        vm = new ViewModelProvider(this).get(TimetableViewModel.class);

        vm.getTodayEntries().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            emptyView.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        vm.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });

        vm.getCompletedCount().observe(getViewLifecycleOwner(), completed -> {
            vm.getTotalCount().observe(getViewLifecycleOwner(), total -> {
                int t = total != null ? total : 0;
                int c = completed != null ? completed : 0;
                progressPercent.setText(t > 0 ? (c * 100 / t) + "%" : "0%");
            });
        });

        genBtn.setOnClickListener(v1 -> showDialog());
    }

    private void showDialog() {
        BottomSheetDialog d = new BottomSheetDialog(requireContext());
        View sheet = getLayoutInflater().inflate(R.layout.dialog_timetable, null);
        d.setContentView(sheet);

        TextInputEditText subjects = sheet.findViewById(R.id.subjects_input);
        TextInputEditText hours = sheet.findViewById(R.id.hours_input);
        sheet.findViewById(R.id.generate_button).setOnClickListener(v -> {
            String s = subjects.getText().toString().trim();
            String h = hours.getText().toString().trim();
            if (s.isEmpty() || h.isEmpty()) {
                Toast.makeText(getContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            int dailyHours = Integer.parseInt(h);

            String[] parts = s.split(",");
            List<SubjectEntity> subjectList = new ArrayList<>();
            for (String p : parts) {
                String name = p.trim();
                if (!name.isEmpty()) {
                    subjectList.add(new SubjectEntity(vm.hashCode(), name, 0xFF6750A4, 3));
                }
            }

            vm.generateWithAI(subjectList, dailyHours);
            d.dismiss();
        });
        d.show();
    }
}
