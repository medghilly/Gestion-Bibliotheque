package model;

import exception.ValidationException;

public class Livre extends Entite {
    private String titre;
    private String auteur;
    private String categorie;
    private String statut;

    public Livre(String isbn, String titre, String auteur, String categorie, String statut) {
        super(isbn);
        this.titre = titre;
        this.auteur = auteur;
        this.categorie = categorie;
        this.statut = statut;
    }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String getDetails() {
        return "ISBN: " + identifiant +
                ", Titre: " + titre +
                ", Auteur: " + auteur +
                ", Catégorie: " + categorie +
                ", Statut: " + statut;
    }

    @Override
    public String toString() {
        return identifiant + " - " + titre;
    }


    @Override
    public void valider() throws ValidationException {
        if (identifiant == null || !identifiant.matches("L\\d{2,3}")) {
            throw new ValidationException("L'identifiant doit commencer par 'L' suivi de 2 ou 3 chiffres.");
        }
        if (titre == null || titre.trim().isEmpty()) {
            throw new ValidationException("Le titre du livre est obligatoire.");
        }
        if (auteur == null || !auteur.matches("[a-zA-ZÀ-ÿ\\s'-]+")) {
            throw new ValidationException("Le nom de l'auteur est invalide. Il doit contenir uniquement des lettres.");
        }
        if (categorie == null || !categorie.matches("[a-zA-ZÀ-ÿ\\s'-]+")) {
            throw new ValidationException("La catégorie est invalide. Elle doit contenir uniquement des lettres.");
        }
        if (statut == null || statut.trim().isEmpty()) {
            throw new ValidationException("Le statut du livre est obligatoire.");
        }
    }
}
