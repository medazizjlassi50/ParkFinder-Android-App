package com.example.parkfinder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

// Les opérations sur la table « reservations » : CRUD (ajouter, lire, changer le statut, supprimer)
public class ReservationDB {

    // Le début de la requête de lecture : la réservation + le nom du parking + la plaque du véhicule
    private static final String SELECT_RESERVATIONS =
            "SELECT r.*, p." + DatabaseHelper.COLUMN_PARKING_NAME + " AS parking_name, "
                    + "v." + DatabaseHelper.COLUMN_VEH_PLATE + " AS vehicle_plate "
                    + "FROM " + DatabaseHelper.TABLE_RESERVATIONS + " r "
                    + "LEFT JOIN " + DatabaseHelper.TABLE_PARKINGS + " p ON p."
                    + DatabaseHelper.COLUMN_PARKING_ID + " = r." + DatabaseHelper.COLUMN_RES_PARKING_ID + " "
                    + "LEFT JOIN " + DatabaseHelper.TABLE_VEHICLES + " v ON v."
                    + DatabaseHelper.COLUMN_VEH_ID + " = r." + DatabaseHelper.COLUMN_RES_VEHICLE_ID + " ";

    private final DatabaseHelper maBase;
    private SQLiteDatabase bdd;

    public ReservationDB(Context context) {
        maBase = new DatabaseHelper(context);
    }

    public void open() {
        bdd = maBase.getWritableDatabase();
    }

    public void close() {
        bdd.close();
    }

    // CREATE : ajouter une réservation (renvoie -1 s'il y a une erreur)
    public long ajouterReservation(Reservation r) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(DatabaseHelper.COLUMN_RES_USER_ID, r.getUserId());
        valeurs.put(DatabaseHelper.COLUMN_RES_PARKING_ID, r.getParkingId());
        valeurs.put(DatabaseHelper.COLUMN_RES_DATE, r.getDate());
        valeurs.put(DatabaseHelper.COLUMN_RES_START_TIME, r.getHeure());
        valeurs.put(DatabaseHelper.COLUMN_RES_DURATION, r.getDureeHeures());
        valeurs.put(DatabaseHelper.COLUMN_RES_TOTAL_PRICE, r.getPrixTotal());
        valeurs.put(DatabaseHelper.COLUMN_RES_STATUS, r.getStatut());
        if (r.getVehiculeId() > 0) {
            valeurs.put(DatabaseHelper.COLUMN_RES_VEHICLE_ID, r.getVehiculeId());
        } else {
            valeurs.putNull(DatabaseHelper.COLUMN_RES_VEHICLE_ID);
        }
        return bdd.insert(DatabaseHelper.TABLE_RESERVATIONS, null, valeurs);
    }

    // READ : toutes les réservations d'un utilisateur, la plus récente en premier
    public List<Reservation> listerReservations(long userId) {
        Cursor curseur = bdd.rawQuery(SELECT_RESERVATIONS + "WHERE r." + DatabaseHelper.COLUMN_RES_USER_ID
                + " = ? ORDER BY r." + DatabaseHelper.COLUMN_RES_ID + " DESC", new String[]{String.valueOf(userId)});
        List<Reservation> liste = new ArrayList<>();
        while (curseur.moveToNext()) {
            liste.add(lire(curseur));
        }
        curseur.close();
        return liste;
    }

    // READ : une réservation avec son id (renvoie null si elle n'existe pas)
    public Reservation chercherReservation(long id) {
        Cursor curseur = bdd.rawQuery(SELECT_RESERVATIONS + "WHERE r." + DatabaseHelper.COLUMN_RES_ID
                + " = ?", new String[]{String.valueOf(id)});
        Reservation r = null;
        if (curseur.moveToFirst()) {
            r = lire(curseur);
        }
        curseur.close();
        return r;
    }

    // UPDATE : changer le statut (en attente -> payée ou annulée)
    public int changerStatut(long id, String statut) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(DatabaseHelper.COLUMN_RES_STATUS, statut);
        return bdd.update(DatabaseHelper.TABLE_RESERVATIONS, valeurs,
                DatabaseHelper.COLUMN_RES_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // DELETE : supprimer une réservation
    public int supprimerReservation(long id) {
        return bdd.delete(DatabaseHelper.TABLE_RESERVATIONS,
                DatabaseHelper.COLUMN_RES_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // Transforme la ligne actuelle du curseur en Reservation
    private Reservation lire(Cursor c) {
        Reservation r = new Reservation();
        r.setId(c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_ID)));
        r.setUserId(c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_USER_ID)));
        r.setParkingId(c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_PARKING_ID)));
        r.setDate(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_DATE)));
        r.setHeure(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_START_TIME)));
        r.setDureeHeures(c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_DURATION)));
        r.setPrixTotal(c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_TOTAL_PRICE)));
        r.setStatut(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_STATUS)));
        int colVehicule = c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RES_VEHICLE_ID);
        r.setVehiculeId(c.isNull(colVehicule) ? -1 : c.getLong(colVehicule));
        r.setNomParking(c.getString(c.getColumnIndexOrThrow("parking_name")));
        r.setPlaque(c.getString(c.getColumnIndexOrThrow("vehicle_plate")));
        return r;
    }
}
