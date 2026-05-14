package com.example.esame;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.esame.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class ProfileActivity extends AppCompatActivity {

    ImageView ivProfileDetail;
    TextView tvEmailProfile;
    EditText etProfileNome, etProfileNickname, etProfileAzienda;
    Button btnUpdateProfile;

    Uri newImageUri; // Per la nuova foto scelta
    FirebaseAuth auth;
    FirebaseFirestore db;
    FirebaseStorage storage;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        userId = auth.getCurrentUser().getUid();

        ivProfileDetail = findViewById(R.id.ivProfileDetail);
        tvEmailProfile = findViewById(R.id.tvEmailProfile);
        etProfileNome = findViewById(R.id.etProfileNome);
        etProfileNickname = findViewById(R.id.etProfileNickname);
        etProfileAzienda = findViewById(R.id.etProfileAzienda);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);

        loadUserData();

        // Cliccando sulla foto si apre la galleria
        ivProfileDetail.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, 200);
        });

        btnUpdateProfile.setOnClickListener(v -> {
            if (newImageUri != null) {
                // Se ha scelto una nuova foto, carichiamo prima quella
                uploadNewImage();
            } else {
                // Altrimenti aggiorniamo solo i testi
                updateFirestoreData(null);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200 && resultCode == RESULT_OK && data != null) {
            newImageUri = data.getData();
            ivProfileDetail.setImageURI(newImageUri); // Anteprima immediata
        }
    }

    private void loadUserData() {
        db.collection("users").document(userId).get().addOnSuccessListener(doc -> {
            User user = doc.toObject(User.class);
            if (user != null) {
                etProfileNome.setText(user.getNome());
                etProfileNickname.setText(user.getNickname());
                etProfileAzienda.setText(user.getAzienda());
                tvEmailProfile.setText(user.getEmail());
                Glide.with(this).load(user.getImageUrl()).into(ivProfileDetail);
            }
        });
    }

    private void uploadNewImage() {
        StorageReference ref = storage.getReference().child("profile_images/" + UUID.randomUUID().toString());
        ref.putFile(newImageUri).addOnSuccessListener(taskSnapshot -> {
            ref.getDownloadUrl().addOnSuccessListener(uri -> {
                updateFirestoreData(uri.toString());
            });
        });
    }

    private void updateFirestoreData(@Nullable String newImageUrl) {
        String nome = etProfileNome.getText().toString().trim();
        String nick = etProfileNickname.getText().toString().trim();
        String azienda = etProfileAzienda.getText().toString().trim();

        // Se newImageUrl è null, non aggiorniamo il campo imageUrl su Firestore
        if (newImageUrl != null) {
            db.collection("users").document(userId)
                    .update("nome", nome, "nickname", nick, "azienda", azienda, "imageUrl", newImageUrl)
                    .addOnSuccessListener(unused -> Toast.makeText(this, "Profilo e foto aggiornati!", Toast.LENGTH_SHORT).show());
        } else {
            db.collection("users").document(userId)
                    .update("nome", nome, "nickname", nick, "azienda", azienda)
                    .addOnSuccessListener(unused -> Toast.makeText(this, "Dati aggiornati!", Toast.LENGTH_SHORT).show());
        }
    }
}