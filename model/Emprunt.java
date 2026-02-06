package model;

import exception.ValidationException;

import java.sql.Date;

public class Emprunt {
    private int id;
    private String idLivre;
    private String idAdherent;
    private Date dateEmprunt;
    private Date dateRetour;

    public Emprunt(int id, String idLivre, String idAdherent, Date dateEmprunt, Date dateRetour) {
        this.id = id;
        this.idLivre = idLivre;
        this.idAdherent = idAdherent;
        this.dateEmprunt = dateEmprunt;
        this.dateRetour = dateRetour;
    }

    public Emprunt(String idLivre, String idAdherent, Date dateEmprunt) {
        this(0, idLivre, idAdherent, dateEmprunt, null);
    }

    public int getId() { return id; }
    public String getIdLivre() { return idLivre; }
    public String getIdAdherent() { return idAdherent; }
    public Date getDateEmprunt() { return dateEmprunt; }
    public Date getDateRetour() { return dateRetour; }
    public void setDateRetour(Date dateRetour) { this.dateRetour = dateRetour; }

    // ✅ Validation métier
    public void valider() throws ValidationException {
        if (idLivre == null || idLivre.trim().isEmpty()) {
            throw new ValidationException("Le livre est obligatoire pour l'emprunt.");
        }
        if (idAdherent == null || idAdherent.trim().isEmpty()) {
            throw new ValidationException("L'adhérent est obligatoire pour l'emprunt.");
        }
        if (dateEmprunt == null) {
            throw new ValidationException("La date d'emprunt est requise.");
        }
    }
    private String titreLivre;

    public String getTitreLivre() {
        return titreLivre;
    }

    public void setTitreLivre(String titreLivre) {
        this.titreLivre =titreLivre;
    }
}
