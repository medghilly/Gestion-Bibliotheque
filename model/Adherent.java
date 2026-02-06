package model;

import exception.ValidationException;

public class Adherent extends Entite {
    private String nom;
    private String email;
    private String statut;
    private String codeSecret;

    public Adherent(String id, String nom, String email, String statut, String codeSecret) {
        super(id);
        this.nom = nom;
        this.email = email;
        this.statut = statut;
        this.codeSecret = codeSecret;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getCodeSecret() {
        return codeSecret;
    }

    public void setCodeSecret(String codeSecret) {
        this.codeSecret = codeSecret;
    }

    @Override
    public String getDetails() {
        return "ID: " + identifiant + ", Nom: " + nom + ", Email: " + email + ", Statut: " + statut;
    }

    @Override
    public String toString() {
        return identifiant + " - " + nom;
    }

    @Override
    public void valider() throws ValidationException {
        if (identifiant == null || !identifiant.matches("A\\d{2}")) {
            throw new ValidationException("L'identifiant de l'adhérent doit commencer par 'A' suivi de 2 chiffres.");
        }
        if (nom == null || nom.trim().isEmpty()) {
            throw new ValidationException("Le nom est obligatoire.");
        }
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidationException("L'email est invalide. Exemple : nom@gmail.com");
        }
        if (statut == null || statut.trim().isEmpty()) {
            throw new ValidationException("Le statut est requis.");
        }
    }
}