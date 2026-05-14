package com.example.esame.utils;

import android.util.Log;

import com.example.esame.models.MaterialItem;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class MaterialGeneratorDaily {

    private static final List<MaterialItem> catalog = new ArrayList<>();

    static {

        catalog.add(new MaterialItem(
                "Video Java Base",
                "Introduzione a Java",
                "video",
                "https://youtube.com"
        ));

        catalog.add(new MaterialItem(
                "Android UI Basics",
                "Layout e componenti Android",
                "video",
                "https://developer.android.com"
        ));

        catalog.add(new MaterialItem(
                "Firebase Firestore Guide",
                "Database NoSQL Firebase",
                "document",
                "https://firebase.google.com"
        ));

        catalog.add(new MaterialItem(
                "Podcast Teamwork",
                "Comunicazione nei team di lavoro",
                "podcast",
                "https://spotify.com"
        ));

        catalog.add(new MaterialItem(
                "Live Coding Session",
                "Programmazione in tempo reale",
                "live-stream",
                "https://twitch.tv"
        ));

        catalog.add(new MaterialItem(
                "Post Social Dev",
                "Aggiornamenti community developer",
                "social-post",
                "https://twitter.com"
        ));

        catalog.add(new MaterialItem(
                "Web Dev Tips",
                "Consigli sviluppo web",
                "web",
                "https://w3schools.com"
        ));

        catalog.add(new MaterialItem(
                "Security Basics",
                "Sicurezza nelle app mobile",
                "document",
                "https://owasp.org"
        ));

        catalog.add(new MaterialItem(
                "Kotlin Intro",
                "Introduzione a Kotlin",
                "video",
                "https://youtube.com"
        ));

        catalog.add(new MaterialItem(
                "System Design Basics",
                "Architettura software base",
                "document",
                "https://martinfowler.com"
        ));
    }

    public static void generateDailyMaterial() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        db.collection("daily_check")
                .document(today)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        Log.d("MaterialGen", "Materiale già generato oggi: " + today);
                        return;
                    }

                    Random random = new Random();
                    MaterialItem selected = catalog.get(random.nextInt(catalog.size()));

                    Map<String, Object> materialData = new HashMap<>();
                    materialData.put("title", selected.getTitle());
                    materialData.put("description", selected.getDescription());
                    materialData.put("type", selected.getType());
                    materialData.put("url", selected.getUrl());
                    materialData.put("createdAt", FieldValue.serverTimestamp());
                    materialData.put("date", today);

                    // Prima salva il materiale...
                    db.collection("materials")
                            .add(materialData)
                            .addOnSuccessListener(docRef -> {
                                Log.d("MaterialGen", "Materiale aggiunto: " + selected.getTitle());

                                // ...poi marca come già generato
                                Map<String, Object> dailyData = new HashMap<>();
                                dailyData.put("generated", true);
                                dailyData.put("date", today);
                                dailyData.put("timestamp", FieldValue.serverTimestamp());

                                db.collection("daily_check")
                                        .document(today)
                                        .set(dailyData)
                                        .addOnFailureListener(e ->
                                                Log.e("MaterialGen", "Errore salvataggio daily_check", e));
                            })
                            .addOnFailureListener(e ->
                                    Log.e("MaterialGen", "Errore salvataggio materiale", e));
                })
                .addOnFailureListener(e ->
                        Log.e("MaterialGen", "Errore lettura daily_check", e));
    }
}
