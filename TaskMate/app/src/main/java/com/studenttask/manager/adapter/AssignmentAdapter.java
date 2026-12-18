package com.studenttask.manager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.studenttask.manager.R;
import com.studenttask.manager.model.Assignment;
import com.studenttask.manager.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.Holder> {

    public interface Actions {
        void onEdit(Assignment a);
        void onChangeStatus(Assignment a);
        void onDelete(Assignment a);
    }

    private final List<Assignment> items = new ArrayList<>();
    private final Actions actions;

    public AssignmentAdapter(Actions actions) { this.actions = actions; }

    public void submit(List<Assignment> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_assignment, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Assignment a = items.get(position);
        h.title.setText(a.getTitle());
        h.subject.setText(a.getSubject() + "  •  " + a.getPriority() + " priority");
        h.due.setText(DateUtils.format(a.getDueAt()));

        String label = a.isOverdue() ? "Overdue" : a.getStatus();
        h.status.setText(label);
        int color = a.isOverdue() ? R.color.status_overdue
                : a.isCompleted() ? R.color.status_done
                : Assignment.IN_PROGRESS.equals(a.getStatus()) ? R.color.status_progress
                : R.color.status_pending;
        h.status.setTextColor(ContextCompat.getColor(h.itemView.getContext(), color));

        h.itemView.setOnClickListener(v -> actions.onEdit(a));
        h.edit.setOnClickListener(v -> actions.onEdit(a));
        h.statusButton.setOnClickListener(v -> actions.onChangeStatus(a));
        h.delete.setOnClickListener(v -> actions.onDelete(a));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title, subject, due, status;
        final View edit, statusButton, delete;

        Holder(View v) {
            super(v);
            title = v.findViewById(R.id.itemTitle);
            subject = v.findViewById(R.id.itemSubject);
            due = v.findViewById(R.id.itemDue);
            status = v.findViewById(R.id.itemStatus);
            edit = v.findViewById(R.id.itemEdit);
            statusButton = v.findViewById(R.id.itemChangeStatus);
            delete = v.findViewById(R.id.itemDelete);
        }
    }
}
