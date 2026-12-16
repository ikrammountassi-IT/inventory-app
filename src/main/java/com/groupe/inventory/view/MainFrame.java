package com.groupe.inventory.view;

import java.awt.Component;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;

import com.groupe.inventory.model.Role;
import com.groupe.inventory.model.Utilisateur;

public class MainFrame extends JFrame {

    public MainFrame(Utilisateur utilisateur) {
        super("Gestion de stock - " + utilisateur.getLogin() + " (" + utilisateur.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Produits", new ProduitPanel());
        onglets.addTab("Mouvements", new MouvementPanel());
        onglets.addTab("Alertes", new AlertePanel());
        if (utilisateur.getRole() == Role.ADMIN) {
            onglets.addTab("Fournisseurs", new FournisseurPanel());
            onglets.addTab("Commandes", new BonCommandePanel());
            onglets.addTab("Tableau de bord", new DashboardPanel());
        }

        // Recharge l'écran quand on change d'onglet
        onglets.addChangeListener(e -> {
            Component c = onglets.getSelectedComponent();
            if (c instanceof ProduitPanel p) p.charger();
            else if (c instanceof MouvementPanel m) m.charger();
            else if (c instanceof AlertePanel a) a.charger();
            else if (c instanceof FournisseurPanel f) f.charger();
            else if (c instanceof BonCommandePanel b) b.charger();
            else if (c instanceof DashboardPanel d) d.charger();
        });

        JMenuBar barre = new JMenuBar();
        JMenu compte = new JMenu("Compte");
        JMenuItem deconnexion = new JMenuItem("Se déconnecter");
        JMenuItem quitter = new JMenuItem("Quitter");
        deconnexion.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        quitter.addActionListener(e -> System.exit(0));
        compte.add(deconnexion);
        compte.add(quitter);
        barre.add(compte);
        setJMenuBar(barre);

        add(onglets);
        setSize(1100, 650);
        setLocationRelativeTo(null);
    }
}