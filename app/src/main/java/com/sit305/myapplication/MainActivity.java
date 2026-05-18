package com.sit305.myapplication;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button createAdvertButton = findViewById(R.id.buttonCreateAdvert);
        Button showItemsButton = findViewById(R.id.buttonShowItems);
        Button showMapButton = findViewById(R.id.buttonShowMap);

        createAdvertButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CreateAdvertActivity.class)));

        showItemsButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ItemListActivity.class)));

        showMapButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MapActivity.class)));
    }
}
