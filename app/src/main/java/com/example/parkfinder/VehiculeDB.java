package com.example.parkfinder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

// Les opérations sur la table « vehicles » : CRUD complet (ajouter, lire, modifier, supprimer)
public class VehiculeDB {

    private final DatabaseHelper maBase;
    private SQLiteDatabase bdd;

    public VehiculeDB(Context context) {
        maBase = new DatabaseHelper(context);
    }

    public void open() {
        bdd = maBase.getWritableDatabase();
    }

    public void close() {
        bdd.close();
    }

    // CREATE : ajouter un véhicule (renvoie -1 s'il y a une erreur)
    public long ajouterVehicule(Vehicule v) {
        return bdd.insert(DatabaseHelper.TABLE_VEHICLES, null, valeurs(v));
    }

    // READ : tous les véhicules d'un utilisateur, le plus récent en premier
    public List<Vehicule> listerVehicules(long userId) {
        Cursor curseur = bdd.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_VEHICLES
                        + " WHERE " + DatabaseHelper.COLUMN_VEH_USER_ID + " = ? ORDER BY "
                        + DatabaseHelper.COLUMN_VEH_ID + " DESC",
                new String[]{String.valueOf(userId)});
        List<Vehicule> liste = new ArrayList<>();
        while (curseur.moveToNext()) {
            liste.add(lire(curseur));
        }
        curseur.close();
        return liste;
    }

    // UPDATE : modifier un véhicule (on retrouve la ligne avec son id)
    public int modifierVehicule(Vehicule v) {
        return bdd.update(DatabaseHelper.TABLE_VEHICLES, valeurs(v),
                DatabaseHelper.COLUMN_VEH_ID + " = ?", new String[]{String.valueOf(v.getId())});
    }

    // DELETE : supprimer un véhicule
    public int supprimerVehicule(long id) {
        return bdd.delete(DatabaseHelper.TABLE_VEHICLES,
                DatabaseHelper.COLUMN_VEH_ID + " = ?", new String[]{String.valueOf(id)});
    }

    private ContentValues valeurs(Vehicule v) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(DatabaseHelper.COLUMN_VEH_USER_ID, v.getUserId());
        valeurs.put(DatabaseHelper.COLUMN_VEH_BRAND, v.getMarque());
        valeurs.put(DatabaseHelper.COLUMN_VEH_PLATE, v.getPlaque());
        valeurs.put(DatabaseHelper.COLUMN_VEH_COLOR, v.getCouleur());
        return valeurs;
    }

    private Vehicule lire(Cursor c) {
        Vehicule v = new Vehicule();
        v.setId(c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_VEH_ID)));
        v.setUserId(c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_VEH_USER_ID)));
        v.setMarque(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_VEH_BRAND)));
        v.setPlaque(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_VEH_PLATE)));
        v.setCouleur(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_VEH_COLOR)));
        return v;
    }
}
