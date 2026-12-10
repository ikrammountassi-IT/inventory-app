package com.groupe.inventory.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class BonCommande implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    private LocalDate dateCommande;

    @Enumerated(EnumType.STRING)
    private StatutCommande statut;

    @OneToMany(mappedBy = "bon", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<LigneCommande> lignes = new ArrayList<>();

    public BonCommande() {}

    public BonCommande(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
        this.dateCommande = LocalDate.now();
        this.statut = StatutCommande.EN_ATTENTE;
    }

    public void ajouterLigne(LigneCommande ligne) {
        ligne.setBon(this);
        lignes.add(ligne);
    }

    public double total() {
        return lignes.stream().mapToDouble(LigneCommande::sousTotal).sum();
    }

    public Long getId() { return id; }
    public Fournisseur getFournisseur() { return fournisseur; }
    public LocalDate getDateCommande() { return dateCommande; }
    public StatutCommande getStatut() { return statut; }
    public void setStatut(StatutCommande statut) { this.statut = statut; }
    public List<LigneCommande> getLignes() { return lignes; }
}