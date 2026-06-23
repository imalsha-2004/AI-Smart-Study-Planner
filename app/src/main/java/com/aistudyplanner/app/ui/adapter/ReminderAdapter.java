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
import com.aistudyplanner.app.data.local.entity.ReminderEntity;
import com.aistudyplanner.app.utils.DateUtils;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;

public class ReminderAdapter extends ListAdapter<ReminderEntity, ReminderAdapter.VH> {

    private OnReminderActionListener listener;

    public interface OnReminderActionListener {
        void onToggle(ReminderEntity r, boolean active);
        void onEdit(ReminderEntity r);
        void onDelete(ReminderEntity r);
    }

    public ReminderAdapter() {
        super(new DiffUtil.ItemCallback<ReminderEntity>() {
            @Override public boolean areItemsTheSame(@NonNull ReminderEntity a, @NonNull ReminderEntity b) {
                return a.getId() == b.getId();
            }
            @Override public boolean areContentsTheSame(@NonNull ReminderEntity a, @NonNull ReminderEntity b) {
                return a.isActive() == b.isActive() &&
                        a.getReminderTime() == b.getReminderTime() &&
                        a.getTitle().equals(b.getTitle());
            }
        });
    }

    public void setOnReminderActionListener(OnReminderActionListener l) { this.listener = l; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_reminder, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        ReminderEntity item = getItem(i);
        h.title.setText(item.getTitle());
        h.message.setText(item.getMessage());

        if (item.getRepeatType() > 0) {
            String repeat = getRepeatLabel(item, h);
            h.repeat.setText(repeat);
            h.repeat.setVisibility(View.VISIBLE);
        } else {
            h.repeat.setVisibility(View.GONE);
        }

        h.time.setText(DateUtils.formatDateTime(item.getReminderTime()));
        h.fireCount.setText(item.getFireCount() > 0 ? "Fired " + item.getFireCount() + "x" : "");
        h.toggle.setChecked(item.isActive());

        int color = ContextCompat.getColor(h.itemView.getContext(), getCategoryColor(item.getCategory()));
        h.categoryDot.setBackgroundTintList(ContextCompat.getColorStateList(h.itemView.getContext(), color));
        h.title.setTextColor(color);

        h.toggle.setOnCheckedChangeListener((button, checked) -> {
            if (listener != null) listener.onToggle(item, checked);
        });

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(item);
        });

        h.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onDelete(item);
            return true;
        });
    }

    private String getRepeatLabel(ReminderEntity r, VH h) {
        switch (r.getRepeatType()) {
            case ReminderEntity.REPEAT_DAILY: return "Daily";
            case ReminderEntity.REPEAT_WEEKLY: return "Weekly";
            case ReminderEntity.REPEAT_MONTHLY: return "Monthly";
            case ReminderEntity.REPEAT_CUSTOM: return "Every " + r.getRepeatInterval() + " min";
            default: return "";
        }
    }

    private int getCategoryColor(int cat) {
        switch (cat) {
            case ReminderEntity.CATEGORY_STUDY: return R.color.accent;
            case ReminderEntity.CATEGORY_BREAK: return R.color.success;
            case ReminderEntity.CATEGORY_REVIEW: return R.color.warning;
            case ReminderEntity.CATEGORY_EXAM: return R.color.error;
            default: return R.color.accent;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView title, message, repeat, time, fireCount;
        MaterialSwitch toggle;
        View categoryDot;

        VH(View v) {
            super(v);
            card = v.findViewById(R.id.reminder_card);
            title = v.findViewById(R.id.reminder_title);
            message = v.findViewById(R.id.reminder_message);
            repeat = v.findViewById(R.id.reminder_repeat);
            time = v.findViewById(R.id.reminder_time);
            fireCount = v.findViewById(R.id.reminder_fire_count);
            toggle = v.findViewById(R.id.reminder_toggle);
            categoryDot = v.findViewById(R.id.reminder_category_dot);
        }
    }
}
