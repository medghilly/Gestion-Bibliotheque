package dao;

import model.Adherent;
import interfaces.GestionnaireEntite;
import exception.ValidationException;
import exception.DatabaseException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestionnaireAdherents implements GestionnaireEntite<Adherent> {
    private Connection connexion;

    public GestionnaireAdherents() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/biblio?useSSL=false";
        connexion = DriverManager.getConnection(url, "root", "");
    }

    @Override
    public void ajouter(Adherent adherent) throws Exception {
        adherent.valider();

        String sql = "INSERT INTO adherents (id, nom, email, statut,code_secret) VALUES (?, ?, ?, ?,?)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, adherent.getIdentifiant());
            stmt.setString(2, adherent.getNom());
            stmt.setString(3, adherent.getEmail());
            stmt.setString(4, adherent.getStatut());
            stmt.setString(5, adherent.getCodeSecret());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de l'ajout de l'adhérent.", e);
        }
    }

    @Override
    public void modifier(String id, Adherent adherent) throws Exception {
        adherent.valider();

        String sql = "UPDATE adherents SET nom = ?, email = ?, statut = ? WHERE id = ?";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, adherent.getNom());
            stmt.setString(2, adherent.getEmail());
            stmt.setString(3, adherent.getStatut());
            stmt.setString(4, id);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la modification de l'adhérent.", e);
        }
    }

    @Override
    public void supprimer(String id) throws Exception {
        String sql = "DELETE FROM adherents WHERE id = ?";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la suppression de l'adhérent.", e);
        }
    }

    @Override
    public Adherent rechercher(String id) throws Exception {
        String sql = "SELECT * FROM adherents WHERE id = ?";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Adherent(
                        rs.getString("id"),
                        rs.getString("nom"),
                        rs.getString("email"),
                        rs.getString("statut"),
                        rs.getString("code_secret"));
            }
            throw new ValidationException("Adhérent non trouvé : " + id);
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la recherche de l'adhérent.", e);
        }
    }

    public List<Adherent> getTousLesAdherents() throws DatabaseException {
        List<Adherent> list = new ArrayList<>();
        String sql = "SELECT * FROM adherents";
        try (Statement stmt = connexion.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Adherent(
                        rs.getString("id"),
                        rs.getString("nom"),
                        rs.getString("email"),
                        rs.getString("statut"),
                        rs.getString("code_secret")

                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la récupération des adhérents.", e);
        }
        return list;
    }
}
