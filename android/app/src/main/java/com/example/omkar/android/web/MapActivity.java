package com.example.omkar.android.web;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;

public class MapActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WebView map = new WebView(this);
        map.setFitsSystemWindows(true);
        map.getSettings().setJavaScriptEnabled(true);
        setContentView(map);

        String html = "<html><head>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1'>"
                + "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'>"
                + "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>"
                + "<style>html,body,#map{height:100%;margin:0}</style>"
                + "</head><body><div id='map'></div><script>"
                + "var map = L.map('map').setView([33.5984, 73.0441], 13);"
                + "L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',"
                + "{attribution:'&copy; OpenStreetMap contributors'}).addTo(map);"
                + "L.marker([33.5984, 73.0441]).addTo(map)"
                + ".bindPopup('Course Assistant').openPopup();"
                + "</script></body></html>";

        map.loadDataWithBaseURL("https://com.example.omkar.android/",
                html, "text/html", "UTF-8", null);
    }
}