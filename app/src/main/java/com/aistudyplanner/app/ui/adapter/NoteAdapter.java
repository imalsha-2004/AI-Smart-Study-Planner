package com.aistudyplanner.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.local.entity.NoteEntity;
import com.aistudyplanner.app.utils.DateUtils;
import com.google.android.material.card.MaterialCardView;

public class NoteAdapter extends ListAdapter<NoteEntity, NoteAdapter.VH> {

    public NoteAdapter() {
        super(new DiffUtil.ItemCallback<NoteEntity>() {
            @Override public boolean areItemsTheSame(@NonNull NoteEntity a, @NonNull NoteEntity b) { return a.getId() == b.getId(); }
            @Override public boolean areContentsTheSame(@NonNull NoteEntity a, @NonNull NoteEntity b) { return a.getTitle().equals(b.getTitle()) && a.getContent().equals(b.getContent()); }
        });
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_note, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        NoteEntity item = getItem(i);
        h.title.setText(item.getTitle());
        h.subject.setText(item.getSubject());
        String c = item.getContent();
        if (c.length() > 100) c = c.substring(0, 100) + "...";
        h.content.setText(c);
        h.date.setText(DateUtils.formatDateTime(item.getUpdatedAt()));
        h.voiceIcon.setVisibility(item.isVoiceNote() ? View.VISIBLE : View.GONE);
        h.aiIcon.setVisibility(item.getSummary() != null && !item.getSummary().isEmpty() ? View.VISIBLE : View.GONE);
    }

    static class VH extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView title, subject, content, date;
        ImageView voiceIcon, aiIcon;
        VH(View v) {
            super(v);
            card = v.findViewById(R.id.note_card);
            title = v.findViewById(R.id.note_title);
            subject = v.findViewById(R.id.note_subject);
            content = v.findViewById(R.id.note_content);
            date = v.findViewById(R.id.note_date);
            voiceIcon = v.findViewById(R.id.voice_icon);
            aiIcon = v.findViewById(R.id.ai_icon);
        }
    }
}
