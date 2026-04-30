package com.sit305.myapplication;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(LostFoundItem item);
    }

    private final List<LostFoundItem> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public ItemAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<LostFoundItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lost_found, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        LostFoundItem item = items.get(position);
        holder.textViewName.setText(item.getName());
        holder.textViewType.setText(item.getType());
        holder.textViewCategory.setText(item.getCategory());
        holder.textViewDateTime.setText(item.getDateTime());
        holder.textViewLocation.setText(item.getLocation());

        try {
            holder.imageViewItem.setImageURI(Uri.parse(item.getImageUri()));
        } catch (Exception exception) {
            holder.imageViewItem.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewName;
        private final TextView textViewType;
        private final TextView textViewCategory;
        private final TextView textViewDateTime;
        private final TextView textViewLocation;
        private final ImageView imageViewItem;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewItemName);
            textViewType = itemView.findViewById(R.id.textViewItemType);
            textViewCategory = itemView.findViewById(R.id.textViewItemCategory);
            textViewDateTime = itemView.findViewById(R.id.textViewItemDateTime);
            textViewLocation = itemView.findViewById(R.id.textViewItemLocation);
            imageViewItem = itemView.findViewById(R.id.imageViewItemPreview);
        }
    }
}
