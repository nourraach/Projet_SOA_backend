package com.project.api.model;

public enum StatutCommande {
    EN_ATTENTE("En attente de validation"),
    ACCEPTEE("Acceptée"),
    REFUSEE("Refusée"),
    LIVREE("Livrée");

    private final String libelle;

    StatutCommande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
