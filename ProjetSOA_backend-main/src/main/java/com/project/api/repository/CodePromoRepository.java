package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.api.model.CodePromo;

public interface CodePromoRepository extends JpaRepository<CodePromo, String> {
}