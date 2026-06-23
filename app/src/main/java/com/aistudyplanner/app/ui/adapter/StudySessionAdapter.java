package com.aistudyplanner.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.local.entity.StudySessionEntity;
import com.aistudyplanner.app.utils.DateUtils;
import com.google.android.material.card.MaterialCardView;

public class StudySessionAdapter extends ListAdapter<StudySessionEntity, StudySessionAdapter.VH> {

    public StudySessionAdapter() {
        super(new DiffUtil.ItemCallback<StudySessionEntity>() {
            @Override public boolean areItemsTheSame(@NonNull StudySessionEntity a, @NonNull StudySessionEntity b) { return a.getId() == b.getId(); }
            @Override public boolean areContentsTheSame(@NonNull StudySessionEntity a, @NonNull StudySessionEntity b) { return a.getSubject().equals(b.getSubject()) && a.getDurationMinutes() == b.getDurationMinutes(); }
        });
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_session, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        StudySessionEntity item = getItem(i);
        h.subject.setText(item.getSubject());
        h.duration.setText(item.getDurationMinutes() + " min");
        h.date.setText(DateUtils.formatDateTime(item.getStartTime()));
        h.status.setText(item.isCompleted() ? "Completed" : "Incomplete");
        h.status.setTextColor(h.itemView.getContext().getColor(
                item.isCompleted() ? R.color.success : R.color.warning));
    }

    static class VH extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView subject, duration, date, status;
        VH(View v) {
            super(v);
            card = v.findViewById(R.id.session_card);
            subject = v.findViewById(R.id.session_subject);
            duration = v.findViewById(R.id.session_duration);
            date = v.findViewById(R.id.session_date);
            status = v.findViewById(R.id.session_status);
        }
    }
}
