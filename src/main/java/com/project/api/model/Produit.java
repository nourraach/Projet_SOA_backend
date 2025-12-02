package com.project.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProduit;

    private String libelle;

    @Column(name = "prix_unitaires")
    private double prix_unitaires;

    private String image;

    @Column(name = "descriptioncourte")
    private String descriptionCourte;  
    
    @Column(name = "descriptionlongue")
    private String descriptionLongue;
    
    private String marque;
    
    @Column(name = "typepeau")
    private String typePeau;        // (normal, sec, mixte, sensible…)
    
    @Column(name = "paysorigine")
    private String paysOrigine;
    
    private Boolean hypoallergenique;
    private Double note;            // rating ⭐
    private String ingredients;     // texte libre

    @ManyToOne
    @JoinColumn(name = "idcat")
    @JsonIgnoreProperties({"produits"}) // ⭐ CORRECTION : Permet la sérialisation
    private Categorie categorie;


    
    public String getDescriptionCourte() {
        return descriptionCourte;
    }

    public void setDescriptionCourte(String descriptionCourte) {
        this.descriptionCourte = descriptionCourte;
    }

    public String getDescriptionLongue() {
        return descriptionLongue;
    }

    public void setDescriptionLongue(String descriptionLongue) {
        this.descriptionLongue = descriptionLongue;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getTypePeau() {
        return typePeau;
    }

    public void setTypePeau(String typePeau) {
        this.typePeau = typePeau;
    }

    public String getPaysOrigine() {
        return paysOrigine;
    }

    public void setPaysOrigine(String paysOrigine) {
        this.paysOrigine = paysOrigine;
    }

    public Boolean isHypoallergenique() {
        return hypoallergenique;
    }

    public void setHypoallergenique(Boolean hypoallergenique) {
        this.hypoallergenique = hypoallergenique;
    }

    public Double getNote() {
        return note;
    }

    public void setNote(Double note) {
        this.note = note;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public Long getIdProduit() {
        return idProduit;
    }

    public void setIdProduit(Long idProduit) {
        this.idProduit = idProduit;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getPrix_unitaires() {
        return prix_unitaires;
    }

    public void setPrix_unitaires(double prix_unitaires) {
        this.prix_unitaires = prix_unitaires;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }
}
