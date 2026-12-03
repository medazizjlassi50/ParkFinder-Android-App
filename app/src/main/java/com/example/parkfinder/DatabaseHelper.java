package com.example.parkfinder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "parkfinder.db";
    private static final int DATABASE_VERSION = 3;

    // Table User
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";

    // Table Parking
    public static final String TABLE_PARKINGS = "parkings";
    public static final String COLUMN_PARKING_ID = "id";
    public static final String COLUMN_PARKING_NAME = "name";
    public static final String COLUMN_PARKING_ADDRESS = "address";
    public static final String COLUMN_PARKING_CITY = "city";
    public static final String COLUMN_PARKING_PRICE = "price_per_hour";
    public static final String COLUMN_PARKING_PLACES = "available_places";
    public static final String COLUMN_PARKING_RATING = "rating";
    public static final String COLUMN_PARKING_REVIEWS = "reviews_count";
    public static final String COLUMN_PARKING_DESC = "description";
    public static final String COLUMN_PARKING_HOURS = "open_hours";
    public static final String COLUMN_PARKING_IMAGE = "image_name";

    // Table Reservation
    public static final String TABLE_RESERVATIONS = "reservations";
    public static final String COLUMN_RES_ID = "id";
    public static final String COLUMN_RES_USER_ID = "user_id";
    public static final String COLUMN_RES_PARKING_ID = "parking_id";
    public static final String COLUMN_RES_DATE = "reservation_date";
    public static final String COLUMN_RES_START_TIME = "start_time";
    public static final String COLUMN_RES_DURATION = "duration_hours";
    public static final String COLUMN_RES_TOTAL_PRICE = "total_price";
    public static final String COLUMN_RES_STATUS = "status";

    // Table Vehicle (les voitures d'un utilisateur)
    public static final String TABLE_VEHICLES = "vehicles";
    public static final String COLUMN_VEH_ID = "id";
    public static final String COLUMN_VEH_USER_ID = "user_id";
    public static final String COLUMN_VEH_BRAND = "brand";
    public static final String COLUMN_VEH_PLATE = "plate";
    public static final String COLUMN_VEH_COLOR = "color";

    // Table Payment (le paiement d'une réservation)
    public static final String TABLE_PAYMENTS = "payments";
    public static final String COLUMN_PAY_ID = "id";
    public static final String COLUMN_PAY_RES_ID = "reservation_id";
    public static final String COLUMN_PAY_USER_ID = "user_id";
    public static final String COLUMN_PAY_METHOD = "method";
    public static final String COLUMN_PAY_AMOUNT = "amount";
    public static final String COLUMN_PAY_DATE = "pay_date";

    // Colonne ajoutée à la table Reservation : le véhicule choisi
    public static final String COLUMN_RES_VEHICLE_ID = "vehicle_id";

    // Requêtes qui créent les nouvelles tables (utilisées par onCreate et onUpgrade)
    private static final String CREATE_VEHICLES_TABLE = "CREATE TABLE " + TABLE_VEHICLES + " (" +
            COLUMN_VEH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_VEH_USER_ID + " INTEGER NOT NULL, " +
            COLUMN_VEH_BRAND + " TEXT NOT NULL, " +
            COLUMN_VEH_PLATE + " TEXT NOT NULL, " +
            COLUMN_VEH_COLOR + " TEXT NOT NULL);";

    private static final String CREATE_PAYMENTS_TABLE = "CREATE TABLE " + TABLE_PAYMENTS + " (" +
            COLUMN_PAY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_PAY_RES_ID + " INTEGER NOT NULL, " +
            COLUMN_PAY_USER_ID + " INTEGER NOT NULL, " +
            COLUMN_PAY_METHOD + " TEXT NOT NULL, " +
            COLUMN_PAY_AMOUNT + " REAL NOT NULL, " +
            COLUMN_PAY_DATE + " TEXT NOT NULL);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Table Users
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT NOT NULL, " +
                COLUMN_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COLUMN_USER_PASSWORD + " TEXT NOT NULL);";

        // Create Table Parkings
        String createParkingsTable = "CREATE TABLE " + TABLE_PARKINGS + " (" +
                COLUMN_PARKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_PARKING_NAME + " TEXT NOT NULL, " +
                COLUMN_PARKING_ADDRESS + " TEXT NOT NULL, " +
                COLUMN_PARKING_CITY + " TEXT NOT NULL, " +
                COLUMN_PARKING_PRICE + " REAL NOT NULL, " +
                COLUMN_PARKING_PLACES + " INTEGER NOT NULL, " +
                COLUMN_PARKING_RATING + " REAL NOT NULL, " +
                COLUMN_PARKING_REVIEWS + " INTEGER NOT NULL, " +
                COLUMN_PARKING_DESC + " TEXT NOT NULL, " +
                COLUMN_PARKING_HOURS + " TEXT NOT NULL, " +
                COLUMN_PARKING_IMAGE + " TEXT);";

        // Create Table Reservations
        String createReservationsTable = "CREATE TABLE " + TABLE_RESERVATIONS + " (" +
                COLUMN_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_RES_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_RES_PARKING_ID + " INTEGER NOT NULL, " +
                COLUMN_RES_DATE + " TEXT NOT NULL, " +
                COLUMN_RES_START_TIME + " TEXT NOT NULL, " +
                COLUMN_RES_DURATION + " INTEGER NOT NULL, " +
                COLUMN_RES_TOTAL_PRICE + " REAL NOT NULL, " +
                COLUMN_RES_STATUS + " TEXT NOT NULL, " +
                COLUMN_RES_VEHICLE_ID + " INTEGER, " +
                "FOREIGN KEY(" + COLUMN_RES_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY(" + COLUMN_RES_PARKING_ID + ") REFERENCES " + TABLE_PARKINGS + "(" + COLUMN_PARKING_ID + "));";

        db.execSQL(createUsersTable);
        db.execSQL(createParkingsTable);
        db.execSQL(createReservationsTable);
        db.execSQL(CREATE_VEHICLES_TABLE);
        db.execSQL(CREATE_PAYMENTS_TABLE);

        // Seed Initial Parkings Data (Figma design parkings)
        seedParkings(db);
        seedNouveauxParkings(db);
    }

    private void seedParkings(SQLiteDatabase db) {
        ContentValues p1 = new ContentValues();
        p1.put(COLUMN_PARKING_NAME, "Centre-ville Tunis");
        p1.put(COLUMN_PARKING_ADDRESS, "Avenue de Carthage, Tunis 1000");
        p1.put(COLUMN_PARKING_CITY, "Tunis");
        p1.put(COLUMN_PARKING_PRICE, 2.0);
        p1.put(COLUMN_PARKING_PLACES, 12);
        p1.put(COLUMN_PARKING_RATING, 4.8);
        p1.put(COLUMN_PARKING_REVIEWS, 128);
        p1.put(COLUMN_PARKING_DESC, "Un parking facile d’accès, idéal pour vos déplacements à Tunis. Réservez votre place et arrivez l’esprit tranquille.");
        p1.put(COLUMN_PARKING_HOURS, "06:00 – 23:00");
        p1.put(COLUMN_PARKING_IMAGE, "parking_tunis");
        db.insert(TABLE_PARKINGS, null, p1);

        ContentValues p2 = new ContentValues();
        p2.put(COLUMN_PARKING_NAME, "Lac Tunis");
        p2.put(COLUMN_PARKING_ADDRESS, "Les Berges du Lac 1");
        p2.put(COLUMN_PARKING_CITY, "Tunis");
        p2.put(COLUMN_PARKING_PRICE, 3.0);
        p2.put(COLUMN_PARKING_PLACES, 8);
        p2.put(COLUMN_PARKING_RATING, 4.7);
        p2.put(COLUMN_PARKING_REVIEWS, 95);
        p2.put(COLUMN_PARKING_DESC, "Parking sécurisé aux Berges du Lac avec surveillance 24/7 et accès rapide aux commerces.");
        p2.put(COLUMN_PARKING_HOURS, "07:00 – 00:00");
        p2.put(COLUMN_PARKING_IMAGE, "parking_lac");
        db.insert(TABLE_PARKINGS, null, p2);

        ContentValues p3 = new ContentValues();
        p3.put(COLUMN_PARKING_NAME, "Université Ain Zaghouan");
        p3.put(COLUMN_PARKING_ADDRESS, "Aïn Zaghouan, Tunis");
        p3.put(COLUMN_PARKING_CITY, "Tunis");
        p3.put(COLUMN_PARKING_PRICE, 1.5);
        p3.put(COLUMN_PARKING_PLACES, 20);
        p3.put(COLUMN_PARKING_RATING, 4.6);
        p3.put(COLUMN_PARKING_REVIEWS, 64);
        p3.put(COLUMN_PARKING_DESC, "Stationnement spacieux et économique à proximité des facultés et résidences de Ain Zaghouan.");
        p3.put(COLUMN_PARKING_HOURS, "06:00 – 22:00");
        p3.put(COLUMN_PARKING_IMAGE, "parking_zaghouan");
        db.insert(TABLE_PARKINGS, null, p3);
    }

    // Version 1 -> 2 : on ajoute les véhicules, les paiements et la colonne vehicle_id.
    // Version 2 -> 3 : on ajoute les parkings de Sfax, Sousse, Bizerte et Nabeul.
    // Les utilisateurs, parkings et réservations déjà enregistrés sont gardés.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COLUMN_RES_VEHICLE_ID + " INTEGER");
            db.execSQL(CREATE_VEHICLES_TABLE);
            db.execSQL(CREATE_PAYMENTS_TABLE);
        }
        if (oldVersion < 3) {
            seedNouveauxParkings(db);
        }
    }

    // Ajoute un parking dans la table
    private void ajouterParking(SQLiteDatabase db, String nom, String adresse, String ville,
                                double prix, int places, double note, int avis,
                                String description, String horaires) {
        ContentValues p = new ContentValues();
        p.put(COLUMN_PARKING_NAME, nom);
        p.put(COLUMN_PARKING_ADDRESS, adresse);
        p.put(COLUMN_PARKING_CITY, ville);
        p.put(COLUMN_PARKING_PRICE, prix);
        p.put(COLUMN_PARKING_PLACES, places);
        p.put(COLUMN_PARKING_RATING, note);
        p.put(COLUMN_PARKING_REVIEWS, avis);
        p.put(COLUMN_PARKING_DESC, description);
        p.put(COLUMN_PARKING_HOURS, horaires);
        db.insert(TABLE_PARKINGS, null, p);
    }

    // Les parkings des autres villes (version 3)
    private void seedNouveauxParkings(SQLiteDatabase db) {
        ajouterParking(db, "Centre-ville Sfax", "Avenue Habib Bourguiba, Sfax 3000", "Sfax",
                1.5, 25, 4.5, 72,
                "Parking en plein centre de Sfax, à deux pas des commerces et de la médina.",
                "06:00 – 22:00");
        ajouterParking(db, "Gare de Sfax", "Place de la Gare, Sfax 3000", "Sfax",
                1.0, 30, 4.3, 41,
                "Stationnement pratique pour prendre le train, avec accès rapide à la gare.",
                "05:00 – 23:00");
        ajouterParking(db, "Port El Kantaoui", "Port El Kantaoui, Hammam Sousse", "Sousse",
                2.5, 15, 4.7, 88,
                "Parking surveillé près du port de plaisance, des restaurants et de la plage.",
                "07:00 – 01:00");
        ajouterParking(db, "Médina de Sousse", "Boulevard Hassouna Ayachi, Sousse 4000", "Sousse",
                2.0, 10, 4.4, 53,
                "Un parking proche de la médina et de ses souks, idéal pour une visite à pied.",
                "07:00 – 23:00");
        ajouterParking(db, "Corniche de Bizerte", "Corniche, Bizerte 7000", "Bizerte",
                1.5, 18, 4.6, 60,
                "Parking face à la mer, près du Vieux Port et des cafés de la corniche.",
                "06:00 – 00:00");
        ajouterParking(db, "Centre-ville Nabeul", "Avenue Habib Thameur, Nabeul 8000", "Nabeul",
                1.5, 14, 4.2, 35,
                "Stationnement simple et économique près du marché et des boutiques d’artisanat.",
                "06:00 – 21:00");
    }
}
