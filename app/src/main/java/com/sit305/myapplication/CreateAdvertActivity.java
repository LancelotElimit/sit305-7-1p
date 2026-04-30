package com.sit305.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateAdvertActivity extends AppCompatActivity {

    private RadioGroup radioGroupType;
    private EditText editTextName;
    private EditText editTextPhone;
    private EditText editTextDescription;
    private Spinner spinnerCategory;
    private EditText editTextLocation;
    private ImageView imageViewPreview;
    private Uri selectedImageUri;
    private DatabaseHelper databaseHelper;

    private final ActivityResultLauncher<String[]> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    getContentResolver().takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                    imageViewPreview.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        databaseHelper = new DatabaseHelper(this);

        radioGroupType = findViewById(R.id.radioGroupType);
        editTextName = findViewById(R.id.editTextItemName);
        editTextPhone = findViewById(R.id.editTextPhoneNumber);
        editTextDescription = findViewById(R.id.editTextDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        editTextLocation = findViewById(R.id.editTextLocation);
        imageViewPreview = findViewById(R.id.imageViewPreview);
        Button buttonSelectImage = findViewById(R.id.buttonSelectImage);
        Button buttonSave = findViewById(R.id.buttonSaveAdvert);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.item_categories,
                android.R.layout.simple_spinner_item
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        buttonSelectImage.setOnClickListener(v ->
                imagePickerLauncher.launch(new String[]{"image/*"}));

        buttonSave.setOnClickListener(v -> saveAdvert());
    }

    private void saveAdvert() {
        int selectedTypeId = radioGroupType.getCheckedRadioButtonId();
        String name = editTextName.getText().toString().trim();
        String phone = editTextPhone.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String location = editTextLocation.getText().toString().trim();

        if (selectedTypeId == -1
                || name.isEmpty()
                || phone.isEmpty()
                || description.isEmpty()
                || location.isEmpty()
                || selectedImageUri == null) {
            Toast.makeText(this, R.string.validation_message, Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedTypeButton = findViewById(selectedTypeId);
        String type = selectedTypeButton.getText().toString();


        String dateTime = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());

        boolean inserted = databaseHelper.insertItem(
                type,
                name,
                phone,
                description,
                category,
                dateTime,
                location,
                selectedImageUri.toString()
        );

        if (inserted) {
            Toast.makeText(this, R.string.save_success_message, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, ItemListActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, R.string.save_error_message, Toast.LENGTH_SHORT).show();
        }
    }
}
