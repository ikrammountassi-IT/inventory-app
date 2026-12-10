package com.groupe.inventory.controller;

import com.groupe.inventory.model.Categorie;
import com.groupe.inventory.model.Fournisseur;

public record ProduitForm(Long id, Categorie type, String nom, String prix,
                          String quantite, String seuilMin,
                          Fournisseur fournisseur, String extra) {
}