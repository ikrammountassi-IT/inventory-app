package com.groupe.inventory.model;

import jakarta.persistence.Entity;

@Entity
public class ProduitElectronique extends Produit {
    private int garantieMois;

    public ProduitElectronique() {}

    public ProduitElectronique(String nom, double prix, int quantite, int seuilMin,
                               Fournisseur fournisseur, int garantieMois) {
        super(nom, Categorie.ELECTRONIQUE, prix, quantite, seuilMin, fournisseur);
        this.garantieMois = garantieMois;
    }

    public int getGarantieMois() { return garantieMois; }
    public void setGarantieMois(int g) { this.garantieMois = g; }

    @Override
    public String getDetails() { return "Garantie : " + garantieMois + " mois"; }
}