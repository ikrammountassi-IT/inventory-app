package com.groupe.inventory.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CsvExporter {

    private static final String SEP = ";"; // séparateur compris par Excel en français

    public static void exporter(List<? extends Exportable> lignes, Path fichier)
            throws IOException {

        try (BufferedWriter w = Files.newBufferedWriter(
                fichier, StandardCharsets.UTF_8)) {

            w.write('\uFEFF'); // BOM : Excel affiche correctement les accents

            if (!lignes.isEmpty()) {
                ecrire(w, lignes.get(0).enTetes());

                for (Exportable e : lignes)
                    ecrire(w, e.valeurs());
            }
        }
    }

    private static void ecrire(BufferedWriter w, String[] cellules)
            throws IOException {

        w.write(Arrays.stream(cellules)
                .map(CsvExporter::echapper)
                .collect(Collectors.joining(SEP)));

        w.newLine();
    }

    private static String echapper(String s) {
        if (s == null)
            return "";

        if (s.contains(SEP) || s.contains("\"") || s.contains("\n"))
            return "\"" + s.replace("\"", "\"\"") + "\"";

        return s;
    }
}
