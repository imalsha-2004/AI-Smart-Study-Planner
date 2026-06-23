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
import com.aistudyplanner.app.data.local.entity.ReminderHistoryEntity;
import com.aistudyplanner.app.utils.DateUtils;

public class ReminderHistoryAdapter extends ListAdapter<ReminderHistoryEntity, ReminderHistoryAdapter.VH> {

    public ReminderHistoryAdapter() {
        super(new DiffUtil.ItemCallback<ReminderHistoryEntity>() {
            @Override public boolean areItemsTheSame(@NonNull ReminderHistoryEntity a, @NonNull ReminderHistoryEntity b) {
                return a.getId() == b.getId();
            }
            @Override public boolean areContentsTheSame(@NonNull ReminderHistoryEntity a, @NonNull ReminderHistoryEntity b) {
                return a.getStatus() == b.getStatus() && a.getTriggeredAt() == b.getTriggeredAt();
            }
        });
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_reminder_history, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        ReminderHistoryEntity item = getItem(i);
        h.title.setText(item.getTitle());
        h.message.setText(item.getMessage());
        h.time.setText(DateUtils.formatDateTime(item.getTriggeredAt()));

        switch (item.getStatus()) {
            case ReminderHistoryEntity.STATUS_SHOWN:
                h.status.setText("Shown");
                h.status.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.success));
                break;
            case ReminderHistoryEntity.STATUS_SNOOZED:
                h.status.setText("Snoozed");
                h.status.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.warning));
                break;
            case ReminderHistoryEntity.STATUS_DISMISSED:
                h.status.setText("Dismissed");
                h.status.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.text_secondary));
                break;
            case ReminderHistoryEntity.STATUS_MISSED:
                h.status.setText("Missed");
                h.status.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.error));
                break;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, message, time, status;

        VH(View v) {
            super(v);
            title = v.findViewById(R.id.history_title);
            message = v.findViewById(R.id.history_message);
            time = v.findViewById(R.id.history_time);
            status = v.findViewById(R.id.history_status);
        }
    }
}
