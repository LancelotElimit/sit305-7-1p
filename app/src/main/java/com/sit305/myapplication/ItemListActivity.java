package com.sit305.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ItemListActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ItemAdapter itemAdapter;
    private Spinner spinnerFilter;
    private TextView textViewEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_list);

        databaseHelper = new DatabaseHelper(this);
        spinnerFilter = findViewById(R.id.spinnerFilterCategory);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewItems);

        itemAdapter = new ItemAdapter(item -> {
            Intent intent = new Intent(ItemListActivity.this, ItemDetailActivity.class);
            intent.putExtra(ItemDetailActivity.EXTRA_ITEM_ID, item.getId());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(itemAdapter);

        List<String> filterOptions = new ArrayList<>();
        filterOptions.add(getString(R.string.all_categories));
        String[] categories = getResources().getStringArray(R.array.item_categories);
        for (String category : categories) {
            filterOptions.add(category);
        }

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filterOptions
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        findViewById(R.id.buttonApplyFilter).setOnClickListener(v -> loadItems());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        String selectedCategory = spinnerFilter.getSelectedItem().toString();
        List<LostFoundItem> items;

        // "All" loads every advert; otherwise we only request the selected category from SQLite.
        if (selectedCategory.equals(getString(R.string.all_categories))) {
            items = databaseHelper.getAllItems();
        } else {
            items = databaseHelper.getItemsByCategory(selectedCategory);
        }

        itemAdapter.setItems(items);
        textViewEmpty.setText(items.isEmpty() ? getString(R.string.no_items_message) : "");
    }
}
