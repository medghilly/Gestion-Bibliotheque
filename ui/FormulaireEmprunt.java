package ui;

import dao.GestionnaireEmprunts;
import exception.ValidationException;
import model.Adherent;
import model.Emprunt;
import model.Livre;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class FormulaireEmprunt extends JDialog {
    private JComboBox<Livre> comboLivre;
    private JComboBox<Adherent> comboAdherent;
    private JButton btnValider;

    private GestionnaireEmprunts gestionnaire;
    private GestionEmpruntsUI parent;

    public FormulaireEmprunt(GestionEmpruntsUI parent,
                             GestionnaireEmprunts gestionnaire,
                             List<Livre> livres,
                             List<Adherent> adherents) {

        super((JFrame) SwingUtilities.getWindowAncestor(parent), "Nouvel Emprunt", true);
        this.parent = parent;
        this.gestionnaire = gestionnaire;

        setSize(400, 220);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // 🔤 Titre en haut
        JLabel titre = new JLabel("📕 Enregistrement d’un emprunt", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titre, BorderLayout.NORTH);

        // 📋 Formulaire centré
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        formPanel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        comboLivre = new JComboBox<>();
        for (Livre l : livres) {
            if (l.getStatut().equalsIgnoreCase("Disponible")) {
                comboLivre.addItem(l);
            }
        }

        comboAdherent = new JComboBox<>();
        for (Adherent a : adherents) {
            comboAdherent.addItem(a);
        }

        formPanel.add(new JLabel("Livre :"));
        formPanel.add(comboLivre);
        formPanel.add(new JLabel("Adhérent :"));
        formPanel.add(comboAdherent);

        add(formPanel, BorderLayout.CENTER);

        // ✅ Bouton
        btnValider = new JButton("Valider");
        btnValider.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel panelBtn = new JPanel();
        panelBtn.add(btnValider);
        add(panelBtn, BorderLayout.SOUTH);

        btnValider.addActionListener(e -> valider());
    }

    private void valider() {
        try {
            Livre livre = (Livre) comboLivre.getSelectedItem();
            Adherent adherent = (Adherent) comboAdherent.getSelectedItem();

            if (livre == null || adherent == null) {
                throw new ValidationException("Veuillez sélectionner un livre et un adhérent.");
            }

            Emprunt emprunt = new Emprunt(
                    livre.getIdentifiant(),
                    adherent.getIdentifiant(),
                    new Date(System.currentTimeMillis())
            );

            emprunt.valider(); // ✅ validation métier
            gestionnaire.ajouter(emprunt);
            parent.marquerLivreCommeEmprunte(livre.getIdentifiant()); // ✅ met à jour le statut

            JOptionPane.showMessageDialog(this, "Emprunt enregistré !");
            parent.rafraichirTableau();
            dispose();

        } catch (ValidationException ve) {
            JOptionPane.showMessageDialog(this, ve.getMessage(), "Erreur de validation", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
