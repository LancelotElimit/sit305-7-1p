package com.sit305.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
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
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.gms.tasks.Task;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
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
    private FusedLocationProviderClient fusedLocationProviderClient;
    private Double selectedLatitude;
    private Double selectedLongitude;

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

    private final ActivityResultLauncher<Intent> placesLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Place place = Autocomplete.getPlaceFromIntent(result.getData());
                    updateSelectedLocation(
                            place.getAddress(),
                            place.getLatLng() != null ? place.getLatLng().latitude : null,
                            place.getLatLng() != null ? place.getLatLng().longitude : null
                    );
                }
            });

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    fetchCurrentLocation();
                } else {
                    Toast.makeText(this, R.string.location_permission_denied, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        databaseHelper = new DatabaseHelper(this);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        radioGroupType = findViewById(R.id.radioGroupType);
        editTextName = findViewById(R.id.editTextItemName);
        editTextPhone = findViewById(R.id.editTextPhoneNumber);
        editTextDescription = findViewById(R.id.editTextDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        editTextLocation = findViewById(R.id.editTextLocation);
        imageViewPreview = findViewById(R.id.imageViewPreview);
        Button buttonSelectImage = findViewById(R.id.buttonSelectImage);
        Button buttonGetCurrentLocation = findViewById(R.id.buttonGetCurrentLocation);
        Button buttonSave = findViewById(R.id.buttonSaveAdvert);

        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), getString(R.string.google_maps_api_key));
        }

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.item_categories,
                android.R.layout.simple_spinner_item
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        editTextLocation.setInputType(InputType.TYPE_NULL);
        editTextLocation.setFocusable(false);
        editTextLocation.setOnClickListener(v -> openPlacesAutocomplete());

        buttonSelectImage.setOnClickListener(v ->
                imagePickerLauncher.launch(new String[]{"image/*"}));

        buttonGetCurrentLocation.setOnClickListener(v -> requestCurrentLocation());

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
                || selectedLatitude == null
                || selectedLongitude == null
                || selectedImageUri == null) {
            Toast.makeText(this, R.string.validation_message, Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedTypeButton = findViewById(selectedTypeId);
        String type = selectedTypeButton.getText().toString();

        // The timestamp is still created automatically so the advert keeps its original workflow.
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
                selectedImageUri.toString(),
                selectedLatitude,
                selectedLongitude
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

    private void openPlacesAutocomplete() {
        List<Place.Field> fields = Arrays.asList(
                Place.Field.ADDRESS,
                Place.Field.LAT_LNG,
                Place.Field.NAME
        );
        Intent intent = new Autocomplete.IntentBuilder(
                AutocompleteActivityMode.FULLSCREEN,
                fields
        ).build(this);
        placesLauncher.launch(intent);
    }

    private void requestCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fetchCurrentLocation();
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void fetchCurrentLocation() {
        // Ask for a fresh location first because the emulator often has no usable last known location.
        @SuppressWarnings("MissingPermission")
        Task<android.location.Location> currentLocationTask = fusedLocationProviderClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                new CancellationTokenSource().getToken()
        );
        currentLocationTask.addOnSuccessListener(location -> {
            if (location == null) {
                fetchLastKnownLocation();
                return;
            }

            String addressText = getAddressFromCoordinates(location.getLatitude(), location.getLongitude());
            updateSelectedLocation(addressText, location.getLatitude(), location.getLongitude());
        }).addOnFailureListener(exception -> fetchLastKnownLocation());
    }

    private void fetchLastKnownLocation() {
        @SuppressWarnings("MissingPermission")
        Task<android.location.Location> locationTask = fusedLocationProviderClient.getLastLocation();
        locationTask.addOnSuccessListener(location -> {
            if (location == null) {
                Toast.makeText(this, R.string.location_unavailable_message, Toast.LENGTH_SHORT).show();
                return;
            }

            String addressText = getAddressFromCoordinates(location.getLatitude(), location.getLongitude());
            updateSelectedLocation(addressText, location.getLatitude(), location.getLongitude());
        }).addOnFailureListener(exception ->
                Toast.makeText(this, R.string.location_unavailable_message, Toast.LENGTH_SHORT).show());
    }

    private String getAddressFromCoordinates(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                if (address.getAddressLine(0) != null) {
                    return address.getAddressLine(0);
                }
            }
        } catch (IOException ignored) {
            // If reverse geocoding fails, we still save the coordinates and show a coordinate label.
        }
        return getString(R.string.coordinate_location_format, latitude, longitude);
    }

    private void updateSelectedLocation(String locationText, Double latitude, Double longitude) {
        editTextLocation.setText(locationText);
        selectedLatitude = latitude;
        selectedLongitude = longitude;
    }
}
