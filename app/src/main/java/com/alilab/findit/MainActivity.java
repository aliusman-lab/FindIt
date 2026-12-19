package com.alilab.findit;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.alilab.findit.adapter.ItemAdapter;
import com.alilab.findit.data.DatabaseHelper;
import com.alilab.findit.model.Item;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper database;
    private ItemAdapter adapter;
    private TextInputEditText searchInput;
    private TextView emptyText;
    private String currentFilter = "All";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        database = new DatabaseHelper(this);
        searchInput = findViewById(R.id.searchInput);
        emptyText = findViewById(R.id.emptyText);

        RecyclerView recycler = findViewById(R.id.itemsRecyclerView);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(item -> {
            Intent intent = new Intent(this, ItemDetailsActivity.class);
            intent.putExtra("item_id", item.id);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        MaterialButton all = findViewById(R.id.filterAll);
        MaterialButton lost = findViewById(R.id.filterLost);
        MaterialButton found = findViewById(R.id.filterFound);
        all.setOnClickListener(v -> setFilter("All"));
        lost.setOnClickListener(v -> setFilter("Lost"));
        found.setOnClickListener(v -> setFilter("Found"));

        findViewById(R.id.addItemButton).setOnClickListener(v ->
                startActivity(new Intent(this, AddItemActivity.class)));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int st, int before, int count) { loadItems(); }
            @Override public void afterTextChanged(Editable e) {}
        });
        loadItems();
    }

    private void setFilter(String filter) {
        currentFilter = filter;
        loadItems();
    }

    private void loadItems() {
        String query = searchInput.getText() == null ? "" : searchInput.getText().toString();
        adapter.setItems(database.getItems(currentFilter, query));
        emptyText.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override protected void onResume() {
        super.onResume();
        if (database != null && adapter != null) loadItems();
    }
}
