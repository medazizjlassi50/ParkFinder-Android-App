package com.example.parkfinder;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

// Les opérations sur la table « parkings » : lire + changer le nombre de places
public class ParkingDB {

    private final DatabaseHelper maBase;
    private SQLiteDatabase bdd;

    public ParkingDB(Context context) {
        maBase = new DatabaseHelper(context);
    }

    public void open() {
        bdd = maBase.getWritableDatabase();
    }

    public void close() {
        bdd.close();
    }

    // READ : la liste des parkings dont le nom, la ville ou l'adresse contient le texte cherché
    // (texte vide = tous les parkings). Les mieux notés en premier.
    public List<Parking> listerParkings(String recherche) {
        String motif = "%" + recherche + "%";
        Cursor curseur = bdd.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_PARKINGS
                        + " WHERE " + DatabaseHelper.COLUMN_PARKING_NAME + " LIKE ? OR "
                        + DatabaseHelper.COLUMN_PARKING_CITY + " LIKE ? OR "
                        + DatabaseHelper.COLUMN_PARKING_ADDRESS + " LIKE ?"
                        + " ORDER BY " + DatabaseHelper.COLUMN_PARKING_RATING + " DESC",
                new String[]{motif, motif, motif});
        List<Parking> liste = new ArrayList<>();
        while (curseur.moveToNext()) {
            liste.add(lire(curseur));
        }
        curseur.close();
        return liste;
    }

    // READ : un parking avec son id (renvoie null s'il n'existe pas)
    public Parking chercherParking(long id) {
        Cursor curseur = bdd.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_PARKINGS
                + " WHERE " + DatabaseHelper.COLUMN_PARKING_ID + " = ?", new String[]{String.valueOf(id)});
        Parking parking = null;
        if (curseur.moveToFirst()) {
            parking = lire(curseur);
        }
        curseur.close();
        return parking;
    }

    // UPDATE : ajouter (+1) ou enlever (-1) des places disponibles
    public void changerPlaces(long parkingId, int difference) {
        bdd.execSQL("UPDATE " + DatabaseHelper.TABLE_PARKINGS
                        + " SET " + DatabaseHelper.COLUMN_PARKING_PLACES + " = "
                        + DatabaseHelper.COLUMN_PARKING_PLACES + " + ? WHERE "
                        + DatabaseHelper.COLUMN_PARKING_ID + " = ?",
                new Object[]{difference, parkingId});
    }

    // Transforme la ligne actuelle du curseur en Parking
    private Parking lire(Cursor c) {
        Parking p = new Parking();
        p.setId(c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_ID)));
        p.setName(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_NAME)));
        p.setAddress(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_ADDRESS)));
        p.setCity(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_CITY)));
        p.setPricePerHour(c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_PRICE)));
        p.setAvailablePlaces(c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_PLACES)));
        p.setRating(c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_RATING)));
        p.setReviewsCount(c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_REVIEWS)));
        p.setDescription(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_DESC)));
        p.setOpenHours(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_HOURS)));
        p.setImageName(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING_IMAGE)));
        return p;
    }
}
