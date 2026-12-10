package com.groupe.inventory.util;

import java.time.LocalDate;

import com.groupe.inventory.model.Fournisseur;
import com.groupe.inventory.model.ProduitAlimentaire;
import com.groupe.inventory.model.ProduitElectronique;
import com.groupe.inventory.service.FournisseurService;
import com.groupe.inventory.service.ProduitService;

public class DonneesDemo {

    public static void chargerSiVide() {
        FournisseurService fs = new FournisseurService();
        ProduitService ps = new ProduitService();
        if (!fs.findAll().isEmpty()) return;

        Fournisseur atlas = fs.ajouter(new Fournisseur("Atlas Distribution", "0522000001", "contact@atlas.ma"));
        Fournisseur tech = fs.ajouter(new Fournisseur("TechMaroc", "0522000002", "ventes@techmaroc.ma"));
        Fournisseur agro = fs.ajouter(new Fournisseur("AgroFresh", "0522000003", "info@agrofresh.ma"));

        ps.ajouter(new ProduitAlimentaire("Lait 1L", 7.5, 120, 30, atlas, LocalDate.now().plusDays(10)));
        ps.ajouter(new ProduitAlimentaire("Yaourt nature", 2.5, 15, 40, agro, LocalDate.now().plusDays(5)));
        ps.ajouter(new ProduitAlimentaire("Huile d'olive 1L", 55.0, 60, 20, agro, LocalDate.now().plusMonths(8)));
        ps.ajouter(new ProduitAlimentaire("Biscuits", 12.0, 8, 25, atlas, LocalDate.now().plusMonths(3)));
        ps.ajouter(new ProduitElectronique("Souris sans fil", 120.0, 25, 5, tech, 24));
        ps.ajouter(new ProduitElectronique("Clavier", 200.0, 3, 5, tech, 12));
        ps.ajouter(new ProduitElectronique("Écran 24 pouces", 1500.0, 10, 3, tech, 36));
        ps.ajouter(new ProduitElectronique("Câble HDMI", 45.0, 50, 10, tech, 6));
    }
}