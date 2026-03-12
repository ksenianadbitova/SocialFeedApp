package com.example.socialfeedapp;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CommentsActivity extends AppCompatActivity {
    private RecyclerView rvComments;
    private EditText etComment;
    private Button btnSend;
    private MyDB myDB;
    private int postId;
    private CommentsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comments);

        myDB = new MyDB(this);
        postId = getIntent().getIntExtra("postId", -1);
        String postText = getIntent().getStringExtra("postText");

        setTitle("Комментарии к посту");

        rvComments = findViewById(R.id.rvComments);
        etComment = findViewById(R.id.etComment);
        btnSend = findViewById(R.id.btnSendComment);

        rvComments.setLayoutManager(new LinearLayoutManager(this));

        loadComments();

        btnSend.setOnClickListener(v -> {
            String comment = etComment.getText().toString().trim();
            if (comment.isEmpty()) {
                Toast.makeText(this, "Введите комментарий", Toast.LENGTH_SHORT).show();
                return;
            }

            myDB.addComment(postId, comment);
            etComment.setText("");
            loadComments();
            Toast.makeText(this, "Комментарий добавлен", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadComments() {
        List<String> comments = myDB.getComments(postId);
        adapter = new CommentsAdapter(comments);
        rvComments.setAdapter(adapter);
    }

    // Внутренний класс адаптера
    private class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.CommentViewHolder> {
        private List<String> comments;

        public CommentsAdapter(List<String> comments) {
            this.comments = comments;
        }

        @NonNull
        @Override
        public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(android.R.layout.simple_list_item_1, parent, false);
            return new CommentViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
            String comment = comments.get(position);
            holder.textView.setText(comment);
        }

        @Override
        public int getItemCount() {
            return comments.size();
        }

        // Внутренний класс ViewHolder
        class CommentViewHolder extends RecyclerView.ViewHolder {
            TextView textView;

            CommentViewHolder(@NonNull View itemView) {
                super(itemView);
                textView = itemView.findViewById(android.R.id.text1);
            }
        }
    }
}