package com.project.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class CodePromo {

    @Id
    private String code;

    private Double pourcentage; // ex: 10 → 10%
    private Double montantFixe;
    private boolean actif;

    public CodePromo() {}

    public CodePromo(String code, Double pourcentage, Double montantFixe, boolean actif) {
        this.code = code;
        this.pourcentage = pourcentage;
        this.montantFixe = montantFixe;
        this.actif = actif;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Double getPourcentage() { return pourcentage; }
    public void setPourcentage(Double pourcentage) { this.pourcentage = pourcentage; }

    public Double getMontantFixe() { return montantFixe; }
    public void setMontantFixe(Double montantFixe) { this.montantFixe = montantFixe; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
