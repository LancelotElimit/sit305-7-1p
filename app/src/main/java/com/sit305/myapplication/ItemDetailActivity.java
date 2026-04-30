package com.sit305.myapplication;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ItemDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "item_id";

    private DatabaseHelper databaseHelper;
    private int itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        databaseHelper = new DatabaseHelper(this);
        itemId = getIntent().getIntExtra(EXTRA_ITEM_ID, -1);

        TextView textViewType = findViewById(R.id.detailType);
        TextView textViewName = findViewById(R.id.detailName);
        TextView textViewPhone = findViewById(R.id.detailPhone);
        TextView textViewDescription = findViewById(R.id.detailDescription);
        TextView textViewCategory = findViewById(R.id.detailCategory);
        TextView textViewDateTime = findViewById(R.id.detailDateTime);
        TextView textViewLocation = findViewById(R.id.detailLocation);
        ImageView imageView = findViewById(R.id.detailImage);
        Button buttonRemove = findViewById(R.id.buttonRemove);

        LostFoundItem item = databaseHelper.getItemById(itemId);
        if (item == null) {
            Toast.makeText(this, R.string.item_not_found_message, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        textViewType.setText(getString(R.string.detail_value_format, item.getType()));
        textViewName.setText(getString(R.string.detail_value_format, item.getName()));
        textViewPhone.setText(getString(R.string.detail_value_format, item.getPhone()));
        textViewDescription.setText(getString(R.string.detail_value_format, item.getDescription()));
        textViewCategory.setText(getString(R.string.detail_value_format, item.getCategory()));
        textViewDateTime.setText(getString(R.string.detail_value_format, item.getDateTime()));
        textViewLocation.setText(getString(R.string.detail_value_format, item.getLocation()));

        try {
            imageView.setImageURI(Uri.parse(item.getImageUri()));
        } catch (Exception exception) {
            imageView.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        buttonRemove.setOnClickListener(v -> {
            boolean deleted = databaseHelper.deleteItem(itemId);
            if (deleted) {
                Toast.makeText(this, R.string.remove_success_message, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.remove_error_message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
