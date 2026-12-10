package com.groupe.inventory.view;

import com.groupe.inventory.util.DonneesDemo;
import javax.swing.*;

public class CatalogueFrame extends JFrame {

    public CatalogueFrame() {
        super("Gestion de stock - Catalogue");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Produits", new ProduitPanel());
        onglets.addTab("Fournisseurs", new FournisseurPanel());
        add(onglets);
        setSize(1000, 600);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        DonneesDemo.chargerSiVide();
        SwingUtilities.invokeLater(() -> new CatalogueFrame().setVisible(true));
    }
}