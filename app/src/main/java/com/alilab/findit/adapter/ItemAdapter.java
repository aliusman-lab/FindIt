package com.alilab.findit.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.alilab.findit.R;
import com.alilab.findit.model.Item;
import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {
    public interface OnItemClickListener { void onItemClick(Item item); }
    private final List<Item> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public ItemAdapter(OnItemClickListener listener) { this.listener = listener; }

    public void setItems(List<Item> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_item, parent, false);
        return new ItemViewHolder(view);
    }

    @Override public void onBindViewHolder(@NonNull ItemViewHolder h, int position) {
        Item item = items.get(position);
        Context ctx = h.itemView.getContext();
        h.title.setText(item.title);
        h.location.setText("📍 " + item.location + (item.date != null && !item.date.isEmpty() ? " • " + item.date : ""));
        
        if (item.resolved) {
            h.type.setText("RESOLVED");
            h.type.setBackgroundResource(R.drawable.bg_badge_resolved);
            h.type.setTextColor(ContextCompat.getColor(ctx, R.color.success_green));
            h.status.setText("Resolved");
            h.status.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
        } else if ("Found".equalsIgnoreCase(item.type)) {
            h.type.setText("FOUND");
            h.type.setBackgroundResource(R.drawable.bg_badge_found);
            h.type.setTextColor(ContextCompat.getColor(ctx, R.color.primary_blue));
            h.status.setText("Details →");
            h.status.setTextColor(ContextCompat.getColor(ctx, R.color.primary_blue));
        } else {
            h.type.setText("LOST");
            h.type.setBackgroundResource(R.drawable.bg_badge_lost);
            h.type.setTextColor(ContextCompat.getColor(ctx, R.color.lost_orange));
            h.status.setText("Details →");
            h.status.setTextColor(ContextCompat.getColor(ctx, R.color.primary_blue));
        }

        if (item.imageUri != null && !item.imageUri.isEmpty()) {
            Glide.with(h.image).load(Uri.parse(item.imageUri))
                    .placeholder(R.drawable.image_placeholder)
                    .error(R.drawable.image_placeholder).centerCrop().into(h.image);
        } else h.image.setImageResource(R.drawable.image_placeholder);
        
        h.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override public int getItemCount() { return items.size(); }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, location, type, status;
        ItemViewHolder(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.itemImage);
            title = v.findViewById(R.id.itemTitle);
            location = v.findViewById(R.id.itemLocation);
            type = v.findViewById(R.id.itemType);
            status = v.findViewById(R.id.itemStatus);
        }
    }
}
