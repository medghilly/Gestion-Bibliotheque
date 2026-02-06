package ui;

import dao.GestionnaireAdherents;
import dao.GestionnaireLivres;
import dao.GestionnaireVentes;
import exception.DatabaseException;
import model.Adherent;
import model.Livre;
import model.Vente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GestionVentesUI extends JPanel {
    private GestionnaireVentes gestionnaire;
    private GestionnaireLivres gestionnaireLivres;
    private GestionnaireAdherents gestionnaireAdherents;

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnNouvelleVente;

    public GestionVentesUI() {
        try {
            gestionnaire = new GestionnaireVentes();
            gestionnaireLivres = new GestionnaireLivres();
            gestionnaireAdherents = new GestionnaireAdherents();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur d'initialisation : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }

        setLayout(new BorderLayout());

        // 🔤 Titre
        JLabel titre = new JLabel("💰 Gestion des Ventes", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titre, BorderLayout.NORTH);

        // 📋 Tableau
        tableModel = new DefaultTableModel(new String[]{"ID", "Livre", "Adhérent", "Montant (€)", "Date Vente"}, 0);
        table = new JTable(tableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(22);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 🔘 Bouton
        btnNouvelleVente = new JButton("Nouvelle Vente");
        btnNouvelleVente.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel panelHaut = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelHaut.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelHaut.add(btnNouvelleVente);
        add(panelHaut, BorderLayout.SOUTH);

        btnNouvelleVente.addActionListener(e -> {
            try {
                List<Livre> livres = gestionnaireLivres.getTousLesLivres();
                List<Adherent> adherents = gestionnaireAdherents.getTousLesAdherents();
                new FormulaireVente(this, gestionnaire, livres, adherents).setVisible(true);
            } catch (DatabaseException ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement des données : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        rafraichirTableau();
    }

    public void rafraichirTableau() {
        tableModel.setRowCount(0);
        try {
            List<Vente> ventes = gestionnaire.getToutesLesVentes();
            for (Vente v : ventes) {
                tableModel.addRow(new Object[]{
                        v.getId(),
                        v.getIdLivre(),
                        v.getIdAdherent(),
                        String.format("%.2f", v.getMontant()),
                        v.getDateVente()
                });
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'affichage des ventes : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
