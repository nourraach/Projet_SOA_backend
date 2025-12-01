package com.project.api.controllers;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.api.model.Commande;
import com.project.api.services.CommandeService;

@RestController
@RequestMapping("/orders")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @PostMapping("/{userId}/checkout")
    public Commande checkout(@PathVariable Long userId) {
        return commandeService.checkout(userId);
    }
}
