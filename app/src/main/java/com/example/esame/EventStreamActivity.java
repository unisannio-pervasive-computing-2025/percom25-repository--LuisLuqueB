package com.example.esame;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.esame.adapters.MaterialAdapter;
import com.example.esame.models.MaterialItem;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventStreamActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    MaterialAdapter adapter;
    List<MaterialItem> list;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_stream);

        // Toolbar con freccia per tornare indietro
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        // Data header
        TextView tvDate = findViewById(R.id.tvDate);
        String oggi = new SimpleDateFormat("EEEE d MMMM yyyy", Locale.ITALIAN).format(new Date());
        oggi = oggi.substring(0, 1).toUpperCase() + oggi.substring(1);
        tvDate.setText(oggi);

        // RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        adapter = new MaterialAdapter(this, list);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadMaterials();
    }

    private void loadMaterials() {
        db.collection("materials")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    list.clear();

                    if (value != null) {
                        for (var doc : value.getDocuments()) {
                            MaterialItem item = doc.toObject(MaterialItem.class);
                            if (item != null) list.add(item);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    // Freccia indietro per tornare alla Main Activity
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}