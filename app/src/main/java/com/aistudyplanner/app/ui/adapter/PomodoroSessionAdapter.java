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
import com.aistudyplanner.app.data.local.entity.PomodoroSessionEntity;
import com.aistudyplanner.app.utils.DateUtils;
import com.google.android.material.card.MaterialCardView;

public class PomodoroSessionAdapter extends ListAdapter<PomodoroSessionEntity, PomodoroSessionAdapter.VH> {

    public PomodoroSessionAdapter() {
        super(new DiffUtil.ItemCallback<PomodoroSessionEntity>() {
            @Override public boolean areItemsTheSame(@NonNull PomodoroSessionEntity a, @NonNull PomodoroSessionEntity b) { return a.getId() == b.getId(); }
            @Override public boolean areContentsTheSame(@NonNull PomodoroSessionEntity a, @NonNull PomodoroSessionEntity b) { return a.getType().equals(b.getType()) && a.getActualMinutes() == b.getActualMinutes(); }
        });
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_pomodoro_session, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        PomodoroSessionEntity item = getItem(i);
        String label = item.getType().equals("FOCUS") ? "Focus" : item.getType();
        h.typeLabel.setText(label);
        h.duration.setText(item.getActualMinutes() + " min");
        h.date.setText(DateUtils.formatDateTime(item.getStartTime()));
        h.status.setText(item.isCompleted() ? R.string.completed : "Incomplete");
        h.status.setTextColor(h.itemView.getContext().getColor(
                item.isCompleted() ? R.color.success : R.color.warning));
    }

    static class VH extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView typeLabel, duration, date, status;
        VH(View v) {
            super(v);
            card = v.findViewById(R.id.session_card);
            typeLabel = v.findViewById(R.id.session_type);
            duration = v.findViewById(R.id.session_duration);
            date = v.findViewById(R.id.session_date);
            status = v.findViewById(R.id.session_status);
        }
    }
}
