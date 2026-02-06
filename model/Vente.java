package model;

import java.sql.Date;
import exception.ValidationException;

public class Vente {
    private int id;
    private String idLivre;
    private String idAdherent;
    private double montant;
    private Date dateVente;

    public Vente(int id, String idLivre, String idAdherent, double montant, Date dateVente) {
        this.id = id;
        this.idLivre = idLivre;
        this.idAdherent = idAdherent;
        this.montant = montant;
        this.dateVente = dateVente;
    }

    public Vente(String idLivre, String idAdherent, double montant, Date dateVente) {
        this(0, idLivre, idAdherent, montant, dateVente);
    }

    public int getId() { return id; }
    public String getIdLivre() { return idLivre; }
    public String getIdAdherent() { return idAdherent; }
    public double getMontant() { return montant; }
    public Date getDateVente() { return dateVente; }

    public void setMontant(double montant) { this.montant = montant; }
    public void setDateVente(Date dateVente) { this.dateVente = dateVente; }

    // ✅ Validation métier
    public void valider() throws ValidationException {
        if (idLivre == null || idLivre.trim().isEmpty()) {
            throw new ValidationException("Le livre est obligatoire pour la vente.");
        }
        if (idAdherent == null || idAdherent.trim().isEmpty()) {
            throw new ValidationException("L'adhérent est obligatoire pour la vente.");
        }
        if (montant <= 0) {
            throw new ValidationException("Le montant doit être strictement supérieur à 0.");
        }
        if (dateVente == null) {
            throw new ValidationException("La date de vente est obligatoire.");
        }
    }
}
