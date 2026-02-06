package ui;

import dao.GestionnaireAdherents;
import model.Adherent;
import exception.DatabaseException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class GestionAdherentsUI extends JPanel {
    private GestionnaireAdherents gestionnaire;
    private JTable tableAdherents;
    private DefaultTableModel tableModel;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnHistorique;
    private JTextField champRecherche;

    public GestionAdherentsUI() {
        try {
            gestionnaire = new GestionnaireAdherents();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur de connexion à la base : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setLayout(new BorderLayout());

        // 🔤 Titre stylisé en haut
        JLabel titre = new JLabel("👥 Gestion des Adhérents", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titre, BorderLayout.NORTH);

        // 📋 Tableau
        tableModel = new DefaultTableModel(new String[]{"ID", "Nom", "Email", "Statut"}, 0);
        tableAdherents = new JTable(tableModel);
        tableAdherents.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tableAdherents.setRowHeight(22);
        add(new JScrollPane(tableAdherents), BorderLayout.CENTER);

        // 🔘 Boutons et champ de recherche
        champRecherche = new JTextField(10);
        btnAjouter = new JButton("Ajouter");
        btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");
        btnHistorique = new JButton("Historique");

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("🔎 Rechercher par ID :"));
        panel.add(champRecherche);
        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnHistorique);

        add(panel, BorderLayout.SOUTH);

        // Actions
        btnAjouter.addActionListener(e -> new FormulaireAdherent(this, gestionnaire, null).setVisible(true));

        btnModifier.addActionListener(e -> {
            int i = tableAdherents.getSelectedRow();
            if (i >= 0) {
                try {
                    String id = (String) tableModel.getValueAt(i, 0);
                    Adherent a = gestionnaire.rechercher(id);
                    new FormulaireAdherent(this, gestionnaire, a).setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner un adhérent à modifier.", "Alerte", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnSupprimer.addActionListener(e -> {
            int i = tableAdherents.getSelectedRow();
            if (i >= 0) {
                try {
                    String id = (String) tableModel.getValueAt(i, 0);
                    gestionnaire.supprimer(id);
                    rafraichirTableau();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner un adhérent à supprimer.", "Alerte", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHistorique.addActionListener(e -> {
            int index = tableAdherents.getSelectedRow();
            if (index >= 0) {
                String id = (String) tableModel.getValueAt(index, 0);
                String nom = (String) tableModel.getValueAt(index, 1);
                new HistoriqueAdherentUI(id, nom).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Sélectionnez un adhérent.", "Erreur", JOptionPane.WARNING_MESSAGE);
            }
        });

        rafraichirTableau();
    }

    public void rafraichirTableau() {
        tableModel.setRowCount(0);
        try {
            List<Adherent> liste = gestionnaire.getTousLesAdherents();
            for (Adherent a : liste) {
                tableModel.addRow(new Object[]{
                        a.getIdentifiant(), a.getNom(), a.getEmail(), a.getStatut()
                });
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, "Erreur base de données : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
