package com.alilab.findit;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.alilab.findit.adapter.ItemAdapter;
import com.alilab.findit.data.DatabaseHelper;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper database;
    private ItemAdapter adapter;
    private EditText searchInput;
    private TextView emptyText;
    private MaterialButton filterAllButton, filterLostButton, filterFoundButton;
    private TextView categoryFilterText, sortFilterText;
    private String currentFilter = "All";
    private String currentCategory = "All Categories";
    private String currentSort = "Newest First";

    private final String[] categories = new String[]{
            "All Categories", "Electronics", "Books", "Accessories", "Documents", "Bags", "Others"
    };
    private final String[] sortOptions = new String[]{
            "Newest First", "Oldest First"
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        database = new DatabaseHelper(this);
        searchInput = findViewById(R.id.searchInput);
        emptyText = findViewById(R.id.emptyText);

        filterAllButton = findViewById(R.id.filterAll);
        filterLostButton = findViewById(R.id.filterLost);
        filterFoundButton = findViewById(R.id.filterFound);
        categoryFilterText = findViewById(R.id.categoryFilterText);
        sortFilterText = findViewById(R.id.sortFilterText);

        findViewById(R.id.categoryFilterBtn).setOnClickListener(v -> showCategoryDialog());
        findViewById(R.id.sortFilterBtn).setOnClickListener(v -> showSortDialog());

        findViewById(R.id.navFavTab).setOnClickListener(v ->
                startActivity(new Intent(this, FavoritesActivity.class)));

        findViewById(R.id.navMyPostsTab).setOnClickListener(v ->
                startActivity(new Intent(this, MyPostsActivity.class)));

        findViewById(R.id.navRecentTab).setOnClickListener(v ->
                startActivity(new Intent(this, RecentlyViewedActivity.class)));

        RecyclerView recycler = findViewById(R.id.itemsRecyclerView);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(item -> {
            Intent intent = new Intent(this, ItemDetailsActivity.class);
            intent.putExtra("item_id", item.id);
            startActivity(intent);
        }, item -> {
            database.toggleFavorite(item.id);
            loadItems();
        });
        recycler.setAdapter(adapter);

        filterAllButton.setOnClickListener(v -> setFilter("All"));
        filterLostButton.setOnClickListener(v -> setFilter("Lost"));
        filterFoundButton.setOnClickListener(v -> setFilter("Found"));

        findViewById(R.id.addItemButton).setOnClickListener(v ->
                startActivity(new Intent(this, AddItemActivity.class)));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int st, int before, int count) { loadItems(); }
            @Override public void afterTextChanged(Editable e) {}
        });
        
        updateFilterUI();
        loadItems();
    }

    private void showCategoryDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Select Category")
                .setItems(categories, (dialog, which) -> {
                    currentCategory = categories[which];
                    categoryFilterText.setText(currentCategory);
                    loadItems();
                })
                .show();
    }

    private void showSortDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Sort Posts")
                .setItems(sortOptions, (dialog, which) -> {
                    currentSort = sortOptions[which];
                    sortFilterText.setText(currentSort);
                    loadItems();
                })
                .show();
    }

    private void setFilter(String filter) {
        currentFilter = filter;
        updateFilterUI();
        loadItems();
    }

    private void updateFilterUI() {
        int selectedBg = ContextCompat.getColor(this, R.color.primary_blue);
        int unselectedBg = ContextCompat.getColor(this, R.color.chip_unselected_bg);
        int selectedText = ContextCompat.getColor(this, android.R.color.white);
        int unselectedText = ContextCompat.getColor(this, R.color.chip_unselected_text);

        filterAllButton.setBackgroundTintList(ColorStateList.valueOf("All".equals(currentFilter) ? selectedBg : unselectedBg));
        filterAllButton.setTextColor("All".equals(currentFilter) ? selectedText : unselectedText);

        filterLostButton.setBackgroundTintList(ColorStateList.valueOf("Lost".equals(currentFilter) ? selectedBg : unselectedBg));
        filterLostButton.setTextColor("Lost".equals(currentFilter) ? selectedText : unselectedText);

        filterFoundButton.setBackgroundTintList(ColorStateList.valueOf("Found".equals(currentFilter) ? selectedBg : unselectedBg));
        filterFoundButton.setTextColor("Found".equals(currentFilter) ? selectedText : unselectedText);
    }

    private void loadItems() {
        String query = searchInput.getText() == null ? "" : searchInput.getText().toString();
        adapter.setItems(database.getItems(currentFilter, currentCategory, query, currentSort));
        emptyText.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override protected void onResume() {
        super.onResume();
        if (database != null && adapter != null) loadItems();
    }
}
