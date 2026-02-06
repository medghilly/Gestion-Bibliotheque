package ui;

import dao.GestionnaireAdherents;
import dao.GestionnaireEmprunts;
import dao.GestionnaireLivres;
import model.Emprunt;
import model.Adherent;
import model.Livre;
import exception.DatabaseException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class GestionEmpruntsUI extends JPanel {
    private GestionnaireEmprunts gestionnaire;
    private GestionnaireAdherents gestionAdherents;
    private GestionnaireLivres gestionLivres;

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAjouter, btnRetour, btnActualiser;

    public GestionEmpruntsUI() {
        try {
            gestionnaire = new GestionnaireEmprunts();
            gestionAdherents = new GestionnaireAdherents();
            gestionLivres = new GestionnaireLivres();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur d'initialisation : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }

        setLayout(new BorderLayout());

        // 🔤 Titre en haut
        JLabel titre = new JLabel("📕 Gestion des Emprunts", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titre, BorderLayout.NORTH);

        // 📋 Tableau
        tableModel = new DefaultTableModel(new String[]{"ID", "Livre", "Adhérent", "Date Emprunt", "Date Retour"}, 0);
        table = new JTable(tableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(22);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 🔘 Boutons
        btnAjouter = new JButton("Nouvel Emprunt");
        btnRetour = new JButton("Enregistrer Retour");
        btnActualiser = new JButton("Actualiser");

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(btnAjouter);
        panel.add(btnRetour);
        panel.add(btnActualiser);
        add(panel, BorderLayout.SOUTH);

        // Actions
        btnAjouter.addActionListener(e -> {
            try {
                List<Livre> livres = gestionLivres.getTousLesLivres();
                List<Adherent> adherents = gestionAdherents.getTousLesAdherents();
                new FormulaireEmprunt(this, gestionnaire, livres, adherents).setVisible(true);
            } catch (DatabaseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors du chargement des données : " + ex.getMessage(),
                        "Erreur base de données",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRetour.addActionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                try {
                    int idEmprunt = (int) tableModel.getValueAt(i, 0);
                    gestionnaire.enregistrerRetour(idEmprunt, new Date(System.currentTimeMillis()));
                    String idLivre = (String) tableModel.getValueAt(i, 1);
                    marquerLivreCommeDisponible(idLivre);
                    rafraichirTableau();
                } catch (DatabaseException ex) {
                    JOptionPane.showMessageDialog(this, "Erreur retour : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner un emprunt à marquer comme retourné.", "Alerte", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnActualiser.addActionListener(e -> rafraichirTableau());

        rafraichirTableau();
    }

    public void rafraichirTableau() {
        tableModel.setRowCount(0);
        try {
            List<Emprunt> liste = gestionnaire.getTousLesEmprunts();
            for (Emprunt e : liste) {
                tableModel.addRow(new Object[]{
                        e.getId(),
                        e.getIdLivre(),
                        e.getIdAdherent(),
                        e.getDateEmprunt(),
                        e.getDateRetour() == null ? "En cours" : e.getDateRetour()
                });
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement emprunts : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void marquerLivreCommeEmprunte(String idLivre) {
        try {
            Livre livre = gestionLivres.rechercher(idLivre);
            livre.setStatut("Emprunté");
            gestionLivres.modifier(idLivre, livre);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur changement statut : " + e.getMessage());
        }
    }

    public void marquerLivreCommeDisponible(String idLivre) {
        try {
            Livre livre = gestionLivres.rechercher(idLivre);
            livre.setStatut("Disponible");
            gestionLivres.modifier(idLivre, livre);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur changement statut : " + e.getMessage());
        }
    }
}
