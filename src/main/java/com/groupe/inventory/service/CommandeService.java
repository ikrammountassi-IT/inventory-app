package com.groupe.inventory.service;

import com.groupe.inventory.dao.BonCommandeDAO;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.*;
import java.util.List;

public class CommandeService {

    private final BonCommandeDAO dao = new BonCommandeDAO();
    private final StockService stockService = new StockService();

    public List<BonCommande> findAll() {
        return dao.findAll();
    }

    public BonCommande creer(Fournisseur fournisseur, List<LigneCommande> lignes) {
        if (fournisseur == null)
            throw new DonneeInvalideException("Le fournisseur est obligatoire.");

        if (lignes == null || lignes.isEmpty())
            throw new DonneeInvalideException("Ajoutez au moins une ligne au bon de commande.");

        BonCommande bon = new BonCommande(fournisseur);
        lignes.forEach(bon::ajouterLigne);

        return dao.save(bon);
    }

    /** Réception : chaque ligne augmente le stock via StockService (Membre 2). */
    public void recevoir(Long id) {
        BonCommande bon = charger(id);

        if (bon.getStatut() != StatutCommande.EN_ATTENTE)
            throw new DonneeInvalideException("Seul un bon en attente peut être réceptionné.");

        for (LigneCommande l : bon.getLignes()) {
            stockService.entree(l.getProduit(), l.getQuantite());
        }

        bon.setStatut(StatutCommande.RECUE);
        dao.update(bon);
    }

    public void annuler(Long id) {
        BonCommande bon = charger(id);

        if (bon.getStatut() != StatutCommande.EN_ATTENTE)
            throw new DonneeInvalideException("Seul un bon en attente peut être annulé.");

        bon.setStatut(StatutCommande.ANNULEE);
        dao.update(bon);
    }

    private BonCommande charger(Long id) {
        return dao.findById(id)
                .orElseThrow(() -> new DonneeInvalideException("Bon de commande introuvable."));
    }
}