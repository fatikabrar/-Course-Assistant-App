package com.example.omkar.android.web;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class BooksActivity extends Activity {
    private ArrayAdapter<String> adapter;
    private Button search;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText("java programming");

        search = new Button(this);
        search.setText("Search books");

        ListView list = new ListView(this);
        adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1, new ArrayList<String>());
        list.setAdapter(adapter);

        root.addView(input);
        root.addView(search);
        root.addView(list);
        setContentView(root);

        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadBooks(input.getText().toString().trim());
            }
        });
    }

    private void loadBooks(final String query) {
        search.setEnabled(false);
        adapter.clear();

        new Thread(new Runnable() {
            @Override
            public void run() {
                final ArrayList<String> books = new ArrayList<String>();
                String error = null;
                try {
                    URL url = new URL("https://openlibrary.org/search.json?limit=10&q="
                            + URLEncoder.encode(query, "UTF-8"));
                    HttpURLConnection con = (HttpURLConnection) url.openConnection();
                    con.setConnectTimeout(15000);
                    con.setReadTimeout(15000);

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(con.getInputStream(), "UTF-8"));
                    StringBuilder json = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) json.append(line);
                    reader.close();

                    JSONArray docs = new JSONObject(json.toString()).getJSONArray("docs");
                    for (int i = 0; i < docs.length(); i++) {
                        JSONObject book = docs.getJSONObject(i);
                        JSONArray authors = book.optJSONArray("author_name");
                        String author = authors == null ? "Unknown author" : authors.optString(0);
                        books.add(book.optString("title") + "\n" + author);
                    }
                } catch (Exception e) {
                    error = "Could not load books. Check your internet.";
                }

                final String message = error;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        search.setEnabled(true);
                        adapter.addAll(books);
                        if (message != null) {
                            Toast.makeText(BooksActivity.this, message,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        }).start();
    }
}