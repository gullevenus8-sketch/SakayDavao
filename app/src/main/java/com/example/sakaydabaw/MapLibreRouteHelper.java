package com.example.sakaydabaw;

import android.graphics.Color;

import org.maplibre.android.annotations.Polyline;
import org.maplibre.android.annotations.PolylineOptions;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapLibreMap;

import java.util.List;

public class MapLibreRouteHelper {

    private Polyline borderPolyline;
    private Polyline innerPolyline;

    public void drawBlueRoute(MapLibreMap mapLibreMap, List<LatLng> points, float innerWidth, float borderWidth) {
        if (mapLibreMap == null || points == null || points.isEmpty()) {
            return;
        }

        clearRoute(mapLibreMap);

        // Wider dark-blue line underneath acts as the border
        borderPolyline = mapLibreMap.addPolyline(new PolylineOptions()
                .addAll(points)
                .color(Color.parseColor("#1A56B8"))
                .width(borderWidth));

        // Narrower bright-blue line on top is the main route
        innerPolyline = mapLibreMap.addPolyline(new PolylineOptions()
                .addAll(points)
                .color(Color.parseColor("#3B82F6"))
                .width(innerWidth));
    }

    public void clearRoute(MapLibreMap mapLibreMap) {
        if (mapLibreMap != null) {
            if (innerPolyline != null) {
                mapLibreMap.removePolyline(innerPolyline);
                innerPolyline = null;
            }
            if (borderPolyline != null) {
                mapLibreMap.removePolyline(borderPolyline);
                borderPolyline = null;
            }
        }
    }
}