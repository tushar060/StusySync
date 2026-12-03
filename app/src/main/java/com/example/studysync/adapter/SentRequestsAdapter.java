package com.example.studysync.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysync.R;
import com.example.studysync.model.LearningRequest;

import java.util.ArrayList;
import java.util.List;

public class SentRequestsAdapter extends RecyclerView.Adapter<SentRequestsAdapter.ViewHolder> {

    private final List<LearningRequest> requests = new ArrayList<>();

    public SentRequestsAdapter() {
    }

    public void setRequests(List<LearningRequest> newRequests) {
        this.requests.clear();
        if (newRequests != null) {
            this.requests.addAll(newRequests);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sent_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LearningRequest req = requests.get(position);
        holder.tvSentSubject.setText(req.getSubject());
        holder.tvSentTeacher.setText("Teacher: " + req.getTeacherName());
        holder.tvSentStatus.setText(req.getStatus());

        String status = req.getStatus();
        if (LearningRequest.STATUS_ACCEPTED.equalsIgnoreCase(status)) {
            holder.tvSentStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_accepted_light));
            holder.tvSentStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_accepted));
            holder.tvSentMessage.setText("Your request was accepted! You can now contact your teacher directly via email:");
            holder.layoutTeacherContact.setVisibility(View.VISIBLE);
            holder.tvTeacherEmail.setText(req.getTeacherEmail());
        } else if (LearningRequest.STATUS_REJECTED.equalsIgnoreCase(status)) {
            holder.tvSentStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_rejected_light));
            holder.tvSentStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_rejected));
            holder.tvSentMessage.setText("Your request was rejected by the teacher. You may explore other teaching posts.");
            holder.layoutTeacherContact.setVisibility(View.GONE);
        } else { // Pending
            holder.tvSentStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_pending_light));
            holder.tvSentStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_pending));
            holder.tvSentMessage.setText("This request is currently awaiting teacher approval.");
            holder.layoutTeacherContact.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSentSubject, tvSentStatus, tvSentTeacher, tvSentMessage, tvTeacherEmail;
        LinearLayout layoutTeacherContact;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSentSubject = itemView.findViewById(R.id.tvSentSubject);
            tvSentStatus = itemView.findViewById(R.id.tvSentStatus);
            tvSentTeacher = itemView.findViewById(R.id.tvSentTeacher);
            tvSentMessage = itemView.findViewById(R.id.tvSentMessage);
            tvTeacherEmail = itemView.findViewById(R.id.tvTeacherEmail);
            layoutTeacherContact = itemView.findViewById(R.id.layoutTeacherContact);
        }
    }
}
