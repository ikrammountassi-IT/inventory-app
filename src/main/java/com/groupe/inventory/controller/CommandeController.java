package com.groupe.inventory.controller;

import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.*;
import com.groupe.inventory.service.CommandeService;
import com.groupe.inventory.service.FournisseurService;
import com.groupe.inventory.service.ProduitService;
import java.util.List;

public class CommandeController {

    private final CommandeService service = new CommandeService();
    private final FournisseurService fournisseurService = new FournisseurService();
    private final ProduitService produitService = new ProduitService();

    public List<BonCommande> lister() {
        return service.findAll();
    }

    public List<Fournisseur> fournisseurs() {
        return fournisseurService.findAll();
    }

    public List<Produit> produits() {
        return produitService.findAll();
    }

    public LigneCommande nouvelleLigne(Produit produit, int quantite, String prix) {
        if (produit == null)
            throw new DonneeInvalideException("Sélectionnez un produit.");

        double pu;

        try {
            pu = Double.parseDouble(prix.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new DonneeInvalideException("Prix unitaire : saisissez un nombre valide.");
        }

        if (pu <= 0)
            throw new DonneeInvalideException("Le prix unitaire doit être positif.");

        return new LigneCommande(produit, quantite, pu);
    }

    public void creer(Fournisseur f, List<LigneCommande> lignes) {
        service.creer(f, lignes);
    }

    public void recevoir(Long id) {
        service.recevoir(id);
    }

    public void annuler(Long id) {
        service.annuler(id);
    }
}