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

public class RecentlyViewedActivity extends AppCompatActivity {
    private DatabaseHelper database;
    private ItemAdapter adapter;
    private TextView emptyText;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recently_viewed);
        database = new DatabaseHelper(this);
        emptyText = findViewById(R.id.recentEmptyText);

        findViewById(R.id.recentBackButton).setOnClickListener(v -> finish());

        RecyclerView recycler = findViewById(R.id.recentRecyclerView);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(item -> {
            Intent intent = new Intent(this, ItemDetailsActivity.class);
            intent.putExtra("item_id", item.id);
            startActivity(intent);
        }, item -> {
            database.toggleFavorite(item.id);
            loadRecent();
        });
        recycler.setAdapter(adapter);
    }

    private void loadRecent() {
        adapter.setItems(database.getRecentlyViewedItems());
        emptyText.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override protected void onResume() {
        super.onResume();
        loadRecent();
    }
}
