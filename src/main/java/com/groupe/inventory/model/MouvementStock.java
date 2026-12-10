package com.groupe.inventory.model;
import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
@Entity
public class MouvementStock implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "produit_id")
    private Produit produit;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeMouvement typeMouvement;
    private int quantite;
    private LocalDateTime dateMouvement;
    public MouvementStock() {}
    public MouvementStock(Produit produit, TypeMouvement typeMouvement, int quantite) {
        this.produit = produit;
        this.typeMouvement = typeMouvement;
        this.quantite = quantite;
        this.dateMouvement = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public Produit getProduit() { return produit; }
    public TypeMouvement getTypeMouvement() { return typeMouvement; }
    public int getQuantite() { return quantite; }
    public LocalDateTime getDateMouvement() { return dateMouvement; }
}