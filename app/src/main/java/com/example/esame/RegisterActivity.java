package com.example.esame;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.esame.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class RegisterActivity extends AppCompatActivity {

    EditText etNome, etNickname, etAzienda, etProvincia, etEmail, etPassword;
    Spinner spinnerRuolo;
    Button btnRegister, btnSelectImage;
    ImageView imageProfile;
    Uri imageUri;

    FirebaseAuth auth;
    FirebaseFirestore db;
    FirebaseStorage storage;
    StorageReference storageReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Configurazione Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        // Inizializzazione Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();

        // Collegamento viste
        etNome = findViewById(R.id.etNome);
        etNickname = findViewById(R.id.etNickname);
        etAzienda = findViewById(R.id.etAzienda);
        etProvincia = findViewById(R.id.etProvincia);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        spinnerRuolo = findViewById(R.id.spinnerRuolo);
        imageProfile = findViewById(R.id.imageProfile);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnRegister = findViewById(R.id.btnRegister);

        // Spinner
        String[] ruoli = {"Tutor", "Partecipante"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, ruoli);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRuolo.setAdapter(adapter);

        btnSelectImage.setOnClickListener(v -> selectImage());
        btnRegister.setOnClickListener(v -> validateAndRegister());
    }

    private void selectImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imageProfile.setImageURI(imageUri);
        }
    }

    private void validateAndRegister() {
        String nome = etNome.getText().toString().trim();
        String nick = etNickname.getText().toString().trim();
        String azienda = etAzienda.getText().toString().trim();
        String prov = etProvincia.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        String ruolo = spinnerRuolo.getSelectedItem().toString();

        if (nome.isEmpty()) { etNome.setError("Inserisci il nome"); etNome.requestFocus(); return; }

        if (nick.isEmpty()) { etNickname.setError("Inserisci il nickname"); etNickname.requestFocus(); return; }

        if (azienda.isEmpty()) { etAzienda.setError("Inserisci l'azienda"); etAzienda.requestFocus(); return; }

        if (prov.isEmpty()) { etProvincia.setError("Inserisci la provincia"); etProvincia.requestFocus(); return; }

        if (email.isEmpty()) {
            etEmail.setError("Inserisci l'email");
            etEmail.requestFocus();
            return;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Inserisci un indirizzo email valido (es. nome@esempio.com)");
            etEmail.requestFocus();
            return;
        }

        if (pass.length() < 6) { etPassword.setError("Password almeno di 6 caratteri"); etPassword.requestFocus(); return; }

        if (imageUri == null) { Toast.makeText(this, "Seleziona una foto profilo", Toast.LENGTH_SHORT).show(); return; }

        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                uploadImageAndSaveData(nome, nick, azienda, prov, email, ruolo);
            } else {
                Toast.makeText(this, "Errore: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void uploadImageAndSaveData(String nome, String nick, String azienda, String prov, String email, String ruolo) {
        String uid = auth.getCurrentUser().getUid();

        StorageReference ref = storageReference.child("profile_images/" + UUID.randomUUID().toString());

        ref.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {

            ref.getDownloadUrl().addOnSuccessListener(uri -> {
                String imageUrl = uri.toString();

                User user = new User(nome, nick, azienda, prov, email, ruolo, imageUrl);

                db.collection("users").document(uid).set(user).addOnSuccessListener(unused -> {

                    Toast.makeText(this, "Registrazione completata! Adesso effettua il login.", Toast.LENGTH_LONG).show();

                    auth.signOut();

                    Intent intent = new Intent(this, LoginActivity.class);

                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    finish();
                });
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Errore nel recupero URL foto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Errore nel caricamento foto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}