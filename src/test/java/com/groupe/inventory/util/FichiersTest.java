package com.groupe.inventory.util;

import static org.junit.jupiter.api.Assertions.*;

import com.groupe.inventory.model.Fournisseur;
import com.groupe.inventory.model.Produit;
import com.groupe.inventory.model.ProduitElectronique;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FichiersTest {

    @Test
    void csv_contientEnTeteEtLignes(@TempDir Path dossier)
            throws IOException {

        Path f = dossier.resolve("produits.csv");

        Produit p = new ProduitElectronique(
            "Souris", 120, 10, 3,
            new Fournisseur("Tech", "", ""), 24
        );

        CsvExporter.exporter(List.of(new ProduitExport(p)), f);

        List<String> lignes = Files.readAllLines(
            f, StandardCharsets.UTF_8
        );

        assertEquals(2, lignes.size());
        assertTrue(lignes.get(0).contains("Nom"));
        assertTrue(lignes.get(1).contains("Souris"));
    }

    @Test
    void csv_echappeLesPointsVirgules(@TempDir Path dossier)
            throws IOException {

        Path f = dossier.resolve("p.csv");

        Produit p = new ProduitElectronique(
            "A;B", 1, 1, 1, null, 1
        );

        CsvExporter.exporter(List.of(new ProduitExport(p)), f);

        assertTrue(
            Files.readString(f, StandardCharsets.UTF_8)
                .contains("\"A;B\"")
        );
    }

    @Test
    void serialisation_aller_retour() throws Exception {

        Fournisseur tech = new Fournisseur("Tech", "", "");

        ProduitSauvegarde s = ProduitSauvegarde.de(
            new ProduitElectronique(
                "Souris", 120, 10, 3, tech, 24
            )
        );

        ByteArrayOutputStream octets = new ByteArrayOutputStream();

        try (ObjectOutputStream out =
                new ObjectOutputStream(octets)) {

            out.writeObject(s);
        }

        ProduitSauvegarde lu;

        try (ObjectInputStream in =
                new ObjectInputStream(
                    new ByteArrayInputStream(octets.toByteArray())
                )) {

            lu = (ProduitSauvegarde) in.readObject();
        }

        assertEquals(s, lu);

        Produit p = lu.versProduit(tech);

        assertEquals("Souris", p.getNom());
        assertTrue(p instanceof ProduitElectronique);
    }
}
