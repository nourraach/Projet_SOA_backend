package com.project.api.dto;

import java.time.LocalDateTime;

import com.project.api.model.Produit;

public class FavoriResponse {
    private Long id;
    private Produit produit;
    private LocalDateTime dateAjout;

    public FavoriResponse() {}

    public FavoriResponse(Long id, Produit produit, LocalDateTime dateAjout) {
        this.id = id;
        this.produit = produit;
        this.dateAjout = dateAjout;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public LocalDateTime getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(LocalDateTime dateAjout) {
        this.dateAjout = dateAjout;
    }
}
