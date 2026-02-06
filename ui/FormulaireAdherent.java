package ui;

import dao.GestionnaireAdherents;
import model.Adherent;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class FormulaireAdherent extends JDialog {

    private final GestionAdherentsUI parent;
    private final GestionnaireAdherents gestionnaire;
    private final Adherent adherent;

    private final JTextField champId;
    private final JTextField champNom;
    private final JTextField champEmail;
    private JTextField champCodeSecret;
    private final JComboBox<String> comboStatut;
    private final JButton btnValider;

    public FormulaireAdherent(GestionAdherentsUI parent, GestionnaireAdherents gestionnaire, Adherent adherent) {
        super((JFrame) SwingUtilities.getWindowAncestor(parent), true);
        this.parent = parent;
        this.gestionnaire = gestionnaire;
        this.adherent = adherent;

        setTitle(adherent == null ? "Nouvel Adhérent" : "Modifier Adhérent");
        setSize(400, adherent == null ? 350 : 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JLabel titre = new JLabel(adherent == null ? "Ajout d’un nouvel adhérent" : "Modification d’un adhérent", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titre, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(adherent == null ? 5 : 4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        champId = new JTextField(adherent != null ? adherent.getIdentifiant() : "");
        champId.setEnabled(adherent == null);
        champNom = new JTextField(adherent != null ? adherent.getNom() : "");
        champEmail = new JTextField(adherent != null ? adherent.getEmail() : "");
        comboStatut = new JComboBox<>(new String[]{"Actif", "Inactif"});
        if (adherent != null) comboStatut.setSelectedItem(adherent.getStatut());

        formPanel.add(new JLabel("ID :"));
        formPanel.add(champId);
        formPanel.add(new JLabel("Nom :"));
        formPanel.add(champNom);
        formPanel.add(new JLabel("Email :"));
        formPanel.add(champEmail);
        formPanel.add(new JLabel("Statut :"));
        formPanel.add(comboStatut);

        // Champ code secret uniquement en ajout
        if (adherent == null) {
            champCodeSecret = new JTextField(genererCodeSecret());
            champCodeSecret.setEditable(false);
            formPanel.add(new JLabel("Code secret (4 chiffres) :"));
            formPanel.add(champCodeSecret);
        }

        add(formPanel, BorderLayout.CENTER);

        btnValider = new JButton(adherent == null ? "Ajouter" : "Modifier");
        btnValider.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel panelBouton = new JPanel();
        panelBouton.add(btnValider);
        add(panelBouton, BorderLayout.SOUTH);

        btnValider.addActionListener(e -> valider());
    }

    private String genererCodeSecret() {
        return String.format("%04d", new Random().nextInt(10000));
    }

    private void valider() {
        try {
            String id = champId.getText().trim();
            String nom = champNom.getText().trim();
            String email = champEmail.getText().trim();
            String statut = (String) comboStatut.getSelectedItem();

            if (id.isEmpty() || nom.isEmpty() || email.isEmpty()) {
                throw new Exception("Tous les champs doivent être remplis.");
            }



            String codeSecret = (adherent == null && champCodeSecret != null) ? champCodeSecret.getText() : adherent.getCodeSecret();

            Adherent a = new Adherent(id, nom, email, statut,codeSecret);
            a.valider();

            if (adherent == null) {
                gestionnaire.ajouter(a);
                // ✅ Afficher le code à l’admin
                JOptionPane.showMessageDialog(this,
                        "Adhérent ajouté avec succès.\nCode secret : " + codeSecret,
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                gestionnaire.modifier(adherent.getIdentifiant(), a);
            }

            parent.rafraichirTableau();
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
 }
}
}
