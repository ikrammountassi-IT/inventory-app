package com.groupe.inventory.view;

import com.groupe.inventory.controller.CommandeController;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.Fournisseur;
import com.groupe.inventory.model.LigneCommande;
import com.groupe.inventory.model.Produit;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BonCommandeDialog extends JDialog {

    private final CommandeController controller;
    private final JComboBox<Fournisseur> fournisseur = new JComboBox<>();
    private final JComboBox<Produit> produit = new JComboBox<>();
    private final JSpinner quantite = new JSpinner(
            new SpinnerNumberModel(1, 1, 100000, 1));
    private final JTextField prix = new JTextField(8);
    private final List<LigneCommande> lignes = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Produit", "Quantité", "Prix unitaire", "Sous-total"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final JLabel total = new JLabel("Total : 0.00 DH");
    private boolean cree = false;

    public BonCommandeDialog(Window parent, CommandeController controller) {
        super(parent, "Nouveau bon de commande", ModalityType.APPLICATION_MODAL);

        this.controller = controller;

        for (Fournisseur f : controller.fournisseurs())
            fournisseur.addItem(f);

        for (Produit p : controller.produits())
            produit.addItem(p);

        produit.addActionListener(e -> {
            Produit p = (Produit) produit.getSelectedItem();

            if (p != null)
                prix.setText(String.valueOf(p.getPrix()));
        });

        Produit premier = (Produit) produit.getSelectedItem();

        if (premier != null)
            prix.setText(String.valueOf(premier.getPrix()));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Fournisseur :"));
        haut.add(fournisseur);

        JButton ajouter = new JButton("Ajouter la ligne");
        ajouter.addActionListener(e -> ajouterLigne());

        JPanel saisie = new JPanel(new FlowLayout(FlowLayout.LEFT));
        saisie.add(new JLabel("Produit :"));
        saisie.add(produit);
        saisie.add(new JLabel("Qté :"));
        saisie.add(quantite);
        saisie.add(new JLabel("Prix unitaire :"));
        saisie.add(prix);
        saisie.add(ajouter);

        JPanel nord = new JPanel(new GridLayout(2, 1));
        nord.add(haut);
        nord.add(saisie);

        JButton creer = new JButton("Créer le bon");
        JButton annuler = new JButton("Annuler");

        creer.addActionListener(e -> creer());
        annuler.addActionListener(e -> dispose());

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bas.add(total);
        bas.add(annuler);
        bas.add(creer);

        setLayout(new BorderLayout(8, 8));

        add(nord, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        setSize(850, 420);
        setLocationRelativeTo(parent);
    }

    private void ajouterLigne() {
        try {
            LigneCommande l = controller.nouvelleLigne(
                    (Produit) produit.getSelectedItem(),
                    (Integer) quantite.getValue(),
                    prix.getText());

            lignes.add(l);

            model.addRow(new Object[]{
                    l.getProduit().getNom(),
                    l.getQuantite(),
                    l.getPrixUnitaire(),
                    l.sousTotal()
            });

            total.setText(String.format("Total : %.2f DH",
                    lignes.stream().mapToDouble(LigneCommande::sousTotal).sum()));

        } catch (DonneeInvalideException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Saisie invalide",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void creer() {
        try {
            controller.creer(
                    (Fournisseur) fournisseur.getSelectedItem(), lignes);

            cree = true;
            dispose();

        } catch (DonneeInvalideException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Saisie invalide",
                    JOptionPane.WARNING_MESSAGE);

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "Erreur : " + ex.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isCree() {
        return cree;
    }
}