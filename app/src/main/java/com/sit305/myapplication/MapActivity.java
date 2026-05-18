package com.sit305.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private DatabaseHelper databaseHelper;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private EditText editTextRadius;
    private Location currentLocation;

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    loadCurrentLocationAndMarkers();
                } else {
                    Toast.makeText(this, R.string.location_permission_denied, Toast.LENGTH_SHORT).show();
                    showAllMarkersWithoutRadiusFilter();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        databaseHelper = new DatabaseHelper(this);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        editTextRadius = findViewById(R.id.editTextRadius);
        Button buttonSearchRadius = findViewById(R.id.buttonSearchRadius);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        buttonSearchRadius.setOnClickListener(v -> loadCurrentLocationAndMarkers());
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        loadCurrentLocationAndMarkers();
    }

    private void loadCurrentLocationAndMarkers() {
        if (googleMap == null) {
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            // Enable the blue location dot when permission is available.
            @SuppressWarnings("MissingPermission")
            GoogleMap map = googleMap;
            map.setMyLocationEnabled(true);
            fetchCurrentLocationForMap();
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void fetchCurrentLocationForMap() {
        // Ask for a fresh location first because getLastLocation() is often null on the emulator.
        @SuppressWarnings("MissingPermission")
        com.google.android.gms.tasks.Task<Location> currentLocationTask =
                fusedLocationProviderClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        new CancellationTokenSource().getToken()
                );
        currentLocationTask.addOnSuccessListener(location -> {
            currentLocation = location;
            if (currentLocation == null) {
                fetchLastKnownLocationForMap();
                return;
            }

            drawMarkersWithRadius();
        }).addOnFailureListener(exception -> fetchLastKnownLocationForMap());
    }

    private void fetchLastKnownLocationForMap() {
        @SuppressWarnings("MissingPermission")
        com.google.android.gms.tasks.Task<Location> task = fusedLocationProviderClient.getLastLocation();
        task.addOnSuccessListener(location -> {
            currentLocation = location;
            if (currentLocation == null) {
                Toast.makeText(this, R.string.location_unavailable_map_message, Toast.LENGTH_SHORT).show();
                showAllMarkersWithoutRadiusFilter();
                return;
            }

            drawMarkersWithRadius();
        }).addOnFailureListener(exception -> {
            Toast.makeText(this, R.string.location_unavailable_map_message, Toast.LENGTH_SHORT).show();
            showAllMarkersWithoutRadiusFilter();
        });
    }

    private void drawMarkersWithRadius() {
        googleMap.clear();
        List<LostFoundItem> items = databaseHelper.getAllItems();
        double radiusKm = getRadiusInKm();
        boolean markerAdded = false;

        LatLng currentLatLng = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());
        googleMap.addMarker(new MarkerOptions()
                .position(currentLatLng)
                .title(getString(R.string.you_are_here))
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 12f));

        for (LostFoundItem item : items) {
            if (item.getLatitude() == null || item.getLongitude() == null) {
                continue;
            }

            float[] results = new float[1];
            Location.distanceBetween(
                    currentLocation.getLatitude(),
                    currentLocation.getLongitude(),
                    item.getLatitude(),
                    item.getLongitude(),
                    results
            );

            double distanceKm = results[0] / 1000.0;
            if (distanceKm <= radiusKm) {
                LatLng advertLocation = new LatLng(item.getLatitude(), item.getLongitude());
                googleMap.addMarker(new MarkerOptions()
                        .position(advertLocation)
                        .title(item.getName())
                        .snippet(item.getType() + " - " + item.getLocation()));
                markerAdded = true;
            }
        }

        if (!markerAdded) {
            Toast.makeText(this, R.string.no_items_in_radius_message, Toast.LENGTH_SHORT).show();
        }
    }

    private void showAllMarkersWithoutRadiusFilter() {
        if (googleMap == null) {
            return;
        }

        googleMap.clear();
        List<LostFoundItem> items = databaseHelper.getAllItems();
        LatLng firstMarker = null;
        int addedCount = 0;

        for (LostFoundItem item : items) {
            if (item.getLatitude() == null || item.getLongitude() == null) {
                continue;
            }

            LatLng advertLocation = new LatLng(item.getLatitude(), item.getLongitude());
            googleMap.addMarker(new MarkerOptions()
                    .position(advertLocation)
                    .title(item.getName())
                    .snippet(item.getType() + " - " + item.getLocation()));
            if (firstMarker == null) {
                firstMarker = advertLocation;
            }
            addedCount++;
        }

        if (firstMarker != null) {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(firstMarker, 10f));
        }

        if (addedCount == 0) {
            Toast.makeText(this, R.string.no_map_items_message, Toast.LENGTH_SHORT).show();
        }
    }

    private double getRadiusInKm() {
        String radiusText = editTextRadius.getText().toString().trim();
        if (radiusText.isEmpty()) {
            return 5.0;
        }

        try {
            double radius = Double.parseDouble(radiusText);
            return radius > 0 ? radius : 5.0;
        } catch (NumberFormatException exception) {
            Toast.makeText(this, R.string.invalid_radius_message, Toast.LENGTH_SHORT).show();
            return 5.0;
        }
    }
}
