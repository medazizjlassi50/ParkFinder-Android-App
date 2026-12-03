package com.example.parkfinder;

// Un utilisateur de ParkFinder
public class User {

    private long id;
    private String name;
    private String email;
    private String password; // le mot de passe est enregistré haché (voir UserDB.hasher)

    // Constructeur avec paramètres : pour un utilisateur lu dans la base de données
    public User(long id, String name, String email, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Constructeur vide : pour un utilisateur rempli depuis le formulaire (avec les setters)
    public User() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
