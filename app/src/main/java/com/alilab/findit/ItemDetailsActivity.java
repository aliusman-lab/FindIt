package com.alilab.findit;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.alilab.findit.data.DatabaseHelper;
import com.alilab.findit.model.Item;

public class ItemDetailsActivity extends AppCompatActivity {
    private DatabaseHelper database;
    private Item item;
    private MaterialButton resolveButton;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);
        database = new DatabaseHelper(this);
        findViewById(R.id.detailsBackButton).setOnClickListener(v -> finish());
        int id = getIntent().getIntExtra("item_id", -1);
        item = database.getItem(id);
        if (item == null) { finish(); return; }

        ImageView image = findViewById(R.id.detailsImage);
        TextView title = findViewById(R.id.detailsTitle);
        TextView type = findViewById(R.id.detailsType);
        TextView resolvedBadge = findViewById(R.id.detailsResolvedBadge);
        TextView description = findViewById(R.id.detailsDescription);
        TextView location = findViewById(R.id.detailsLocation);
        TextView date = findViewById(R.id.detailsDate);
        TextView contact = findViewById(R.id.detailsContact);
        resolveButton = findViewById(R.id.resolveButton);

        title.setText(item.title);
        
        if ("Found".equalsIgnoreCase(item.type)) {
            type.setText("FOUND");
            type.setBackgroundResource(R.drawable.bg_badge_found);
            type.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
        } else {
            type.setText("LOST");
            type.setBackgroundResource(R.drawable.bg_badge_lost);
            type.setTextColor(ContextCompat.getColor(this, R.color.lost_orange));
        }

        if (item.resolved) {
            resolvedBadge.setVisibility(View.VISIBLE);
        } else {
            resolvedBadge.setVisibility(View.GONE);
        }

        description.setText(item.description == null || item.description.isEmpty() ? "No description provided." : item.description);
        location.setText(item.location);
        date.setText(item.date);
        contact.setText(item.contact);

        if (item.imageUri != null && !item.imageUri.isEmpty()) {
            Glide.with(this).load(Uri.parse(item.imageUri)).placeholder(R.drawable.image_placeholder).into(image);
        } else image.setImageResource(R.drawable.image_placeholder);

        findViewById(R.id.contactButton).setOnClickListener(v -> {
            String phone = item.contact.replaceAll("[^0-9+]", "");
            if (phone.isEmpty()) Toast.makeText(this, "No valid phone number.", Toast.LENGTH_SHORT).show();
            else startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone)));
        });

        resolveButton.setEnabled(!item.resolved);
        if (item.resolved) {
            resolveButton.setText("Item Resolved ✓");
            resolveButton.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_muted)));
            resolveButton.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
        } else {
            resolveButton.setText("Mark as Resolved");
        }

        resolveButton.setOnClickListener(v -> {
            database.markResolved(item.id);
            Toast.makeText(this, "Item marked as resolved.", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
