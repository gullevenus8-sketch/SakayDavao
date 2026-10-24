package com.example.sakaydabaw;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;
import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.PolylineOptions;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.location.LocationComponent;
import org.maplibre.android.location.LocationComponentActivationOptions;
import org.maplibre.android.location.modes.CameraMode;
import org.maplibre.android.location.modes.RenderMode;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class MapActivity extends AppCompatActivity {

    private static final String STYLE_URL = "https://tiles.openfreemap.org/styles/liberty";
    private static final LatLng DAVAO_CITY = new LatLng(7.0707, 125.6087);

    // Geographical bounding box restricting map movement to Greater Davao City
    private static final LatLngBounds DAVAO_BOUNDS = new LatLngBounds.Builder()
            .include(new LatLng(6.8500, 125.3000)) // South-West Davao
            .include(new LatLng(7.3500, 125.8000)) // North-East Davao
            .build();

    private static final int LOCATION_REQUEST = 100;

    private MapView mapView;
    private MapLibreMap mapLibreMap;
    private ProgressBar progressBar;
    private Style loadedStyle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MapLibre.getInstance(this); // must come before setContentView
        setContentView(R.layout.activity_map);

        mapView = findViewById(R.id.mapView);
        progressBar = findViewById(R.id.progressBar);
        ImageButton btnLocate = findViewById(R.id.btnLocate);
        EditText etSearch = findViewById(R.id.etSearch);

        mapView.onCreate(savedInstanceState);

        btnLocate.setOnClickListener(v -> recenterToDavao());

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = etSearch.getText().toString().trim();
                if (!query.isEmpty()) searchPlace(query);
                return true;
            }
            return false;
        });

        if (!isOnline()) {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, R.string.no_internet, Toast.LENGTH_LONG).show();
        }

        mapView.addOnDidFailLoadingMapListener(msg -> runOnUiThread(() -> {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, getString(R.string.map_failed, msg),
                    Toast.LENGTH_LONG).show();
        }));

        mapView.getMapAsync(map -> {
            mapLibreMap = map;
            mapLibreMap.setStyle(new Style.Builder().fromUri(STYLE_URL), style -> {
                loadedStyle = style;
                progressBar.setVisibility(View.GONE);

                // Set initial camera target centered directly on Davao City
                mapLibreMap.setCameraPosition(new CameraPosition.Builder()
                        .target(DAVAO_CITY)
                        .zoom(13.5)
                        .build());

                // Lock camera pan bounds strictly inside Davao City region
                mapLibreMap.setLatLngBoundsForCameraTarget(DAVAO_BOUNDS);
                mapLibreMap.setMinZoomPreference(11.0); // Prevents zooming out too far

                enableLocation();
            });
        });
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    private void enableLocation() {
        if (mapLibreMap == null || loadedStyle == null) return;

        if (!hasLocationPermission()) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_REQUEST);
            return;
        }

        LocationComponent lc = mapLibreMap.getLocationComponent();
        if (!lc.isLocationComponentActivated()) {
            lc.activateLocationComponent(
                    LocationComponentActivationOptions.builder(this, loadedStyle).build());
        }
        lc.setLocationComponentEnabled(true);

        // Use CameraMode.NONE so the camera does not auto-fly to Mountain View / US emulator coordinates
        lc.setCameraMode(CameraMode.NONE);
        lc.setRenderMode(RenderMode.COMPASS);
    }

    /**
     * Recenter camera back to Davao City position
     */
    private void recenterToDavao() {
        if (mapLibreMap != null) {
            mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(DAVAO_CITY, 14.0));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableLocation();
            } else {
                Toast.makeText(this, R.string.location_denied, Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * API 2: Nominatim OSM Search - Strictly restricted to Davao City
     */
    private void searchPlace(String query) {
        new Thread(() -> {
            try {
                // Force append ", Davao City" to limit queries exclusively within Davao
                String searchQuery = query.toLowerCase().contains("davao") ? query : query + ", Davao City";
                String q = URLEncoder.encode(searchQuery, "UTF-8");

                URL url = new URL("https://nominatim.openstreetmap.org/search?q="
                        + q + "&format=json&limit=1&countrycodes=ph");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "SakayDabaw/1.0 (student project)");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                JSONArray results = new JSONArray(sb.toString());
                if (results.length() == 0) {
                    runOnUiThread(() -> Toast.makeText(this,
                            "Place not found in Davao City", Toast.LENGTH_SHORT).show());
                    return;
                }

                JSONObject first = results.getJSONObject(0);
                LatLng target = new LatLng(
                        Double.parseDouble(first.getString("lat")),
                        Double.parseDouble(first.getString("lon")));

                // Verify if target location is within Davao bounds
                if (!DAVAO_BOUNDS.contains(target)) {
                    runOnUiThread(() -> Toast.makeText(this,
                            "Location is outside Davao City bounds", Toast.LENGTH_SHORT).show());
                    return;
                }

                // API 3: Draw driving route using OpenRouteService from Davao center to target
                drawRoute(DAVAO_CITY, target);

                runOnUiThread(() -> {
                    if (mapLibreMap != null) {
                        mapLibreMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(target, 16.0));
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        R.string.search_error, Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    /**
     * API 3: OpenRouteService directions API to draw polyline path
     */
    private void drawRoute(LatLng start, LatLng destination) {
        new Thread(() -> {
            try {
                String urlString = "https://api.openrouteservice.org/v2/directions/driving-car?api_key=5b3ce3597851110001cf6248c8bfa30a0d4c4f31b5c468e82efea077"
                        + "&start=" + start.getLongitude() + "," + start.getLatitude()
                        + "&end=" + destination.getLongitude() + "," + destination.getLatitude();

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json, application/geo+json");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(sb.toString());
                JSONArray coordinates = json.getJSONArray("features")
                        .getJSONObject(0).getJSONObject("geometry")
                        .getJSONArray("coordinates");

                List<LatLng> routePoints = new ArrayList<>();
                for (int i = 0; i < coordinates.length(); i++) {
                    JSONArray coord = coordinates.getJSONArray(i);
                    routePoints.add(new LatLng(coord.getDouble(1), coord.getDouble(0)));
                }

                runOnUiThread(() -> {
                    if (mapLibreMap != null) {
                        mapLibreMap.addPolyline(new PolylineOptions()
                                .addAll(routePoints)
                                .color(Color.parseColor("#34A853"))
                                .width(5f));
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return caps != null
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    @Override protected void onStart()   { super.onStart();   mapView.onStart(); }
    @Override protected void onResume()  { super.onResume();  mapView.onResume(); }
    @Override protected void onPause()   { super.onPause();   mapView.onPause(); }
    @Override protected void onStop()    { super.onStop();    mapView.onStop(); }
    @Override public void onLowMemory()  { super.onLowMemory(); mapView.onLowMemory(); }
    @Override protected void onDestroy() { super.onDestroy(); mapView.onDestroy(); }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
}