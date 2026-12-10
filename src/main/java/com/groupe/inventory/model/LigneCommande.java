package com.groupe.inventory.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
public class LigneCommande implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bon_id")
    private BonCommande bon;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produit_id")
    private Produit produit;

    private int quantite;
    private double prixUnitaire;

    public LigneCommande() {}

    public LigneCommande(Produit produit, int quantite, double prixUnitaire) {
        this.produit = produit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    public double sousTotal() {
        return quantite * prixUnitaire;
    }

    public Long getId() { return id; }
    public BonCommande getBon() { return bon; }
    public void setBon(BonCommande bon) { this.bon = bon; }
    public Produit getProduit() { return produit; }
    public int getQuantite() { return quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }
}
