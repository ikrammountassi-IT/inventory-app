package com.groupe.inventory.controller;

import com.groupe.inventory.dao.StatistiqueJdbcDAO;
import com.groupe.inventory.model.StatutCommande;
import com.groupe.inventory.service.CommandeService;
import com.groupe.inventory.service.ProduitService;
import com.groupe.inventory.service.StatistiqueService;
import com.groupe.inventory.util.CsvExporter;
import com.groupe.inventory.util.ProduitExport;
import com.groupe.inventory.util.SauvegardeService;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public class DashboardController {

    private final StatistiqueService stats = new StatistiqueService();
    private final StatistiqueJdbcDAO jdbc = new StatistiqueJdbcDAO();
    private final ProduitService produitService = new ProduitService();
    private final CommandeService commandeService = new CommandeService();
    private final SauvegardeService sauvegarde = new SauvegardeService();

    public double valeurTotale() {
        return stats.valeurTotaleStock();
    }

    public int nbSousSeuil() {
        return produitService.produitsSousSeuil().size();
    }

    public int nbRupture() {
        return stats.produitsEnRupture().size();
    }

    public long nbBonsEnAttente() {
        return commandeService.findAll().stream()
                .filter(b -> b.getStatut() == StatutCommande.EN_ATTENTE)
                .count();
    }

    public Map<String, Double> valeurParCategorie() {
        return jdbc.valeurParCategorie();
    }

    public Map<String, Integer> top5Sorties() {
        return stats.top5Sorties();
    }

    public void exporterProduits(Path fichier) throws IOException {
        CsvExporter.exporter(
                produitService.findAll().stream()
                        .map(ProduitExport::new)
                        .toList(),
                fichier);
    }

    public void sauvegarder(Path fichier) throws IOException {
        sauvegarde.sauvegarder(fichier);
    }

    public int restaurer(Path fichier) throws IOException, ClassNotFoundException {
        return sauvegarde.restaurer(fichier);
    }
}