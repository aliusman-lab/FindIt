package com.alilab.findit;

import android.app.AlertDialog;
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
    private ImageView favButton, editButton, deleteButton, shareButton;
    private int itemId = -1;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);
        database = new DatabaseHelper(this);
        
        itemId = getIntent().getIntExtra("item_id", -1);
        if (itemId == -1) { finish(); return; }

        database.addRecentlyViewed(itemId);

        findViewById(R.id.detailsBackButton).setOnClickListener(v -> finish());
        favButton = findViewById(R.id.detailsFavButton);
        shareButton = findViewById(R.id.detailsShareButton);
        editButton = findViewById(R.id.detailsEditButton);
        deleteButton = findViewById(R.id.detailsDeleteButton);

        loadItemDetails();

        favButton.setOnClickListener(v -> {
            database.toggleFavorite(itemId);
            loadItemDetails();
            Toast.makeText(this, item.favorite ? "Removed from favorites" : "Added to favorites", Toast.LENGTH_SHORT).show();
        });

        shareButton.setOnClickListener(v -> shareItem());

        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddItemActivity.class);
            intent.putExtra("edit_item_id", itemId);
            startActivity(intent);
        });

        deleteButton.setOnClickListener(v -> confirmDelete());

        findViewById(R.id.reportButton).setOnClickListener(v -> showReportDialog());
    }

    private void loadItemDetails() {
        item = database.getItem(itemId);
        if (item == null) { finish(); return; }

        ImageView image = findViewById(R.id.detailsImage);
        TextView title = findViewById(R.id.detailsTitle);
        TextView type = findViewById(R.id.detailsType);
        TextView categoryBadge = findViewById(R.id.detailsCategoryBadge);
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

        categoryBadge.setText(item.category != null ? item.category : "Others");

        if (item.resolved) {
            resolvedBadge.setVisibility(View.VISIBLE);
        } else {
            resolvedBadge.setVisibility(View.GONE);
        }

        if (item.favorite) {
            favButton.setImageResource(android.R.drawable.btn_star_big_on);
            favButton.setColorFilter(ContextCompat.getColor(this, R.color.accent_amber));
        } else {
            favButton.setImageResource(android.R.drawable.btn_star_big_off);
            favButton.clearColorFilter();
        }

        // Show edit & delete buttons since this is local app
        editButton.setVisibility(View.VISIBLE);
        deleteButton.setVisibility(View.VISIBLE);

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
            loadItemDetails();
        });
    }

    private void shareItem() {
        if (item == null) return;
        String shareText = "FindIt Alert!\n" +
                "Type: " + item.type.toUpperCase() + " (" + item.category + ")\n" +
                "Title: " + item.title + "\n" +
                "Location: " + item.location + "\n" +
                "Date: " + item.date + "\n" +
                "Contact: " + item.contact + "\n\n" +
                "Description: " + item.description;

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "FindIt: " + item.title);
        intent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(intent, "Share Item via"));
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Post")
                .setMessage("Are you sure you want to delete this post? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    database.deleteItem(itemId);
                    Toast.makeText(this, "Post deleted successfully.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showReportDialog() {
        String[] reasons = {"Incorrect information", "Duplicate post", "Suspicious post", "Other"};
        new AlertDialog.Builder(this)
                .setTitle("Report Post")
                .setItems(reasons, (dialog, which) -> {
                    String reason = reasons[which];
                    database.addReport(itemId, reason);
                    Toast.makeText(this, "Report submitted. Thank you!", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override protected void onResume() {
        super.onResume();
        if (database != null) {
            loadItemDetails();
        }
    }
}
