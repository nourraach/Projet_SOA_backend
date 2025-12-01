package com.project.api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.api.model.Panier;
import com.project.api.model.User;

public interface PanierRepository extends JpaRepository<Panier, Long> {
    Optional<Panier> findByUser(User user);
}