package com.groupe.inventory.util;

import com.groupe.inventory.model.*;
import java.io.Serializable;
import java.time.LocalDate;

public record ProduitSauvegarde(
        Categorie categorie,
        String nom,
        double prix,
        int quantite,
        int seuilMin,
        String fournisseur,
        String extra
) implements Serializable {

    public static ProduitSauvegarde de(Produit p) {

        String extra = "";

        if (p instanceof ProduitAlimentaire a
                && a.getDatePeremption() != null) {

            extra = a.getDatePeremption().toString();

        } else if (p instanceof ProduitElectronique e) {

            extra = String.valueOf(e.getGarantieMois());
        }

        return new ProduitSauvegarde(
            p.getCategorie(),
            p.getNom(),
            p.getPrix(),
            p.getQuantite(),
            p.getSeuilMin(),
            p.getFournisseur() == null
                ? "" : p.getFournisseur().getNom(),
            extra
        );
    }

    public Produit versProduit(Fournisseur f) {

        if (categorie == Categorie.ALIMENTAIRE)
            return new ProduitAlimentaire(
                nom, prix, quantite, seuilMin, f,
                extra.isBlank() ? null : LocalDate.parse(extra)
            );

        if (categorie == Categorie.ELECTRONIQUE)
            return new ProduitElectronique(
                nom, prix, quantite, seuilMin, f,
                extra.isBlank() ? 0 : Integer.parseInt(extra)
            );

        throw new IllegalStateException(
            "Catégorie non gérée : " + categorie
        );
    }
}