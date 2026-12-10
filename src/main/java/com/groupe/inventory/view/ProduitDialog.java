package com.groupe.inventory.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.groupe.inventory.controller.ProduitController;
import com.groupe.inventory.controller.ProduitForm;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.Categorie;
import com.groupe.inventory.model.Fournisseur;
import com.groupe.inventory.model.Produit;
import com.groupe.inventory.model.ProduitAlimentaire;
import com.groupe.inventory.model.ProduitElectronique;

public class ProduitDialog extends JDialog {
    private final ProduitController controller;
    private final Produit existant;
    private boolean enregistre = false;

    private final JComboBox<Categorie> type = new JComboBox<>();
    private final JTextField nom = new JTextField(20);
    private final JTextField prix = new JTextField();
    private final JTextField quantite = new JTextField();
    private final JTextField seuil = new JTextField();
    private final JComboBox<Fournisseur> fournisseur = new JComboBox<>();
    private final JTextField extra = new JTextField();
    private final JLabel labelExtra = new JLabel();

    public ProduitDialog(Window parent, ProduitController controller, Produit existant) {
        super(parent, existant == null ? "Nouveau produit" : "Modifier le produit",
                ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.existant = existant;

        type.addItem(Categorie.ALIMENTAIRE);
        type.addItem(Categorie.ELECTRONIQUE);
        for (Fournisseur f : controller.fournisseurs()) fournisseur.addItem(f);
        type.addActionListener(e -> majLabelExtra());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Type *"));          form.add(type);
        form.add(new JLabel("Nom *"));           form.add(nom);
        form.add(new JLabel("Prix (DH) *"));     form.add(prix);
        form.add(new JLabel("Quantité *"));      form.add(quantite);
        form.add(new JLabel("Seuil minimum *")); form.add(seuil);
        form.add(new JLabel("Fournisseur *"));   form.add(fournisseur);
        form.add(labelExtra);                    form.add(extra);

        JButton ok = new JButton("Enregistrer");
        JButton annuler = new JButton("Annuler");
        ok.addActionListener(e -> enregistrer());
        annuler.addActionListener(e -> dispose());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(annuler);
        boutons.add(ok);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);

        if (existant != null) preremplir();
        majLabelExtra();
        pack();
        setLocationRelativeTo(parent);
    }

    private void majLabelExtra() {
        labelExtra.setText(type.getSelectedItem() == Categorie.ALIMENTAIRE
                ? "Péremption (aaaa-mm-jj) *" : "Garantie (mois) *");
    }

    private void preremplir() {
        type.setSelectedItem(existant.getCategorie());
        type.setEnabled(false);
        nom.setText(existant.getNom());
        prix.setText(String.valueOf(existant.getPrix()));
        quantite.setText(String.valueOf(existant.getQuantite()));
        seuil.setText(String.valueOf(existant.getSeuilMin()));
        for (int i = 0; i < fournisseur.getItemCount(); i++) {
            Fournisseur f = fournisseur.getItemAt(i);
            if (existant.getFournisseur() != null
                    && f.getId().equals(existant.getFournisseur().getId())) {
                fournisseur.setSelectedIndex(i);
            }
        }
        if (existant instanceof ProduitAlimentaire a && a.getDatePeremption() != null) {
            extra.setText(a.getDatePeremption().toString());
        } else if (existant instanceof ProduitElectronique e) {
            extra.setText(String.valueOf(e.getGarantieMois()));
        }
    }

    private void enregistrer() {
        try {
            ProduitForm f = new ProduitForm(
                    existant == null ? null : existant.getId(),
                    (Categorie) type.getSelectedItem(),
                    nom.getText(), prix.getText(), quantite.getText(), seuil.getText(),
                    (Fournisseur) fournisseur.getSelectedItem(), extra.getText());
            controller.enregistrer(f);
            enregistre = true;
            dispose();
        } catch (DonneeInvalideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Saisie invalide",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isEnregistre() {
        return enregistre;
    }
}