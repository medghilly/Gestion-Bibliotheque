package ui;

import dao.GestionnaireLivres;
import dao.GestionnaireEmprunts;
import dao.GestionnaireVentes;
import exception.DatabaseException;
import model.Livre;
import model.Emprunt;
import model.Vente;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatistiquesUI extends JPanel {

    private JLabel lblTotalLivres, lblDisponibles, lblEmpruntes;
    private JLabel lblTotalEmprunts, lblTotalVentes;
    private JLabel lblCatPlusEmpruntee, lblCatPlusVendue;

    public StatistiquesUI() {
        setLayout(new BorderLayout());

        // 🔤 Titre
        JLabel titre = new JLabel("📊 Statistiques Générales", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 20));
        titre.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        add(titre, BorderLayout.NORTH);

        // 📋 Contenu
        JPanel panelStats = new JPanel(new GridLayout(7, 1, 10, 10));
        panelStats.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));

        lblTotalLivres = new JLabel();
        lblDisponibles = new JLabel();
        lblEmpruntes = new JLabel();
        lblTotalEmprunts = new JLabel();
        lblTotalVentes = new JLabel();
        lblCatPlusEmpruntee = new JLabel();
        lblCatPlusVendue = new JLabel();

        panelStats.add(formatPanel(lblTotalLivres));
        panelStats.add(formatPanel(lblDisponibles));
        panelStats.add(formatPanel(lblEmpruntes));
        panelStats.add(formatPanel(lblTotalEmprunts));
        panelStats.add(formatPanel(lblTotalVentes));
        panelStats.add(formatPanel(lblCatPlusEmpruntee));
        panelStats.add(formatPanel(lblCatPlusVendue));

        add(panelStats, BorderLayout.CENTER);

        chargerStatistiques();
    }

    private JPanel formatPanel(JLabel label) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        panel.add(label);
        return panel;
    }

    private void chargerStatistiques() {
        try {
            GestionnaireLivres livresDAO = new GestionnaireLivres();
            GestionnaireEmprunts empruntsDAO = new GestionnaireEmprunts();
            GestionnaireVentes ventesDAO = new GestionnaireVentes();

            List<Livre> livres = livresDAO.getTousLesLivres();
            List<Emprunt> emprunts = empruntsDAO.getTousLesEmprunts();
            List<Vente> ventes = ventesDAO.getToutesLesVentes();

            int totalLivres = livres.size();
            int disponibles = 0;
            int empruntes = 0;
            Map<String, Integer> empruntParCategorie = new HashMap<>();
            Map<String, Integer> venteParCategorie = new HashMap<>();

            for (Livre l : livres) {
                if (l.getStatut().equalsIgnoreCase("Disponible")) disponibles++;
                if (l.getStatut().equalsIgnoreCase("Emprunté")) empruntes++;

                empruntParCategorie.put(l.getCategorie(),
                        empruntParCategorie.getOrDefault(l.getCategorie(), 0) + (
                                l.getStatut().equalsIgnoreCase("Emprunté") ? 1 : 0
                        ));

                venteParCategorie.put(l.getCategorie(),
                        venteParCategorie.getOrDefault(l.getCategorie(), 0));
            }

            for (Vente v : ventes) {
                Livre livre = livres.stream().filter(l -> l.getIdentifiant().equals(v.getIdLivre())).findFirst().orElse(null);
                if (livre != null) {
                    String cat = livre.getCategorie();
                    venteParCategorie.put(cat, venteParCategorie.getOrDefault(cat, 0) + 1);
                }
            }

            lblTotalLivres.setText("📚 Total de livres : " + totalLivres);
            lblDisponibles.setText("🟢 Livres disponibles : " + disponibles);
            lblEmpruntes.setText("🔴 Livres empruntés : " + empruntes);
            lblTotalEmprunts.setText("🔄 Total des emprunts : " + emprunts.size());
            lblTotalVentes.setText("💰 Total des ventes : " + ventes.size());
            lblCatPlusEmpruntee.setText("📈 Catégorie la plus empruntée : " + maxKey(empruntParCategorie));
            lblCatPlusVendue.setText("📈 Catégorie la plus vendue : " + maxKey(venteParCategorie));

        } catch (DatabaseException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement statistiques : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String maxKey(Map<String, Integer> map) {
        return map.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Aucune donnée");
    }
}
