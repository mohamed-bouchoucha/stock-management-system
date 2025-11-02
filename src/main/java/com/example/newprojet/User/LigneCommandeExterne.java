package com.example.newprojet.User;

import javafx.beans.property.*;

public class LigneCommandeExterne {
    private final ObjectProperty<Article> article = new SimpleObjectProperty<>();
    private final IntegerProperty quantite = new SimpleIntegerProperty();
    private final DoubleProperty prixUnitaire = new SimpleDoubleProperty();

    public LigneCommandeExterne() {
    }

    public LigneCommandeExterne(Article article, int quantite, double prixUnitaire) {
        setArticle(article);
        setQuantite(quantite);
        setPrixUnitaire(prixUnitaire);
    }

    public double getMontant() {
        return getQuantite() * getPrixUnitaire();
    }

    // Property accessors
    public ObjectProperty<Article> articleProperty() { return article; }
    public IntegerProperty quantiteProperty() { return quantite; }
    public DoubleProperty prixUnitaireProperty() { return prixUnitaire; }

    // Getters
    public Article getArticle() { return article.get(); }
    public int getQuantite() { return quantite.get(); }
    public double getPrixUnitaire() { return prixUnitaire.get(); }

    // Setters
    public void setArticle(Article value) { article.set(value); }
    public void setQuantite(int value) { quantite.set(value); }
    public void setPrixUnitaire(double value) { prixUnitaire.set(value); }
}