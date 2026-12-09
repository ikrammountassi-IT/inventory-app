package com.groupe.inventory.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {
    private static final EntityManagerFactory emf = build();

    private static EntityManagerFactory build() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("config.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("config.properties introuvable (copiez config.properties.example)", e);
        }
        return Persistence.createEntityManagerFactory("inventoryPU", props);
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public static void close() {
        emf.close();
    }
}