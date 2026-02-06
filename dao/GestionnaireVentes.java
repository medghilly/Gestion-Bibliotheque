package dao;

import model.Vente;
import exception.ValidationException;
import exception.DatabaseException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestionnaireVentes {
    private Connection connexion;

    public GestionnaireVentes() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/biblio?useSSL=false";
        connexion = DriverManager.getConnection(url, "root", "");
    }

    public void ajouter(Vente vente) throws ValidationException, DatabaseException {
        vente.valider();

        String sql = "INSERT INTO ventes (id_livre, id_adherent, montant, date_vente) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connexion.prepareStatement(sql)) {
            stmt.setString(1, vente.getIdLivre());
            stmt.setString(2, vente.getIdAdherent());
            stmt.setDouble(3, vente.getMontant());
            stmt.setDate(4, vente.getDateVente());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de l'enregistrement de la vente.", e);
        }
    }

    public List<Vente> getToutesLesVentes() throws DatabaseException {
        List<Vente> ventes = new ArrayList<>();
        String sql = "SELECT * FROM ventes";
        try (Statement stmt = connexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ventes.add(new Vente(
                        rs.getInt("id"),
                        rs.getString("id_livre"),
                        rs.getString("id_adherent"),
                        rs.getDouble("montant"),
                        rs.getDate("date_vente")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la récupération des ventes.", e);
        }
        return ventes;
    }
}
