package com.groupe.inventory.dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public class StatistiqueJdbcDAO {

    private final Properties config = new Properties();

    public StatistiqueJdbcDAO() {
        try (FileInputStream in = new FileInputStream("config.properties")) {
            config.load(in);
        } catch (IOException e) {
            throw new RuntimeException("config.properties introuvable", e);
        }
    }

    /** Valeur du stock par catégorie, calculée directement en SQL. */
    public Map<String, Double> valeurParCategorie() {

        String sql = "SELECT categorie, SUM(prix * quantite) AS valeur "
                   + "FROM produit GROUP BY categorie ORDER BY valeur DESC";

        Map<String, Double> resultat = new LinkedHashMap<>();

        try (Connection c = DriverManager.getConnection(
                    config.getProperty("jakarta.persistence.jdbc.url"),
                    config.getProperty("jakarta.persistence.jdbc.user"),
                    config.getProperty("jakarta.persistence.jdbc.password"));
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultat.put(
                    rs.getString("categorie"),
                    rs.getDouble("valeur")
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur JDBC : " + e.getMessage(), e);
        }

        return resultat;
    }
}
