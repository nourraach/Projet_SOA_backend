package com.project.api.services;
import java.util.List;

import org.springframework.stereotype.Service;

import com.project.api.model.Categorie;
import com.project.api.repository.CategorieRepository;

@Service
public class CategorieServiceImpl implements CategorieService {

    private final CategorieRepository categorieRepository;

    public CategorieServiceImpl(CategorieRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    @Override
    public Categorie saveCategorie(Categorie categorie) {
        return categorieRepository.save(categorie);
    }

    @Override
    public List<Categorie> getAllCategories() {
        return categorieRepository.findAll();
    }

    @Override
    public Categorie getCategorieById(Long id) {
        return categorieRepository.findById(id).orElse(null);
    }

    @Override
    public Categorie updateCategorie(Long id, Categorie categorie) {
        Categorie existing = getCategorieById(id);
        if (existing != null) {
            existing.setNom_Cat(categorie.getNom_Cat());
            return categorieRepository.save(existing);
        }
        return null;
    }

    @Override
    public void deleteCategorie(Long id) {
        categorieRepository.deleteById(id);
    }
}
