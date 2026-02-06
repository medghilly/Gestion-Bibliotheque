package ui;

import dao.GestionnaireVentes;
import exception.ValidationException;
import model.Adherent;
import model.Livre;
import model.Vente;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class FormulaireVente extends JDialog {
    private JComboBox<Livre> comboLivre;
    private JComboBox<Adherent> comboAdherent;
    private JTextField champMontant;
    private JButton btnValider;

    private GestionnaireVentes gestionnaire;
    private GestionVentesUI parent;

    public FormulaireVente(GestionVentesUI parent,
                           GestionnaireVentes gestionnaire,
                           List<Livre> livres,
                           List<Adherent> adherents) {

        super((JFrame) SwingUtilities.getWindowAncestor(parent), "Nouvelle Vente", true);
        this.parent = parent;
        this.gestionnaire = gestionnaire;

        setSize(420, 260);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // 🔤 Titre en haut
        JLabel titre = new JLabel("💰 Nouvelle Vente", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titre, BorderLayout.NORTH);

        // 📋 Formulaire
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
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

        champMontant = new JTextField();

        formPanel.add(new JLabel("Livre :"));
        formPanel.add(comboLivre);
        formPanel.add(new JLabel("Adhérent :"));
        formPanel.add(comboAdherent);
        formPanel.add(new JLabel("Montant (€) :"));
        formPanel.add(champMontant);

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
            double montant = Double.parseDouble(champMontant.getText().trim());

            if (livre == null || adherent == null) {
                throw new ValidationException("Veuillez sélectionner un livre et un adhérent.");
            }

            Vente vente = new Vente(
                    livre.getIdentifiant(),
                    adherent.getIdentifiant(),
                    montant,
                    new Date(System.currentTimeMillis())
            );

            vente.valider(); // ✅ Validation métier

            gestionnaire.ajouter(vente);

            JOptionPane.showMessageDialog(this, "Vente enregistrée avec succès !");
            parent.rafraichirTableau();
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Montant invalide : veuillez saisir un nombre.", "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur de validation", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
