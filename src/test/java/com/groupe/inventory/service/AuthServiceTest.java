package com.groupe.inventory.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.groupe.inventory.exception.AuthentificationException;
class AuthServiceTest {
    @Test
    void hash_estStableEtDe64Caracteres() {
        String h1 = AuthService.hasher("admin123");
        assertEquals(h1, AuthService.hasher("admin123"));
        assertEquals(64, h1.length());
    }
    @Test
    void hash_differeSelonLeMotDePasse() {
        assertNotEquals(AuthService.hasher("abc"), AuthService.hasher("abd"));
    }
    @Test
    void hash_neContientPasLeMotDePasseEnClair() {
        assertFalse(AuthService.hasher("admin123").contains("admin123"));
    }
    @Test
    void champsVides_sontRefuses() {
        AuthService s = new AuthService();
        assertThrows(AuthentificationException.class, () -> s.login("", "x"));
        assertThrows(AuthentificationException.class, () -> s.login("admin", ""));
        assertThrows(AuthentificationException.class, () -> s.login(null, null));
    }
}