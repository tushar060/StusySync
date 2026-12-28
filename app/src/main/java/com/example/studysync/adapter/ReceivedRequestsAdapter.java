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
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ReceivedRequestsAdapter extends RecyclerView.Adapter<ReceivedRequestsAdapter.ViewHolder> {

    public interface OnRequestActionListener {
        void onAccept(LearningRequest request, int position);
        void onReject(LearningRequest request, int position);
        void onChat(LearningRequest request);
    }

    private final List<LearningRequest> requests = new ArrayList<>();
    private final OnRequestActionListener actionListener;

    public ReceivedRequestsAdapter(OnRequestActionListener actionListener) {
        this.actionListener = actionListener;
    }

    public void setRequests(List<LearningRequest> newRequests) {
        this.requests.clear();
        if (newRequests != null) {
            this.requests.addAll(newRequests);
        }
        notifyDataSetChanged();
    }

    public void updateRequestStatus(int position, String newStatus) {
        if (position >= 0 && position < requests.size()) {
            requests.get(position).setStatus(newStatus);
            notifyItemChanged(position);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_received_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LearningRequest req = requests.get(position);
        holder.tvRequesterName.setText(req.getRequesterName());
        holder.tvReceivedSubject.setText("Interested in: " + req.getSubject());
        holder.tvReceivedStatus.setText(req.getStatus());

        String status = req.getStatus();
        if (LearningRequest.STATUS_ACCEPTED.equalsIgnoreCase(status)) {
            holder.tvReceivedStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_accepted_light));
            holder.tvReceivedStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_accepted));
            // Show email and Chat button
            holder.layoutRequesterEmail.setVisibility(View.VISIBLE);
            holder.tvRequesterEmail.setText("Contact: " + req.getRequesterEmail());
            holder.btnChat.setVisibility(View.VISIBLE);
            holder.btnChat.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onChat(req);
                }
            });
            holder.layoutActionButtons.setVisibility(View.GONE);
        } else if (LearningRequest.STATUS_REJECTED.equalsIgnoreCase(status)) {
            holder.tvReceivedStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_rejected_light));
            holder.tvReceivedStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_rejected));
            holder.layoutRequesterEmail.setVisibility(View.GONE);
            holder.btnChat.setVisibility(View.GONE);
            holder.layoutActionButtons.setVisibility(View.GONE);
        } else { // Pending
            holder.tvReceivedStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_pending_light));
            holder.tvReceivedStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_pending));
            holder.layoutRequesterEmail.setVisibility(View.GONE);
            holder.btnChat.setVisibility(View.GONE);
            holder.layoutActionButtons.setVisibility(View.VISIBLE);

            holder.btnAccept.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onAccept(req, holder.getAdapterPosition());
                }
            });

            holder.btnReject.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onReject(req, holder.getAdapterPosition());
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRequesterName, tvReceivedSubject, tvReceivedStatus, tvRequesterEmail;
        LinearLayout layoutRequesterEmail, layoutActionButtons;
        MaterialButton btnAccept, btnReject, btnChat;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequesterName = itemView.findViewById(R.id.tvRequesterName);
            tvReceivedSubject = itemView.findViewById(R.id.tvReceivedSubject);
            tvReceivedStatus = itemView.findViewById(R.id.tvReceivedStatus);
            tvRequesterEmail = itemView.findViewById(R.id.tvRequesterEmail);
            layoutRequesterEmail = itemView.findViewById(R.id.layoutRequesterEmail);
            layoutActionButtons = itemView.findViewById(R.id.layoutActionButtons);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnChat = itemView.findViewById(R.id.btnChat);
        }
    }
}
