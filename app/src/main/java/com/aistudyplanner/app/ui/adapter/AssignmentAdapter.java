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
import com.aistudyplanner.app.data.local.entity.AssignmentEntity;
import com.aistudyplanner.app.utils.DateUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

public class AssignmentAdapter extends ListAdapter<AssignmentEntity, AssignmentAdapter.VH> {

    public interface Callbacks {
        void onEdit(AssignmentEntity a);
        void onDelete(AssignmentEntity a);
        void onComplete(AssignmentEntity a);
        void onProgressUpdate(AssignmentEntity a, int progress);
    }

    private final Callbacks callbacks;

    public AssignmentAdapter(Callbacks callbacks) {
        super(new DiffUtil.ItemCallback<AssignmentEntity>() {
            @Override public boolean areItemsTheSame(@NonNull AssignmentEntity a, @NonNull AssignmentEntity b) { return a.getId() == b.getId(); }
            @Override public boolean areContentsTheSame(@NonNull AssignmentEntity a, @NonNull AssignmentEntity b) { return a.getTitle().equals(b.getTitle()) && a.getStatus() == b.getStatus() && a.getProgress() == b.getProgress(); }
        });
        this.callbacks = callbacks;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_assignment, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        AssignmentEntity item = getItem(i);
        android.content.Context ctx = h.itemView.getContext();

        h.title.setText(item.getTitle());
        h.subject.setText(item.getSubject());
        h.due.setText("Due: " + DateUtils.formatDate(item.getDueDate()));

        long days = DateUtils.getDaysUntil(item.getDueDate());
        if (days < 0 && item.getStatus() < 2) {
            h.due.setTextColor(ctx.getColor(R.color.error));
            h.due.setText("Overdue! " + (-days) + " days ago");
        } else if (days <= 3 && item.getStatus() < 2) {
            h.due.setTextColor(ctx.getColor(R.color.warning));
        } else {
            h.due.setTextColor(ctx.getColor(R.color.text_secondary));
        }

        String[] statuses = {"Pending", "In Progress", "Completed"};
        int[] colors = {ctx.getColor(R.color.warning), ctx.getColor(R.color.info), ctx.getColor(R.color.success)};
        h.status.setText(statuses[item.getStatus()]);
        h.status.setTextColor(colors[item.getStatus()]);

        h.progress.setProgress(item.getProgress());

        int priorityColor;
        switch (item.getPriority()) {
            case 4: case 5: priorityColor = ctx.getColor(R.color.error); break;
            case 3: priorityColor = ctx.getColor(R.color.warning); break;
            default: priorityColor = ctx.getColor(R.color.info); break;
        }
        h.priorityIndicator.setBackgroundColor(priorityColor);

        h.attachmentIcon.setVisibility(item.getAttachmentUri() != null ? View.VISIBLE : View.GONE);

        boolean isCompleted = item.getStatus() == 2;

        h.completeBtn.setVisibility(isCompleted ? View.GONE : View.VISIBLE);
        h.completeBtn.setOnClickListener(v -> {
            if (callbacks != null) callbacks.onComplete(item);
        });

        h.editBtn.setOnClickListener(v -> {
            if (callbacks != null) callbacks.onEdit(item);
        });

        h.deleteBtn.setOnClickListener(v -> {
            if (callbacks != null) callbacks.onDelete(item);
        });

        h.itemView.setOnClickListener(v -> {
            if (callbacks != null) callbacks.onEdit(item);
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        MaterialCardView card;
        View priorityIndicator;
        TextView title, subject, due, status;
        LinearProgressIndicator progress;
        ImageView attachmentIcon;
        MaterialButton completeBtn, editBtn, deleteBtn;

        VH(View v) {
            super(v);
            card = v.findViewById(R.id.assignment_card);
            priorityIndicator = v.findViewById(R.id.priority_indicator);
            title = v.findViewById(R.id.assignment_title);
            subject = v.findViewById(R.id.assignment_subject);
            due = v.findViewById(R.id.assignment_due);
            status = v.findViewById(R.id.assignment_status);
            progress = v.findViewById(R.id.assignment_progress);
            attachmentIcon = v.findViewById(R.id.attachment_icon);
            completeBtn = v.findViewById(R.id.btn_complete);
            editBtn = v.findViewById(R.id.btn_edit);
            deleteBtn = v.findViewById(R.id.btn_delete);
        }
    }
}
