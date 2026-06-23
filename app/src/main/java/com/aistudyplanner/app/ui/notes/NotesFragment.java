package com.aistudyplanner.app.ui.notes;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.aistudyplanner.app.ai.VoiceToTextHelper;
import com.aistudyplanner.app.ui.adapter.NoteAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;

public class NotesFragment extends Fragment {

    private NotesViewModel vm;
    private RecyclerView rv;
    private TextView emptyText, countText;
    private NoteAdapter adapter;

    private final ActivityResultLauncher<Intent> speechLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String text = VoiceToTextHelper.getResult(result.getData());
                    if (!text.isEmpty()) {
                        vm.addVoiceNote(text);
                        Toast.makeText(getContext(), "Voice note added", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup c, Bundle s) {
        return inflater.inflate(R.layout.fragment_notes, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle s) {
        super.onViewCreated(v, s);

        rv = v.findViewById(R.id.notes_rv);
        emptyText = v.findViewById(R.id.empty_text);
        countText = v.findViewById(R.id.count_text);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NoteAdapter();
        rv.setAdapter(adapter);

        vm = new ViewModelProvider(this).get(NotesViewModel.class);

        vm.getNotes().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            emptyText.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            rv.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
            countText.setText(list.size() + " notes");
        });

        v.findViewById(R.id.add_btn).setOnClickListener(v1 -> showAddDialog());
        v.findViewById(R.id.voice_btn).setOnClickListener(v1 -> {
            if (VoiceToTextHelper.isAvailable())
                speechLauncher.launch(VoiceToTextHelper.getSpeechIntent());
            else Toast.makeText(getContext(), "Speech not available", Toast.LENGTH_SHORT).show();
        });
    }

    private void showAddDialog() {
        BottomSheetDialog d = new BottomSheetDialog(requireContext());
        View sheet = getLayoutInflater().inflate(R.layout.dialog_note, null);
        d.setContentView(sheet);

        TextInputEditText title = sheet.findViewById(R.id.note_title_input);
        TextInputEditText content = sheet.findViewById(R.id.note_content_input);
        TextInputEditText subject = sheet.findViewById(R.id.note_subject_input);
        sheet.findViewById(R.id.save_btn).setOnClickListener(v -> {
            String t = title.getText().toString().trim();
            String c = content.getText().toString().trim();
            if (t.isEmpty() || c.isEmpty()) {
                Toast.makeText(getContext(), "Title and content required", Toast.LENGTH_SHORT).show();
                return;
            }
            vm.addNote(t, c, subject.getText().toString().trim());
            d.dismiss();
        });
        d.show();
    }
}
