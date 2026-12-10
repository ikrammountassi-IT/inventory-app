package com.groupe.inventory.util;

import com.groupe.inventory.model.Produit;

public record ProduitExport(Produit produit) implements Exportable {

    @Override
    public String[] enTetes() {
        return new String[]{
            "ID", "Nom", "Categorie", "Prix",
            "Quantite", "SeuilMin", "Fournisseur", "Details"
        };
    }

    @Override
    public String[] valeurs() {
        return new String[]{
            String.valueOf(produit.getId()),
            produit.getNom(),
            String.valueOf(produit.getCategorie()),
            String.valueOf(produit.getPrix()),
            String.valueOf(produit.getQuantite()),
            String.valueOf(produit.getSeuilMin()),
            produit.getFournisseur() == null
                ? "" : produit.getFournisseur().getNom(),
            produit.getDetails()
        };
    }
}
