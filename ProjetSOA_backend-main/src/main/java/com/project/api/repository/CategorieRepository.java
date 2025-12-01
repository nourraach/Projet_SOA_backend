package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.api.model.Categorie;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
}
