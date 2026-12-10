package com.groupe.inventory;
import javax.swing.SwingUtilities;

import com.groupe.inventory.service.AuthService;
import com.groupe.inventory.util.DonneesDemo;
import com.groupe.inventory.view.LoginFrame;
public class Main {
    public static void main(String[] args) {
        new AuthService().creerComptesParDefaut();
        DonneesDemo.chargerSiVide();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}