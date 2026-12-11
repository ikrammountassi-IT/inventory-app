package com.groupe.inventory.controller;
import java.util.List;

import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.MouvementStock;
import com.groupe.inventory.model.Produit;
import com.groupe.inventory.model.TypeMouvement;
import com.groupe.inventory.service.ProduitService;
import com.groupe.inventory.service.StockService;
public class StockController {
    private final StockService stockService = new StockService();
    private final ProduitService produitService = new ProduitService();
    public List<Produit> produits() { return produitService.findAll(); }
    public List<MouvementStock> historique() { return stockService.historique(); }
    public List<Produit> alertes() { return stockService.produitsSousSeuil(); }
    public void enregistrer(Produit produit, TypeMouvement type, int quantite) {
        if (produit == null) throw new DonneeInvalideException("Sélectionnez un produit.");
        if (type == TypeMouvement.ENTREE) stockService.entree(produit, quantite);
        else stockService.sortie(produit, quantite);
    }
}