package dao;

import model.Emprunt;
import exception.ValidationException;
import exception.DatabaseException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestionnaireEmprunts {
    private Connection connexion;

    public GestionnaireEmprunts() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/biblio?useSSL=false";
        connexion = DriverManager.getConnection(url, "root", "");
    }

    public void ajouter(Emprunt emprunt) throws DatabaseException, ValidationException {
        emprunt.valider(); // ✅ validation métier

        String sql = "INSERT INTO emprunts (id_livre, id_adherent, date_emprunt) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, emprunt.getIdLivre());
            stmt.setString(2, emprunt.getIdAdherent());
            stmt.setDate(3, emprunt.getDateEmprunt());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de l'ajout de l'emprunt.", e);
        }
    }

    public void enregistrerRetour(int idEmprunt, Date dateRetour) throws DatabaseException {
        String sql = "UPDATE emprunts SET date_retour = ? WHERE id = ?";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setDate(1, dateRetour);
            stmt.setInt(2, idEmprunt);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de l'enregistrement du retour.", e);
        }
    }

    public List<Emprunt> getTousLesEmprunts() throws DatabaseException {
        List<Emprunt> liste = new ArrayList<>();
        String sql = "SELECT * FROM emprunts";
        try (Statement stmt = connexion.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Emprunt(
                        rs.getInt("id"),
                        rs.getString("id_livre"),
                        rs.getString("id_adherent"),
                        rs.getDate("date_emprunt"),
                        rs.getDate("date_retour")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la récupération des emprunts.", e);
        }
        return liste;
    }
    public List<Emprunt> historiqueParAdherent(String idAdherent) throws DatabaseException {
        List<Emprunt> liste = new ArrayList<>();
        String sql = "SELECT e.*, l.titre FROM emprunts e JOIN livres l ON e.id_livre = l.isbn WHERE e.id_adherent = ?";

        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, idAdherent);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Emprunt e = new Emprunt(
                        rs.getInt("id"),
                        rs.getString("id_livre"),
                        rs.getString("id_adherent"),
                        rs.getDate("date_emprunt"),
                        rs.getDate("date_retour")
                );
                e.setTitreLivre(rs.getString("titre"));
                liste.add(e);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la récupération de l'historique.", e);
        }

     return liste;
    }

}
