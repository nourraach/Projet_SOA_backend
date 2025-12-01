package com.project.api.services;
import java.util.List;

import com.project.api.model.Categorie;

public interface CategorieService {
    Categorie saveCategorie(Categorie categorie);
    List<Categorie> getAllCategories();
    Categorie getCategorieById(Long id);
    Categorie updateCategorie(Long id, Categorie categorie);
    void deleteCategorie(Long id);
}	
