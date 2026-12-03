package com.example.parkfinder;

// Le paiement d'une réservation
public class Paiement {

    // Les 3 moyens de paiement (c'est ce qui est enregistré dans la base)
    public static final String CARTE = "CARD";
    public static final String D17 = "D17";
    public static final String ESPECES = "CASH";

    private long id;
    private long reservationId;
    private long userId;
    private String methode;
    private double montant;
    private String date; // exemple : 28/11/2026 15:39

    // Rempli par la requête avec jointure (pour l'affichage seulement)
    private String nomParking;

    public Paiement() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getReservationId() {
        return reservationId;
    }

    public void setReservationId(long reservationId) {
        this.reservationId = reservationId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getMethode() {
        return methode;
    }

    public void setMethode(String methode) {
        this.methode = methode;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNomParking() {
        return nomParking;
    }

    public void setNomParking(String nomParking) {
        this.nomParking = nomParking;
    }
}
