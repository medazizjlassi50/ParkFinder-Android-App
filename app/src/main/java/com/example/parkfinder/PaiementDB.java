package com.example.parkfinder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

// Les opérations sur la table « payments » : ajouter un paiement et lire l'historique (Create + Read)
public class PaiementDB {

    private final DatabaseHelper maBase;
    private SQLiteDatabase bdd;

    public PaiementDB(Context context) {
        maBase = new DatabaseHelper(context);
    }

    public void open() {
        bdd = maBase.getWritableDatabase();
    }

    public void close() {
        bdd.close();
    }

    // CREATE : ajouter un paiement (renvoie -1 s'il y a une erreur)
    public long ajouterPaiement(Paiement p) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(DatabaseHelper.COLUMN_PAY_RES_ID, p.getReservationId());
        valeurs.put(DatabaseHelper.COLUMN_PAY_USER_ID, p.getUserId());
        valeurs.put(DatabaseHelper.COLUMN_PAY_METHOD, p.getMethode());
        valeurs.put(DatabaseHelper.COLUMN_PAY_AMOUNT, p.getMontant());
        valeurs.put(DatabaseHelper.COLUMN_PAY_DATE, p.getDate());
        return bdd.insert(DatabaseHelper.TABLE_PAYMENTS, null, valeurs);
    }

    // READ : tous les paiements d'un utilisateur (avec le nom du parking), le plus récent en premier
    public List<Paiement> listerPaiements(long userId) {
        Cursor curseur = bdd.rawQuery("SELECT pay.*, p." + DatabaseHelper.COLUMN_PARKING_NAME
                + " AS parking_name FROM " + DatabaseHelper.TABLE_PAYMENTS + " pay "
                + "LEFT JOIN " + DatabaseHelper.TABLE_RESERVATIONS + " r ON r."
                + DatabaseHelper.COLUMN_RES_ID + " = pay." + DatabaseHelper.COLUMN_PAY_RES_ID + " "
                + "LEFT JOIN " + DatabaseHelper.TABLE_PARKINGS + " p ON p."
                + DatabaseHelper.COLUMN_PARKING_ID + " = r." + DatabaseHelper.COLUMN_RES_PARKING_ID + " "
                + "WHERE pay." + DatabaseHelper.COLUMN_PAY_USER_ID + " = ? ORDER BY pay."
                + DatabaseHelper.COLUMN_PAY_ID + " DESC", new String[]{String.valueOf(userId)});
        List<Paiement> liste = new ArrayList<>();
        while (curseur.moveToNext()) {
            Paiement p = new Paiement();
            p.setId(curseur.getLong(curseur.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAY_ID)));
            p.setReservationId(curseur.getLong(curseur.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAY_RES_ID)));
            p.setUserId(curseur.getLong(curseur.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAY_USER_ID)));
            p.setMethode(curseur.getString(curseur.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAY_METHOD)));
            p.setMontant(curseur.getDouble(curseur.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAY_AMOUNT)));
            p.setDate(curseur.getString(curseur.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAY_DATE)));
            p.setNomParking(curseur.getString(curseur.getColumnIndexOrThrow("parking_name")));
            liste.add(p);
        }
        curseur.close();
        return liste;
    }

    // READ : le total dépensé par un utilisateur
    public double totalDepense(long userId) {
        Cursor curseur = bdd.rawQuery("SELECT SUM(" + DatabaseHelper.COLUMN_PAY_AMOUNT + ") FROM "
                + DatabaseHelper.TABLE_PAYMENTS + " WHERE " + DatabaseHelper.COLUMN_PAY_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});
        double total = 0;
        if (curseur.moveToFirst()) {
            total = curseur.getDouble(0); // NULL (aucun paiement) est lu comme 0
        }
        curseur.close();
        return total;
    }
}
