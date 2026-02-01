package models;

import java.sql.Date;

public class Soutenance {
    private int idSoutenance;
    private Date date;
    private String salle;
    private double note;
    private int idPFE;

    // Attributs supplémentaires pour l'affichage
    private String titrePFE;
    private String nomEtudiant;

    // Constructeurs
    public Soutenance() {}

    public Soutenance(Date date, String salle, double note, int idPFE) {
        this.date = date;
        this.salle = salle;
        this.note = note;
        this.idPFE = idPFE;
    }

    public Soutenance(int idSoutenance, Date date, String salle, double note, int idPFE) {
        this.idSoutenance = idSoutenance;
        this.date = date;
        this.salle = salle;
        this.note = note;
        this.idPFE = idPFE;
    }

    // Getters et Setters
    public int getIdSoutenance() { return idSoutenance; }
    public void setIdSoutenance(int idSoutenance) { this.idSoutenance = idSoutenance; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }

    public double getNote() { return note; }
    public void setNote(double note) { this.note = note; }

    public int getIdPFE() { return idPFE; }
    public void setIdPFE(int idPFE) { this.idPFE = idPFE; }

    public String getTitrePFE() { return titrePFE; }
    public void setTitrePFE(String titrePFE) { this.titrePFE = titrePFE; }

    public String getNomEtudiant() { return nomEtudiant; }
    public void setNomEtudiant(String nomEtudiant) { this.nomEtudiant = nomEtudiant; }

    @Override
    public String toString() {
        return "Soutenance " + salle + " - " + date + " - Note: " + note;
    }
}
