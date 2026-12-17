package com.example.sakaydabaw;

import android.Manifest;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONArray;
import org.json.JSONObject;
import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.Marker;
import org.maplibre.android.annotations.MarkerOptions;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DriverMapView extends AppCompatActivity {

    private static final String STYLE_URL = "https://tiles.openfreemap.org/styles/bright";
    private static final String ORS_API_KEY = "5b3ce3597851110001cf6248c8bfa30a0d4c4f31b5c468e82efea077";
    private static final LatLng DAVAO_CITY = new LatLng(7.0707, 125.6087);

    private static final LatLngBounds DAVAO_BOUNDS = new LatLngBounds.Builder()
            .include(new LatLng(6.8500, 125.3000))
            .include(new LatLng(7.3500, 125.8000))
            .build();

    private static final int LOCATION_REQUEST = 100;

    private MapView mapView;
    private MapLibreMap mapLibreMap;
    private ProgressBar progressBar;
    private Style loadedStyle;
    private LocationComponent locationComponent;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private DatabaseReference activeRideRef;
    private ValueEventListener rideListener;

    // Route helpers for each type of line on the map
    private final MapLibreRouteHelper activeRideRouteHelper = new MapLibreRouteHelper();
    private final MapLibreRouteHelper liveSyncRouteHelper = new MapLibreRouteHelper();
    private final MapLibreRouteHelper searchRouteHelper = new MapLibreRouteHelper();

    private Marker pickupMarker;
    private Marker dropoffMarker;
    private Marker driverMarker;
    private Marker customerMarker;

    private ValueAnimator driverAnimator;
    private ValueAnimator customerAnimator;

    private boolean hasCenteredOnDriverGps = false;
    private boolean hasFittedInitialPairBounds = false;
    private boolean hasShownInitialTrack = false;
    private LatLng lastObservedCustomerPos;
    private LatLng lastRouteStart;
    private LatLng lastRouteEnd;

    private String rideId = "demo_ride_01";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MapLibre.getInstance(this);
        setContentView(R.layout.driver_map);

        String extraRideId = getIntent().getStringExtra("RIDE_ID");
        if (extraRideId != null && !extraRideId.isEmpty()) {
            rideId = extraRideId;
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        activeRideRef = FirebaseDatabase.getInstance().getReference("ActiveRides").child(rideId);

        mapView = findViewById(R.id.mapView);
        progressBar = findViewById(R.id.progressBar);

        Button btnReturnHome = findViewById(R.id.btnReturnHome);
        ImageButton btnLocate = findViewById(R.id.btnLocate);

        EditText etSearch = findViewById(R.id.etSearch);
        if (etSearch != null) {
            etSearch.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                    String query = etSearch.getText().toString().trim();
                    if (!query.isEmpty()) {
                        searchPlace(query);
                    }
                    return true;
                }
                return false;
            });
        }

        mapView.onCreate(savedInstanceState);

        if (btnReturnHome != null) btnReturnHome.setOnClickListener(v -> finish());
        if (btnLocate != null) btnLocate.setOnClickListener(v -> recenterToDriverGps());

        mapView.getMapAsync(map -> {
            mapLibreMap = map;
            mapLibreMap.setStyle(new Style.Builder().fromUri(STYLE_URL), style -> {
                loadedStyle = style;
                if (progressBar != null) progressBar.setVisibility(View.GONE);

                mapLibreMap.setCameraPosition(new CameraPosition.Builder()
                        .target(DAVAO_CITY)
                        .zoom(13.5)
                        .build());

                mapLibreMap.setLatLngBoundsForCameraTarget(DAVAO_BOUNDS);
                mapLibreMap.setMinZoomPreference(11.0);

                enableLiveLocationTracking();
                observeLiveRideSync();

                if (!hasShownInitialTrack
                        && getIntent().hasExtra("EXTRA_PICKUP_LAT")
                        && getIntent().hasExtra("EXTRA_DROPOFF_LAT")) {
                    hasShownInitialTrack = true;
                    double pLat = getIntent().getDoubleExtra("EXTRA_PICKUP_LAT", 0.0);
                    double pLng = getIntent().getDoubleExtra("EXTRA_PICKUP_LNG", 0.0);
                    double dLat = getIntent().getDoubleExtra("EXTRA_DROPOFF_LAT", 0.0);
                    double dLng = getIntent().getDoubleExtra("EXTRA_DROPOFF_LNG", 0.0);

                    if (pLat != 0.0 && pLng != 0.0 && dLat != 0.0 && dLng != 0.0) {
                        showRideTrack(new LatLng(pLat, pLng), new LatLng(dLat, dLng));
                    }
                }
            });
        });
    }

    @SuppressLint("MissingPermission")
    private void enableLiveLocationTracking() {
        if (mapLibreMap == null || loadedStyle == null) return;

        if (!hasLocationPermission()) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_REQUEST);
            return;
        }

        locationComponent = mapLibreMap.getLocationComponent();

        if (!locationComponent.isLocationComponentActivated()) {
            locationComponent.activateLocationComponent(
                    LocationComponentActivationOptions.builder(this, loadedStyle).build());
        }

        locationComponent.setLocationComponentEnabled(true);
        locationComponent.setCameraMode(CameraMode.NONE);
        locationComponent.setRenderMode(RenderMode.COMPASS);

        fusedLocationClient.getLastLocation().addOnSuccessListener(loc -> {
            if (loc != null) {
                publishDriverLocation(loc);
                if (!hasCenteredOnDriverGps && mapLibreMap != null) {
                    LatLng pos = new LatLng(loc.getLatitude(), loc.getLongitude());
                    if (DAVAO_BOUNDS.contains(pos)) {
                        hasCenteredOnDriverGps = true;
                        mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 16.0));
                    }
                }
            }
        });

        startPublishingDriverLocation();
    }

    @SuppressLint("MissingPermission")
    private void startPublishingDriverLocation() {
        if (!hasLocationPermission() || locationCallback != null) return;

        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1500)
                .setMinUpdateIntervalMillis(1000)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location loc = locationResult.getLastLocation();
                if (loc == null) return;

                if (locationComponent != null
                        && locationComponent.isLocationComponentActivated()
                        && locationComponent.isLocationComponentEnabled()) {
                    locationComponent.forceLocationUpdate(loc);
                }

                publishDriverLocation(loc);

                if (!hasCenteredOnDriverGps && mapLibreMap != null) {
                    LatLng pos = new LatLng(loc.getLatitude(), loc.getLongitude());
                    if (DAVAO_BOUNDS.contains(pos)) {
                        hasCenteredOnDriverGps = true;
                        mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 16.0));
                    }
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper());
    }

    private void publishDriverLocation(@NonNull Location loc) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("driverLat", loc.getLatitude());
        updates.put("driverLng", loc.getLongitude());
        updates.put("updatedAt", System.currentTimeMillis());
        activeRideRef.updateChildren(updates);
    }

    private void observeLiveRideSync() {
        if (rideListener != null) return;

        rideListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (mapLibreMap == null || !snapshot.exists()) return;

                Double dLat = snapshot.child("driverLat").getValue(Double.class);
                Double dLng = snapshot.child("driverLng").getValue(Double.class);
                Double cLat = snapshot.child("customerLat").getValue(Double.class);
                Double cLng = snapshot.child("customerLng").getValue(Double.class);

                LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
                int markersPlaced = 0;
                LatLng driverPos = null;
                LatLng customerPos = null;

                if (dLat != null && dLng != null) {
                    driverPos = new LatLng(dLat, dLng);
                    if (driverMarker == null) {
                        driverMarker = mapLibreMap.addMarker(new MarkerOptions()
                                .position(driverPos)
                                .setTitle("Driver (You)"));
                    } else {
                        animateMarkerTo(driverMarker, driverPos, true);
                    }
                    boundsBuilder.include(driverPos);
                    markersPlaced++;
                }

                boolean customerMoved = false;
                if (cLat != null && cLng != null) {
                    customerPos = new LatLng(cLat, cLng);
                    customerMoved = !isSameCoordinate(lastObservedCustomerPos, customerPos);
                    lastObservedCustomerPos = customerPos;

                    if (customerMarker == null) {
                        customerMarker = mapLibreMap.addMarker(new MarkerOptions()
                                .position(customerPos)
                                .setTitle("Customer (Live)"));
                    } else {
                        animateMarkerTo(customerMarker, customerPos, false);
                    }
                    boundsBuilder.include(customerPos);
                    markersPlaced++;
                }

                if (markersPlaced == 2) {
                    if (!hasFittedInitialPairBounds) {
                        hasFittedInitialPairBounds = true;
                        mapLibreMap.animateCamera(
                                CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 160));
                    } else if (customerMoved) {
                        mapLibreMap.animateCamera(CameraUpdateFactory.newLatLng(customerPos));
                    }

                    if (!isSameCoordinate(lastRouteStart, driverPos)
                            || !isSameCoordinate(lastRouteEnd, customerPos)) {
                        lastRouteStart = driverPos;
                        lastRouteEnd = customerPos;
                        drawSyncRoute(driverPos, customerPos);
                    }
                } else if (customerPos != null && (!hasFittedInitialPairBounds || customerMoved)) {
                    hasFittedInitialPairBounds = true;
                    mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(customerPos, 15.5));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        };

        activeRideRef.addValueEventListener(rideListener);
    }

    private void animateMarkerTo(Marker marker, LatLng targetPos, boolean isDriver) {
        if (marker == null || targetPos == null) return;

        LatLng startPos = marker.getPosition();
        if (startPos == null) {
            marker.setPosition(targetPos);
            return;
        }

        if (isSameCoordinate(startPos, targetPos)) return;

        ValueAnimator existing = isDriver ? driverAnimator : customerAnimator;
        if (existing != null && existing.isRunning()) {
            existing.cancel();
        }

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(800);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            float t = (float) animation.getAnimatedValue();
            double lat = startPos.getLatitude() + (targetPos.getLatitude() - startPos.getLatitude()) * t;
            double lng = startPos.getLongitude() + (targetPos.getLongitude() - startPos.getLongitude()) * t;
            marker.setPosition(new LatLng(lat, lng));
        });

        if (isDriver) {
            driverAnimator = animator;
        } else {
            customerAnimator = animator;
        }
        animator.start();
    }

    private boolean isSameCoordinate(LatLng a, LatLng b) {
        if (a == null || b == null) return false;
        return Math.abs(a.getLatitude() - b.getLatitude()) < 0.00001
                && Math.abs(a.getLongitude() - b.getLongitude()) < 0.00001;
    }

    private void drawSyncRoute(LatLng start, LatLng destination) {
        new Thread(() -> {
            try {
                String urlString = "https://api.openrouteservice.org/v2/directions/driving-car?api_key="
                        + ORS_API_KEY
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

                runOnUiThread(() -> liveSyncRouteHelper.drawBlueRoute(mapLibreMap, routePoints, 5f, 8.5f));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void searchPlace(String query) {
        new Thread(() -> {
            try {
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

                if (!DAVAO_BOUNDS.contains(target)) {
                    runOnUiThread(() -> Toast.makeText(this,
                            "Location is outside Davao City bounds", Toast.LENGTH_SHORT).show());
                    return;
                }

                LatLng startLatLng = DAVAO_CITY;
                if (locationComponent != null && locationComponent.getLastKnownLocation() != null) {
                    Location lastLoc = locationComponent.getLastKnownLocation();
                    LatLng currentPhonePos = new LatLng(lastLoc.getLatitude(), lastLoc.getLongitude());
                    if (DAVAO_BOUNDS.contains(currentPhonePos)) {
                        startLatLng = currentPhonePos;
                    }
                }

                drawRoute(startLatLng, target);

                runOnUiThread(() -> {
                    if (mapLibreMap != null) {
                        mapLibreMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(target, 16.0));
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Search error. Please try again.", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void drawRoute(LatLng start, LatLng destination) {
        new Thread(() -> {
            try {
                String urlString = "https://api.openrouteservice.org/v2/directions/driving-car?api_key="
                        + ORS_API_KEY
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

                runOnUiThread(() -> searchRouteHelper.drawBlueRoute(mapLibreMap, routePoints, 5f, 8.5f));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void showRideTrack(LatLng pickupLoc, LatLng dropoffLoc) {
        if (mapLibreMap == null) return;

        if (!DAVAO_BOUNDS.contains(pickupLoc) || !DAVAO_BOUNDS.contains(dropoffLoc)) {
            Toast.makeText(this, "Ride route exceeds Davao City limits.", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                String urlString = "https://api.openrouteservice.org/v2/directions/driving-car?api_key="
                        + ORS_API_KEY
                        + "&start=" + pickupLoc.getLongitude() + "," + pickupLoc.getLatitude()
                        + "&end=" + dropoffLoc.getLongitude() + "," + dropoffLoc.getLatitude();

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
                        if (pickupMarker != null) mapLibreMap.removeMarker(pickupMarker);
                        if (dropoffMarker != null) mapLibreMap.removeMarker(dropoffMarker);

                        pickupMarker = mapLibreMap.addMarker(new MarkerOptions()
                                .position(pickupLoc)
                                .setTitle("Passenger Pickup"));

                        dropoffMarker = mapLibreMap.addMarker(new MarkerOptions()
                                .position(dropoffLoc)
                                .setTitle("Passenger Destination"));

                        activeRideRouteHelper.drawBlueRoute(mapLibreMap, routePoints, 6f, 9.5f);

                        LatLngBounds rideBounds = new LatLngBounds.Builder()
                                .include(pickupLoc)
                                .include(dropoffLoc)
                                .build();

                        mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngBounds(rideBounds, 120));
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Failed to load ride track.", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    @SuppressLint("MissingPermission")
    private void recenterToDriverGps() {
        if (mapLibreMap == null) return;
        hasFittedInitialPairBounds = false;

        if (hasLocationPermission() && fusedLocationClient != null) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(loc -> {
                if (loc != null && mapLibreMap != null) {
                    mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(loc.getLatitude(), loc.getLongitude()), 16.0));
                } else if (mapLibreMap != null) {
                    mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(DAVAO_CITY, 14.0));
                }
            });
        } else {
            mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(DAVAO_CITY, 14.0));
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableLiveLocationTracking();
            } else {
                Toast.makeText(this, "Location permission is required for live GPS tracking.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override protected void onStart()   { super.onStart();   mapView.onStart(); }
    @Override protected void onResume()  { super.onResume();  mapView.onResume(); }
    @Override protected void onPause()   { super.onPause();   mapView.onPause(); }
    @Override protected void onStop()    { super.onStop();    mapView.onStop(); }
    @Override public void onLowMemory()  { super.onLowMemory(); mapView.onLowMemory(); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (driverAnimator != null) driverAnimator.cancel();
        if (customerAnimator != null) customerAnimator.cancel();
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
        if (activeRideRef != null && rideListener != null) {
            activeRideRef.removeEventListener(rideListener);
        }
        mapView.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
}