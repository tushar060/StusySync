package com.example.studysync.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysync.R;
import com.example.studysync.model.TeachingPost;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MyPostsAdapter extends RecyclerView.Adapter<MyPostsAdapter.ViewHolder> {

    public interface OnPostDeleteListener {
        void onDelete(TeachingPost post, int position);
    }

    private final List<TeachingPost> posts = new ArrayList<>();
    private final OnPostDeleteListener deleteListener;

    public MyPostsAdapter(OnPostDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setPosts(List<TeachingPost> newPosts) {
        this.posts.clear();
        if (newPosts != null) {
            this.posts.addAll(newPosts);
        }
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < posts.size()) {
            posts.remove(position);
            notifyItemRemoved(position);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TeachingPost post = posts.get(position);
        holder.tvMyPostSubject.setText(post.getSubject());
        holder.tvMyPostMode.setText(post.getTeachingMode());
        holder.tvMyPostTopics.setText(post.getTopics());
        holder.tvMyPostDescription.setText(post.getDescription());
        holder.tvMyPostDays.setText("Days: " + post.getAvailableDays());
        holder.tvMyPostTimes.setText("Time: " + post.getAvailableTimes());

        holder.btnDeletePost.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(post, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMyPostSubject, tvMyPostMode, tvMyPostTopics, tvMyPostDescription, tvMyPostDays, tvMyPostTimes;
        MaterialButton btnDeletePost;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMyPostSubject = itemView.findViewById(R.id.tvMyPostSubject);
            tvMyPostMode = itemView.findViewById(R.id.tvMyPostMode);
            tvMyPostTopics = itemView.findViewById(R.id.tvMyPostTopics);
            tvMyPostDescription = itemView.findViewById(R.id.tvMyPostDescription);
            tvMyPostDays = itemView.findViewById(R.id.tvMyPostDays);
            tvMyPostTimes = itemView.findViewById(R.id.tvMyPostTimes);
            btnDeletePost = itemView.findViewById(R.id.btnDeletePost);
        }
    }
}
