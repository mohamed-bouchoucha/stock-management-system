package com.example.newprojet.DAO;

import java.util.List;

/**
 * Interface générique pour les opérations com.example.newprojet.DAO
 * @param <T> Type de l'entité
 */
public interface DAO<T> {
    /**
     * Crée une nouvelle entité dans la base de données
     * @param t L'entité à créer
     * @return L'entité créée avec son ID généré
     */
    T create(T t);
    
    /**
     * Met à jour une entité existante
     * @param t L'entité à mettre à jour
     * @return L'entité mise à jour
     */
    T update(T t);
    
    /**
     * Supprime une entité
     * @param t L'entité à supprimer
     */
    void delete(T t);
    
    /**
     * Recherche une entité par son identifiant
     * @param id L'identifiant de l'entité
     * @return L'entité trouvée ou null
     */
    T findById(String id);
    
    /**
     * Récupère toutes les entités
     * @return Liste de toutes les entités
     */
    List<T> findAll();
}