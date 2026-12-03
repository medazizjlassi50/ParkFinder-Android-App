package com.example.parkfinder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// Les opérations sur la table « users » : inscription et connexion (Create + Read)
public class UserDB {

    private final DatabaseHelper maBase;
    private SQLiteDatabase bdd;

    public UserDB(Context context) {
        maBase = new DatabaseHelper(context);
    }

    // Ouvrir la base (lecture et écriture)
    public void open() {
        bdd = maBase.getWritableDatabase();
    }

    // Fermer la base
    public void close() {
        bdd.close();
    }

    // Le mot de passe n'est jamais enregistré en clair : on enregistre son « empreinte » SHA-256
    public static String hasher(String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] octets = md.digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : octets) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return motDePasse;
        }
    }

    // CREATE : ajouter un utilisateur (renvoie son id, ou -1 s'il y a une erreur)
    public long ajouterUser(User user) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(DatabaseHelper.COLUMN_USER_NAME, user.getName());
        valeurs.put(DatabaseHelper.COLUMN_USER_EMAIL, user.getEmail());
        valeurs.put(DatabaseHelper.COLUMN_USER_PASSWORD, hasher(user.getPassword()));
        return bdd.insert(DatabaseHelper.TABLE_USERS, null, valeurs);
    }

    // READ : chercher un utilisateur avec son email (renvoie null s'il n'existe pas)
    public User chercherParEmail(String email) {
        Cursor curseur = bdd.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS
                + " WHERE " + DatabaseHelper.COLUMN_USER_EMAIL + " = ?", new String[]{email});
        User user = lire(curseur);
        curseur.close();
        return user;
    }

    // READ : chercher un utilisateur avec son id (renvoie null s'il n'existe pas)
    public User chercherParId(long id) {
        Cursor curseur = bdd.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS
                + " WHERE " + DatabaseHelper.COLUMN_USER_ID + " = ?", new String[]{String.valueOf(id)});
        User user = lire(curseur);
        curseur.close();
        return user;
    }

    // READ : connexion. Renvoie l'utilisateur si l'email et le mot de passe sont bons, sinon null
    public User connecter(String email, String motDePasse) {
        Cursor curseur = bdd.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS
                        + " WHERE " + DatabaseHelper.COLUMN_USER_EMAIL + " = ? AND "
                        + DatabaseHelper.COLUMN_USER_PASSWORD + " = ?",
                new String[]{email, hasher(motDePasse)});
        User user = lire(curseur);
        curseur.close();
        return user;
    }

    // Transforme la première ligne du curseur en User (null s'il n'y a pas de ligne)
    private User lire(Cursor c) {
        if (!c.moveToFirst()) {
            return null;
        }
        return new User(
                c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)),
                c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NAME)),
                c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL)),
                c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PASSWORD)));
    }
}
