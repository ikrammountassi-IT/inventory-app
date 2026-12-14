package com.groupe.inventory.service;

import com.groupe.inventory.dao.MouvementDAO;
import com.groupe.inventory.model.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatistiqueService {

    private final ProduitService produitService = new ProduitService();
    private final MouvementDAO mouvementDAO = new MouvementDAO();

    // ---- Calculs purs (testables sans base de données) ----

    public static double valeurTotale(List<Produit> produits) {
        return produits.stream()
                .mapToDouble(Produit::valeurStock)
                .sum();
    }

    public static Map<Categorie, Double> valeurParCategorie(List<Produit> produits) {
        return produits.stream().collect(
                Collectors.groupingBy(
                        Produit::getCategorie,
                        Collectors.summingDouble(Produit::valeurStock)));
    }

    public static List<Produit> enRupture(List<Produit> produits) {
        return produits.stream()
                .filter(p -> p.getQuantite() == 0)
                .collect(Collectors.toList());
    }

    public static Map<String, Integer> top5(List<MouvementStock> mouvements) {
        Map<String, Integer> totaux = mouvements.stream()
                .filter(m -> m.getTypeMouvement() == TypeMouvement.SORTIE)
                .collect(Collectors.groupingBy(
                        m -> m.getProduit().getNom(),
                        Collectors.summingInt(MouvementStock::getQuantite)));

        return totaux.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new));
    }

    // ---- Versions qui lisent la base ----

    public double valeurTotaleStock() {
        return valeurTotale(produitService.findAll());
    }

    public List<Produit> produitsEnRupture() {
        return enRupture(produitService.findAll());
    }

    public Map<String, Integer> top5Sorties() {
        return top5(mouvementDAO.findAll());
    }
}