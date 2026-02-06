package dao;

import model.Livre;
import interfaces.GestionnaireEntite;
import exception.ValidationException;
import exception.DatabaseException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestionnaireLivres implements GestionnaireEntite<Livre> {
    private Connection connexion;

    public GestionnaireLivres() throws SQLException {
        connexion = DriverManager.getConnection("jdbc:mysql://localhost:3306/biblio?useSSL=false", "root", "");
    }

    @Override
    public void ajouter(Livre livre) throws Exception {
        livre.valider(); // ✅ validation métier
        String sql = "INSERT INTO livres (isbn, titre, auteur, categorie, statut) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, livre.getIdentifiant());
            stmt.setString(2, livre.getTitre());
            stmt.setString(3, livre.getAuteur());
            stmt.setString(4, livre.getCategorie());
            stmt.setString(5, livre.getStatut());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de l'ajout du livre.", e);
        }
    }

    @Override
    public void modifier(String id, Livre livre) throws Exception {
        livre.valider();
        String sql = "UPDATE livres SET titre = ?, auteur = ?, categorie = ?, statut = ? WHERE isbn = ?";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getCategorie());
            stmt.setString(4, livre.getStatut());
            stmt.setString(5, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la modification du livre.", e);
        }
    }

    @Override
    public void supprimer(String id) throws Exception {
        String sql = "DELETE FROM livres WHERE isbn = ?";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la suppression du livre.", e);
        }
    }

    @Override
    public Livre rechercher(String id) throws Exception {
        String sql = "SELECT * FROM livres WHERE isbn = ?";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Livre(
                        rs.getString("isbn"),
                        rs.getString("titre"),
                        rs.getString("auteur"),
                        rs.getString("categorie"),
                        rs.getString("statut")
                );
            }
            throw new ValidationException("Livre non trouvé : " + id);
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la recherche du livre.", e);
        }
    }

    public List<Livre> getTousLesLivres() throws DatabaseException {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres";
        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                livres.add(new Livre(
                        rs.getString("isbn"),
                        rs.getString("titre"),
                        rs.getString("auteur"),
                        rs.getString("categorie"),
                        rs.getString("statut")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la récupération des livres.", e);
        }
        return livres;
    }
    public List<Livre> getLivresDisponibles() throws DatabaseException {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE statut = 'Disponible'";

        try (PreparedStatement stmt = connexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                livres.add(new Livre(
                        rs.getString("isbn"),
                        rs.getString("titre"),
                        rs.getString("auteur"),
                        rs.getString("categorie"),
                        rs.getString("statut")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la récupération des livres disponibles.", e);
        }
        return livres;
    }


}
