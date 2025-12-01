package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.api.model.LignePanier;

public interface LignePanierRepository extends JpaRepository<LignePanier, Long> {
}