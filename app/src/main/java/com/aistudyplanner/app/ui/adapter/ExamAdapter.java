package com.aistudyplanner.app.ui.adapter;

import android.graphics.Color;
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
import com.aistudyplanner.app.data.local.entity.ExamEntity;
import com.aistudyplanner.app.utils.DateUtils;
import com.google.android.material.card.MaterialCardView;

public class ExamAdapter extends ListAdapter<ExamEntity, ExamAdapter.VH> {

    private OnExamActionListener listener;

    public interface OnExamActionListener {
        void onEdit(ExamEntity exam);
        void onDelete(ExamEntity exam);
        void onCalendar(ExamEntity exam);
    }

    public ExamAdapter() {
        super(new DiffUtil.ItemCallback<ExamEntity>() {
            @Override public boolean areItemsTheSame(@NonNull ExamEntity a, @NonNull ExamEntity b) {
                return a.getId() == b.getId();
            }
            @Override public boolean areContentsTheSame(@NonNull ExamEntity a, @NonNull ExamEntity b) {
                return a.getTitle().equals(b.getTitle()) &&
                        a.getExamDate() == b.getExamDate() &&
                        a.getPriority() == b.getPriority() &&
                        a.isCompleted() == b.isCompleted();
            }
        });
    }

    public void setOnExamActionListener(OnExamActionListener l) { this.listener = l; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_exam, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        ExamEntity item = getItem(i);
        long days = DateUtils.getDaysUntil(item.getExamDate());
        int color = getColorForDays(days, item.getPriority(), h);

        h.days.setText(days < 0 ? "!" : String.valueOf(days));
        h.days.setTextColor(color);
        h.title.setText(item.getTitle());
        h.subject.setText(item.getSubject());
        h.date.setText(DateUtils.formatDate(item.getExamDate()));

        if (days < 0) {
            h.badge.setText(R.string.exam_overdue);
            h.badge.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.error));
            h.badge.setBackgroundTintList(ContextCompat.getColorStateList(h.itemView.getContext(), R.color.error_container));
        } else if (days == 0) {
            h.badge.setText("Today!");
            h.badge.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.warning));
            h.badge.setBackgroundTintList(ContextCompat.getColorStateList(h.itemView.getContext(), R.color.warning_container));
        } else {
            h.badge.setText(days + " " + h.itemView.getContext().getString(R.string.days_left));
            h.badge.setTextColor(color);
            h.badge.setBackgroundTintList(null);
        }

        if (item.getColorCode() != null && !item.getColorCode().isEmpty()) {
            try { h.card.setStrokeColor(Color.parseColor(item.getColorCode())); }
            catch (Exception ignored) { h.card.setStrokeColor(color); }
        } else {
            h.card.setStrokeColor(color);
        }

        h.card.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(item);
        });
        h.card.setOnLongClickListener(v -> {
            if (listener != null) listener.onDelete(item);
            return true;
        });

        h.itemView.findViewById(R.id.exam_days).setOnClickListener(v -> {
            if (listener != null) listener.onCalendar(item);
        });
    }

    private int getColorForDays(long days, int priority, VH h) {
        if (days < 0) return ContextCompat.getColor(h.itemView.getContext(), R.color.error);
        if (days <= 3) return ContextCompat.getColor(h.itemView.getContext(), R.color.error);
        if (days <= 7) return ContextCompat.getColor(h.itemView.getContext(), R.color.warning);
        if (priority >= 3 && days <= 14) return ContextCompat.getColor(h.itemView.getContext(), R.color.warning);
        return ContextCompat.getColor(h.itemView.getContext(), R.color.success);
    }

    static class VH extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView days, title, subject, date, badge;

        VH(View v) {
            super(v);
            card = v.findViewById(R.id.exam_card);
            days = v.findViewById(R.id.exam_days);
            title = v.findViewById(R.id.exam_title);
            subject = v.findViewById(R.id.exam_subject);
            date = v.findViewById(R.id.exam_date);
            badge = v.findViewById(R.id.exam_days_badge);
        }
    }
}

