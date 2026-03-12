package com.example.socialfeedapp;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {
    private Context context;
    private List<Post> postList;
    private MyDB myDB;

    public PostAdapter(Context context, List<Post> postList) {
        this.context = context;
        this.postList = postList;
        this.myDB = new MyDB(context);
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        Post post = postList.get(position);

        holder.tvText.setText(post.getText());
        holder.btnLike.setText("♥ " + post.getLikes());

        // Load image if exists
        if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
            Bitmap bitmap = BitmapFactory.decodeFile(post.getImagePath());
            if (bitmap != null) {
                holder.ivImage.setImageBitmap(bitmap);
                holder.ivImage.setVisibility(View.VISIBLE);
            } else {
                holder.ivImage.setVisibility(View.GONE);
            }
        } else {
            holder.ivImage.setVisibility(View.GONE);
        }

        // Like button click
        holder.btnLike.setOnClickListener(v -> {
            myDB.incrementLikes(post.getId());
            post.setLikes(post.getLikes() + 1);
            holder.btnLike.setText("♥ " + post.getLikes());

            if (post.getLikes() > 10) {
                Toast.makeText(context, "🔥 Пост набрал " + post.getLikes() + " лайков!", Toast.LENGTH_SHORT).show();
            }
        });

        // Comment button click
        holder.btnComment.setOnClickListener(v -> {
            Intent intent = new Intent(context, CommentsActivity.class);
            intent.putExtra("postId", post.getId());
            intent.putExtra("postText", post.getText());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    public static class PostViewHolder extends RecyclerView.ViewHolder {
        TextView tvText;
        ImageView ivImage;
        Button btnLike;
        Button btnComment;

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tvPostText);
            ivImage = itemView.findViewById(R.id.ivPostImage);
            btnLike = itemView.findViewById(R.id.btnLike);
            btnComment = itemView.findViewById(R.id.btnComment);
        }
    }
}