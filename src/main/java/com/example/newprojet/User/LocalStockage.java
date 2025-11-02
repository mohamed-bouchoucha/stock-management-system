package com.example.newprojet.User;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;

public class LocalStockage {
    // Properties for JavaFX
    private final StringProperty code = new SimpleStringProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty type = new SimpleStringProperty();
    private final ObservableMap<Article, Integer> articles = FXCollections.observableHashMap();

    // Default Constructor
    public LocalStockage() {
        // Initialize default values if needed
    }

    // Parameterized Constructor
    public LocalStockage(String code, String nom, String type) {
        setCode(code);
        setNom(nom);
        setType(type);
    }

    // Method to add an article to the storage location
    public void ajouterArticle(Article article, int quantite) {
        if (articles.containsKey(article)) {
            articles.compute(article, (k, quantiteActuelle) -> quantiteActuelle + quantite);
        } else {
            articles.put(article, quantite);
        }
    }

    // Method to remove an article from the storage location
    public void retirerArticle(Article article, int quantite) {
        if (articles.containsKey(article)) {
            int quantiteActuelle = articles.get(article);
            int nouvelleQuantite = quantiteActuelle - quantite;

            if (nouvelleQuantite <= 0) {
                articles.remove(article);
            } else {
                articles.put(article, nouvelleQuantite);
            }
        }
    }

    // Method to get the quantity of a specific article
    public int getQuantiteArticle(Article article) {
        return articles.getOrDefault(article, 0);
    }

    // Getters and Setters for JavaFX Properties
    public String getCode() {
        return code.get();
    }

    public void setCode(String code) {
        this.code.set(code);
    }

    public StringProperty codeProperty() {
        return code;
    }

    public String getNom() {
        return nom.get();
    }

    public void setNom(String nom) {
        this.nom.set(nom);
    }

    public StringProperty nomProperty() {
        return nom;
    }

    public String getType() {
        return type.get();
    }

    public void setType(String type) {
        this.type.set(type);
    }

    public StringProperty typeProperty() {
        return type;
    }

    public ObservableMap<Article, Integer> getArticles() {
        return articles;
    }

    public void setArticles(ObservableMap<Article, Integer> articles) {
        this.articles.clear();
        this.articles.putAll(articles);
    }

    // Override toString for display purposes
    @Override
    public String toString() {
        return nom.get(); // Use the property value
    }

    // Method to parse the code as an integer
    public int getCodeAsInt() throws NumberFormatException {
        try {
            return Integer.parseInt(getCode());
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Invalid numeric code: " + getCode());
        }
    }

    public int getCode1() {
        try {
            // Conversion du code String en int avec vérification de null
            return getCode() != null ? Integer.parseInt(getCode().trim()) : 0;
        } catch (NumberFormatException e) {
            // Gestion des erreurs de format + valeur par défaut
            System.err.println("Erreur de conversion du code: " + getCode());
            return 0; // Retourne 0 si conversion impossible
        }
    }
}