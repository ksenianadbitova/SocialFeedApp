package com.example.socialfeedapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private PostAdapter adapter;
    private MyDB myDB;
    private Button btnAddPost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myDB = new MyDB(this);

        recyclerView = findViewById(R.id.recyclerView);
        btnAddPost = findViewById(R.id.btnAddPost);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadPosts();

        btnAddPost.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddPostActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPosts();
    }

    private void loadPosts() {
        List<Post> postList = myDB.getAllPosts();
        adapter = new PostAdapter(this, postList);
        recyclerView.setAdapter(adapter);
    }
}