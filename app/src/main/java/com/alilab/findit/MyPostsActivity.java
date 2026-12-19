package com.alilab.findit;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.alilab.findit.adapter.ItemAdapter;
import com.alilab.findit.data.DatabaseHelper;

public class MyPostsActivity extends AppCompatActivity {
    private DatabaseHelper database;
    private ItemAdapter adapter;
    private TextView emptyText;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posts);
        database = new DatabaseHelper(this);
        emptyText = findViewById(R.id.myPostsEmptyText);

        findViewById(R.id.myPostsBackButton).setOnClickListener(v -> finish());

        RecyclerView recycler = findViewById(R.id.myPostsRecyclerView);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(item -> {
            Intent intent = new Intent(this, ItemDetailsActivity.class);
            intent.putExtra("item_id", item.id);
            startActivity(intent);
        }, item -> {
            database.toggleFavorite(item.id);
            loadMyPosts();
        });
        recycler.setAdapter(adapter);
    }

    private void loadMyPosts() {
        adapter.setItems(database.getMyPosts());
        emptyText.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override protected void onResume() {
        super.onResume();
        loadMyPosts();
    }
}
