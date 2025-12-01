package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.api.model.LigneCommande;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {
}