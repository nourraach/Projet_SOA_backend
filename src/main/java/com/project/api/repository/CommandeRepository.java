package com.project.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.api.model.Commande;
import com.project.api.model.StatutCommande;
import com.project.api.model.User;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findByUser(User user);
    List<Commande> findByStatut(StatutCommande statut);
    List<Commande> findByUserOrderByDateCmdDesc(User user);
}