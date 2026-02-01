package models;

import java.sql.Date;

public class PFE {
    private int idPFE;
    private String titre;
    private String description;
    private String etat;
    private Date dateSoutenance;
    private int idEtudiant;
    private int idEncadreur;

    // Attributs supplémentaires pour l'affichage
    private String nomEtudiant;
    private String nomEncadreur;

    // Constructeurs
    public PFE() {}

    public PFE(String titre, String description, String etat, Date dateSoutenance,
               int idEtudiant, int idEncadreur) {
        this.titre = titre;
        this.description = description;
        this.etat = etat;
        this.dateSoutenance = dateSoutenance;
        this.idEtudiant = idEtudiant;
        this.idEncadreur = idEncadreur;
    }

    public PFE(int idPFE, String titre, String description, String etat, Date dateSoutenance,
               int idEtudiant, int idEncadreur) {
        this.idPFE = idPFE;
        this.titre = titre;
        this.description = description;
        this.etat = etat;
        this.dateSoutenance = dateSoutenance;
        this.idEtudiant = idEtudiant;
        this.idEncadreur = idEncadreur;
    }

    // Getters et Setters
    public int getIdPFE() { return idPFE; }
    public void setIdPFE(int idPFE) { this.idPFE = idPFE; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }

    public Date getDateSoutenance() { return dateSoutenance; }
    public void setDateSoutenance(Date dateSoutenance) { this.dateSoutenance = dateSoutenance; }

    public int getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(int idEtudiant) { this.idEtudiant = idEtudiant; }

    public int getIdEncadreur() { return idEncadreur; }
    public void setIdEncadreur(int idEncadreur) { this.idEncadreur = idEncadreur; }

    public String getNomEtudiant() { return nomEtudiant; }
    public void setNomEtudiant(String nomEtudiant) { this.nomEtudiant = nomEtudiant; }

    public String getNomEncadreur() { return nomEncadreur; }
    public void setNomEncadreur(String nomEncadreur) { this.nomEncadreur = nomEncadreur; }

    @Override
    public String toString() {
        return titre + " - " + etat;
    }
}