package ui;

import dao.GestionnaireLivres;
import model.Livre;
import exception.DatabaseException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GestionLivresUI extends JPanel {
    private GestionnaireLivres gestionnaire;
    private JTable tableLivres;
    private DefaultTableModel tableModel;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnRechercher;
    private JTextField champRecherche;
    private JComboBox<String> comboCategorie;

    public GestionLivresUI() {
        try {
            gestionnaire = new GestionnaireLivres();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur de connexion à la base de données : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setLayout(new BorderLayout());

        // 🔤 Titre graphique
        JLabel titre = new JLabel("📚 Gestion des Livres", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titre, BorderLayout.NORTH);

        // 📋 Tableau
        String[] colonnes = {"ISBN", "Titre", "Auteur", "Catégorie", "Statut"};
        tableModel = new DefaultTableModel(colonnes, 0);
        tableLivres = new JTable(tableModel);
        tableLivres.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tableLivres.setRowHeight(22);
        add(new JScrollPane(tableLivres), BorderLayout.CENTER);

        // 🔘 Contrôles
        champRecherche = new JTextField(10);
        comboCategorie = new JComboBox<>(new String[]{"Tous", "Programmation","Roman","Mathématiques","Physique"});
        btnAjouter = new JButton("Ajouter");
        btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");
        btnRechercher = new JButton("Rechercher");

        JPanel panneauControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panneauControles.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panneauControles.add(new JLabel("ISBN :"));
        panneauControles.add(champRecherche);
        panneauControles.add(btnRechercher);
        panneauControles.add(new JLabel("Catégorie :"));
        panneauControles.add(comboCategorie);
        panneauControles.add(btnAjouter);
        panneauControles.add(btnModifier);
        panneauControles.add(btnSupprimer);

        add(panneauControles, BorderLayout.SOUTH);

        // 🎯 Actions
        btnAjouter.addActionListener(e -> ouvrirFormulaireAjout());
        btnModifier.addActionListener(e -> ouvrirFormulaireModification());
        btnSupprimer.addActionListener(e -> supprimerLivre());
        btnRechercher.addActionListener(e -> rechercherLivre());
        comboCategorie.addActionListener(e -> rafraichirTableau());

        rafraichirTableau();
    }

    private void ouvrirFormulaireAjout() {
        new FormulaireLivre(this, gestionnaire, null).setVisible(true);
    }

    private void ouvrirFormulaireModification() {
        int index = tableLivres.getSelectedRow();
        if (index >= 0) {
            String isbn = (String) tableModel.getValueAt(index, 0);
            try {
                Livre livre = gestionnaire.rechercher(isbn);
                new FormulaireLivre(this, gestionnaire, livre).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Sélectionnez un livre à modifier.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerLivre() {
        int index = tableLivres.getSelectedRow();
        try {
            if (index >= 0) {
                String isbn = (String) tableModel.getValueAt(index, 0);
                gestionnaire.supprimer(isbn);
                rafraichirTableau();
            } else {
                throw new Exception("Sélectionnez un livre à supprimer.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechercherLivre() {
        try {
            Livre livre = gestionnaire.rechercher(champRecherche.getText());
            JOptionPane.showMessageDialog(this, livre.getDetails(), "Résultat", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void rafraichirTableau() {
        tableModel.setRowCount(0);
        try {
            for (Livre livre : gestionnaire.getTousLesLivres()) {
                if (comboCategorie.getSelectedItem().equals("Tous") ||
                        livre.getCategorie().equals(comboCategorie.getSelectedItem())) {
                    tableModel.addRow(new Object[]{
                            livre.getIdentifiant(),
                            livre.getTitre(),
                            livre.getAuteur(),
                            livre.getCategorie(),
                            livre.getStatut()
                    });
                }
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des livres : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
