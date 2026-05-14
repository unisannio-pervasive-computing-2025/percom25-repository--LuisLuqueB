package com.example.esame.models;

public class User {

    private String nome;
    private String nickname;
    private String azienda;
    private String provincia;
    private String email;
    private String ruolo;
    private String imageUrl;

    public User() {
    }

    public User(String nome,
                String nickname,
                String azienda,
                String provincia,
                String email,
                String ruolo,
                String imageUrl) {

        this.nome = nome;
        this.nickname = nickname;
        this.azienda = azienda;
        this.provincia = provincia;
        this.email = email;
        this.ruolo = ruolo;
        this.imageUrl = imageUrl;
    }

    public String getNome() {
        return nome;
    }

    public String getNickname() {
        return nickname;
    }

    public String getAzienda() {
        return azienda;
    }

    public String getProvincia() {
        return provincia;
    }

    public String getEmail() {
        return email;
    }

    public String getRuolo() {
        return ruolo;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}