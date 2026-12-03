package com.example.parkfinder;

// Une réservation de place dans un parking
public class Reservation {

    // Les 3 statuts possibles (c'est ce qui est enregistré dans la base)
    public static final String ATTENTE = "PENDING";   // réservée, pas encore payée
    public static final String PAYEE = "PAID";        // payée
    public static final String ANNULEE = "CANCELLED"; // annulée

    private long id;
    private long userId;
    private long parkingId;
    private String date;        // exemple : 28/11/2026
    private String heure;       // exemple : 14:30
    private int dureeHeures;
    private double prixTotal;
    private String statut;
    private long vehiculeId;    // -1 si aucun véhicule

    // Remplis par les requêtes avec jointure (pour l'affichage seulement)
    private String nomParking;
    private String plaque;

    public Reservation() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getParkingId() {
        return parkingId;
    }

    public void setParkingId(long parkingId) {
        this.parkingId = parkingId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getHeure() {
        return heure;
    }

    public void setHeure(String heure) {
        this.heure = heure;
    }

    public int getDureeHeures() {
        return dureeHeures;
    }

    public void setDureeHeures(int dureeHeures) {
        this.dureeHeures = dureeHeures;
    }

    public double getPrixTotal() {
        return prixTotal;
    }

    public void setPrixTotal(double prixTotal) {
        this.prixTotal = prixTotal;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public long getVehiculeId() {
        return vehiculeId;
    }

    public void setVehiculeId(long vehiculeId) {
        this.vehiculeId = vehiculeId;
    }

    public String getNomParking() {
        return nomParking;
    }

    public void setNomParking(String nomParking) {
        this.nomParking = nomParking;
    }

    public String getPlaque() {
        return plaque;
    }

    public void setPlaque(String plaque) {
        this.plaque = plaque;
    }
}
