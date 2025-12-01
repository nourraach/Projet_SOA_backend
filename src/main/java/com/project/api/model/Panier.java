package com.project.api.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Panier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPanier;

    @ManyToOne
    @JsonBackReference // INVERSE de @JsonManagedReference du User
    private User user;

    private double total;
    private double remise;
    private double totalFinal;

    @ManyToOne
    private CodePromo codePromo;

    @OneToMany(mappedBy = "panier", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // IMPORTANT
    private List<LignePanier> lignes = new ArrayList<>();

    public Panier() {}

    public Panier(User user) {
        this.user = user;
    }

    public Long getIdPanier() { return idPanier; }
    public void setIdPanier(Long idPanier) { this.idPanier = idPanier; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getRemise() { return remise; }
    public void setRemise(double remise) { this.remise = remise; }

    public double getTotalFinal() { return totalFinal; }
    public void setTotalFinal(double totalFinal) { this.totalFinal = totalFinal; }

    public CodePromo getCodePromo() { return codePromo; }
    public void setCodePromo(CodePromo codePromo) { this.codePromo = codePromo; }

    public List<LignePanier> getLignes() { return lignes; }
    public void setLignes(List<LignePanier> lignes) { this.lignes = lignes; }
}
