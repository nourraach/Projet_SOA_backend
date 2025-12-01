package com.project.api.model;

public enum ModePaiement {
    EN_LIGNE("Paiement en ligne"),
    SUR_PLACE("Paiement sur place");

    private final String libelle;

    ModePaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
