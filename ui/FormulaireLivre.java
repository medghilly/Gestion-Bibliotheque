package ui;

import dao.GestionnaireLivres;
import model.Livre;

import javax.swing.*;
import java.awt.*;

public class FormulaireLivre extends JDialog {
    private GestionnaireLivres gestionnaire;
    private GestionLivresUI parent;
    private Livre livre;

    private JTextField champIsbn, champTitre, champAuteur;
    private JComboBox<String> comboCategorie, comboStatut;
    private JButton btnValider;

    public FormulaireLivre(GestionLivresUI parent, GestionnaireLivres gestionnaire, Livre livre) {
        super((JFrame) SwingUtilities.getWindowAncestor(parent), true);
        this.parent = parent;
        this.gestionnaire = gestionnaire;
        this.livre = livre;

        setTitle(livre == null ? "Ajouter un Livre" : "Modifier le Livre");
        setSize(450, 320);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // 🔤 Titre
        JLabel titreLabel = new JLabel(livre == null ? "📘 Nouveau Livre" : "✏️ Modifier Livre", SwingConstants.CENTER);
        titreLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titreLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titreLabel, BorderLayout.NORTH);

        // 📋 Formulaire
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        champIsbn = new JTextField(livre != null ? livre.getIdentifiant() : "");
        champIsbn.setEnabled(livre == null); // ISBN non modifiable
        champTitre = new JTextField(livre != null ? livre.getTitre() : "");
        champAuteur = new JTextField(livre != null ? livre.getAuteur() : "");
        comboCategorie = new JComboBox<>(new String[]{"Roman", "Science", "Histoire"});
        comboStatut = new JComboBox<>(new String[]{"Disponible", "Emprunté"});

        if (livre != null) {
            comboCategorie.setSelectedItem(livre.getCategorie());
            comboStatut.setSelectedItem(livre.getStatut());
        }

        formPanel.add(new JLabel("ISBN :"));
        formPanel.add(champIsbn);
        formPanel.add(new JLabel("Titre :"));
        formPanel.add(champTitre);
        formPanel.add(new JLabel("Auteur :"));
        formPanel.add(champAuteur);
        formPanel.add(new JLabel("Catégorie :"));
        formPanel.add(comboCategorie);
        formPanel.add(new JLabel("Statut :"));
        formPanel.add(comboStatut);

        add(formPanel, BorderLayout.CENTER);

        // ✅ Bouton
        btnValider = new JButton(livre == null ? "Ajouter" : "Modifier");
        btnValider.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel panelBtn = new JPanel();
        panelBtn.add(btnValider);
        add(panelBtn, BorderLayout.SOUTH);

        btnValider.addActionListener(e -> valider());
    }

    private void valider() {
        try {
            String isbn = champIsbn.getText().trim();
            String titre = champTitre.getText().trim();
            String auteur = champAuteur.getText().trim();
            String categorie = (String) comboCategorie.getSelectedItem();
            String statut = (String) comboStatut.getSelectedItem();

            if (isbn.isEmpty() || titre.isEmpty() || auteur.isEmpty()) {
                throw new Exception("Tous les champs doivent être remplis.");
            }

            Livre nouveauLivre = new Livre(isbn, titre, auteur, categorie, statut);
            nouveauLivre.valider(); // ✅ Appelle la méthode de validation

            if (livre == null) {
                gestionnaire.ajouter(nouveauLivre);
            } else {
                gestionnaire.modifier(livre.getIdentifiant(), nouveauLivre);
            }

            parent.rafraichirTableau();
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
