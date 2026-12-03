package com.example.studysync.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysync.R;
import com.example.studysync.model.TeachingPost;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class FindTeachersAdapter extends RecyclerView.Adapter<FindTeachersAdapter.ViewHolder> {

    public interface OnRequestListener {
        void onRequest(TeachingPost post, int position);
    }

    private final List<TeachingPost> posts = new ArrayList<>();
    private final OnRequestListener listener;

    public FindTeachersAdapter(OnRequestListener listener) {
        this.listener = listener;
    }

    public void setPosts(List<TeachingPost> newPosts) {
        this.posts.clear();
        if (newPosts != null) {
            this.posts.addAll(newPosts);
        }
        notifyDataSetChanged();
    }

    public void updateItemRequested(int position) {
        if (position >= 0 && position < posts.size()) {
            posts.get(position).setRequestSentByCurrentUser(true);
            notifyItemChanged(position);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_teaching_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TeachingPost post = posts.get(position);
        holder.tvPostSubject.setText(post.getSubject());
        holder.tvPostMode.setText(post.getTeachingMode());
        holder.tvPostTeacher.setText("Taught by: " + post.getTeacherName());
        holder.tvPostTopics.setText(post.getTopics());
        holder.tvPostDescription.setText(post.getDescription());
        holder.tvPostDays.setText("Days: " + post.getAvailableDays());
        holder.tvPostTimes.setText("Time: " + post.getAvailableTimes());

        if (post.isRequestSentByCurrentUser()) {
            holder.btnRequestToLearn.setEnabled(false);
            holder.btnRequestToLearn.setText("Request Sent");
            holder.btnRequestToLearn.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_accepted));
        } else {
            holder.btnRequestToLearn.setEnabled(true);
            holder.btnRequestToLearn.setText("Request to Learn");
            holder.btnRequestToLearn.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_blue));
            holder.btnRequestToLearn.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRequest(post, holder.getAdapterPosition());
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPostSubject, tvPostMode, tvPostTeacher, tvPostTopics, tvPostDescription, tvPostDays, tvPostTimes;
        MaterialButton btnRequestToLearn;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPostSubject = itemView.findViewById(R.id.tvPostSubject);
            tvPostMode = itemView.findViewById(R.id.tvPostMode);
            tvPostTeacher = itemView.findViewById(R.id.tvPostTeacher);
            tvPostTopics = itemView.findViewById(R.id.tvPostTopics);
            tvPostDescription = itemView.findViewById(R.id.tvPostDescription);
            tvPostDays = itemView.findViewById(R.id.tvPostDays);
            tvPostTimes = itemView.findViewById(R.id.tvPostTimes);
            btnRequestToLearn = itemView.findViewById(R.id.btnRequestToLearn);
        }
    }
}
