package com.groupe.inventory.model;
import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
@Entity
public class Utilisateur implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
     @Column(nullable = false, unique = true)
    private String login;
    @Column(nullable = false)
    private String motDePasseHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
    public Utilisateur() {}
    public Utilisateur(String login, String motDePasseHash, Role role) {
        this.login = login;
        this.motDePasseHash = motDePasseHash;
        this.role = role;
    }
    public Long getId() { return id; }
    public String getLogin() { return login; }
    public String getMotDePasseHash() { return motDePasseHash; }
    public Role getRole() { return role; }
}
