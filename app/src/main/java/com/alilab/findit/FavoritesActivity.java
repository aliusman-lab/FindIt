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

public class FavoritesActivity extends AppCompatActivity {
    private DatabaseHelper database;
    private ItemAdapter adapter;
    private TextView emptyText;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);
        database = new DatabaseHelper(this);
        emptyText = findViewById(R.id.favEmptyText);

        findViewById(R.id.favBackButton).setOnClickListener(v -> finish());

        RecyclerView recycler = findViewById(R.id.favRecyclerView);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(item -> {
            Intent intent = new Intent(this, ItemDetailsActivity.class);
            intent.putExtra("item_id", item.id);
            startActivity(intent);
        }, item -> {
            database.toggleFavorite(item.id);
            loadFavorites();
        });
        recycler.setAdapter(adapter);
    }

    private void loadFavorites() {
        adapter.setItems(database.getFavorites());
        emptyText.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override protected void onResume() {
        super.onResume();
        loadFavorites();
    }
}
