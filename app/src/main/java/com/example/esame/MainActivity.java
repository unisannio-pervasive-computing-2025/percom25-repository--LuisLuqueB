package com.example.esame;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.esame.utils.MaterialGeneratorDaily;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    Button btnEventStream, btnLogout;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();

        btnEventStream = findViewById(R.id.btnEventStream);
        btnLogout = findViewById(R.id.btnLogout);

        // 🔥 GENERAZIONE MATERIALI GIORNALIERI (MANCAVA QUESTO)
        MaterialGeneratorDaily.generateDailyMaterial();

        // 🔥 Vai a Event Stream
        btnEventStream.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EventStreamActivity.class);
            startActivity(intent);
        });

        // 🔐 Logout
        btnLogout.setOnClickListener(v -> {

            auth.signOut();

            Toast.makeText(
                    this,
                    "Logout effettuato",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            finish();
        });

        Button btnProfile = findViewById(R.id.btnProfile);
        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        // 🔒 Se non loggato, torna al login
        if (auth.getCurrentUser() == null) {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
}