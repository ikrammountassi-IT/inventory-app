package com.groupe.inventory.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;

@Entity
public class ProduitAlimentaire extends Produit {
    private LocalDate datePeremption;

    public ProduitAlimentaire() {}

    public ProduitAlimentaire(String nom, double prix, int quantite, int seuilMin,
                              Fournisseur fournisseur, LocalDate datePeremption) {
        super(nom, Categorie.ALIMENTAIRE, prix, quantite, seuilMin, fournisseur);
        this.datePeremption = datePeremption;
    }

    public LocalDate getDatePeremption() { return datePeremption; }
    public void setDatePeremption(LocalDate d) { this.datePeremption = d; }

    public boolean estPerime() {
        return datePeremption != null && datePeremption.isBefore(LocalDate.now());
    }

    @Override
    public String getDetails() { return "Péremption : " + datePeremption; }
}