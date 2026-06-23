package com.aistudyplanner.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.data.local.entity.TimetableEntryEntity;
import com.aistudyplanner.app.utils.DateUtils;

public class TimetableAdapter extends ListAdapter<TimetableEntryEntity, TimetableAdapter.ViewHolder> {

    public TimetableAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<TimetableEntryEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TimetableEntryEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull TimetableEntryEntity a, @NonNull TimetableEntryEntity b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull TimetableEntryEntity a, @NonNull TimetableEntryEntity b) {
                    return a.isCompleted() == b.isCompleted() &&
                            a.getDurationMinutes() == b.getDurationMinutes() &&
                            a.getSubject().equals(b.getSubject());
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_session, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        TimetableEntryEntity e = getItem(pos);
        h.subject.setText(e.getSubject());
        h.time.setText(DateUtils.formatTime(e.getStartTime()) + " - " + DateUtils.formatTime(e.getEndTime()));
        h.duration.setText(e.getDurationMinutes() + " min");
        h.status.setText(e.isCompleted() ? R.string.completed : R.string.pending);

        int color = e.getColor() != 0 ? e.getColor() :
                ContextCompat.getColor(h.itemView.getContext(), R.color.accent);
        h.subject.setTextColor(color);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView subject, time, duration, status;

        ViewHolder(View v) {
            super(v);
            subject = v.findViewById(R.id.session_subject);
            time = v.findViewById(R.id.session_date);
            duration = v.findViewById(R.id.session_duration);
            status = v.findViewById(R.id.session_status);
        }
    }
}
