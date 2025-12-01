package com.project.api.dto;

import java.time.LocalDate;

import com.project.api.model.Role;

public class UserUpdateRequest {
    private String nom;
    private String prenom;
    private String email;
    private String password;
    private String numTel;
    private LocalDate dateNaissance;
    private Role role;

    public UserUpdateRequest() {}

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNumTel() { return numTel; }
    public void setNumTel(String numTel) { this.numTel = numTel; }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
