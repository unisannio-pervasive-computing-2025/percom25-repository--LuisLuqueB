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

        // Setup Spinner
        String[] ruoli = {"Studente", "Docente", "Professionista"};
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

        // 1. Controllo Nome
        if (nome.isEmpty()) { etNome.setError("Inserisci il nome"); etNome.requestFocus(); return; }

        // 2. Controllo Nickname
        if (nick.isEmpty()) { etNickname.setError("Inserisci il nickname"); etNickname.requestFocus(); return; }

        // 3. Controllo Azienda (AGGIUNTO)
        if (azienda.isEmpty()) { etAzienda.setError("Inserisci l'azienda"); etAzienda.requestFocus(); return; }

        // 4. Controllo Provincia (AGGIUNTO)
        if (prov.isEmpty()) { etProvincia.setError("Inserisci la provincia"); etProvincia.requestFocus(); return; }

        // 5. Controllo Email con pattern (AGGIUNTO)
        // Utilizziamo Patterns.EMAIL_ADDRESS che è una costante di Android per verificare il formato mail
        if (email.isEmpty()) {
            etEmail.setError("Inserisci l'email");
            etEmail.requestFocus();
            return;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Inserisci un indirizzo email valido (es. nome@esempio.com)");
            etEmail.requestFocus();
            return;
        }

        // 6. Controllo Password
        if (pass.length() < 6) { etPassword.setError("Password almeno di 6 caratteri"); etPassword.requestFocus(); return; }

        // 7. Controllo Immagine
        if (imageUri == null) { Toast.makeText(this, "Seleziona una foto profilo", Toast.LENGTH_SHORT).show(); return; }

        // Se tutti i controlli passano, procediamo
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                uploadImageAndSaveData(nome, nick, azienda, prov, email, ruolo);
            } else {
                Toast.makeText(this, "Errore: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void uploadImageAndSaveData(String nome, String nick, String azienda, String prov, String email, String ruolo) {
        // 1. Recuperiamo l'ID unico dell'utente appena creato su Firebase Auth
        String uid = auth.getCurrentUser().getUid();

        // 2. Creiamo un riferimento nel Firebase Storage con un nome file unico (UUID)
        StorageReference ref = storageReference.child("profile_images/" + UUID.randomUUID().toString());

        // 3. Carichiamo il file (Uri) scelto dall'utente
        ref.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {

            // 4. Se il caricamento della foto ha successo, recuperiamo l'URL pubblico della foto
            ref.getDownloadUrl().addOnSuccessListener(uri -> {
                String imageUrl = uri.toString();

                // 5. Creiamo l'oggetto User con tutti i dati (incluso l'URL della foto)
                User user = new User(nome, nick, azienda, prov, email, ruolo, imageUrl);

                // 6. Salviamo l'oggetto su Firestore nella collezione "users" usando l'UID come nome documento
                db.collection("users").document(uid).set(user).addOnSuccessListener(unused -> {

                    // Messaggio di successo
                    Toast.makeText(this, "Registrazione completata! Adesso effettua il login.", Toast.LENGTH_LONG).show();

                    // 7. LOGOUT: Firebase logga l'utente in automatico dopo createUser,
                    // ma noi vogliamo che riparta dal Login per sicurezza.
                    auth.signOut();

                    // 8. NAVIGAZIONE: Torniamo alla LoginActivity
                    Intent intent = new Intent(this, LoginActivity.class);

                    // FLAG CRITICI: Puliscono la "pila" (Back Stack) delle Activity.
                    // Impediscono all'utente di tornare alla schermata di registrazione premendo "Indietro".
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    finish(); // Chiude definitivamente questa Activity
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