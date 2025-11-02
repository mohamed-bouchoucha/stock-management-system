package com.example.newprojet.User;

import javafx.beans.property.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MouvementStock {
    private final ObjectProperty<Article> article = new SimpleObjectProperty<>();
    private final StringProperty type = new SimpleStringProperty();
    private final IntegerProperty quantite = new SimpleIntegerProperty();
    private final StringProperty motif = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> date = new SimpleObjectProperty<>();
    private final StringProperty utilisateur = new SimpleStringProperty();

    public MouvementStock() {
    }

    public MouvementStock(Article article, String type, int quantite, String motif, String utilisateur) {
        setArticle(article);
        setType(type);
        setQuantite(quantite);
        setMotif(motif);
        setDate(LocalDateTime.now());
        setUtilisateur(utilisateur);
    }

    // Property accessors
    public ObjectProperty<Article> articleProperty() { return article; }
    public StringProperty typeProperty() { return type; }
    public IntegerProperty quantiteProperty() { return quantite; }
    public StringProperty motifProperty() { return motif; }
    public ObjectProperty<LocalDateTime> dateProperty() { return date; }
    public StringProperty utilisateurProperty() { return utilisateur; }

    // Getters
    public Article getArticle() { return article.get(); }
    public String getType() { return type.get(); }
    public int getQuantite() { return quantite.get(); }
    public String getMotif() { return motif.get(); }
    public LocalDateTime getDate() { return date.get(); }
    public String getUtilisateur() { return utilisateur.get(); }

    // Setters
    public void setArticle(Article value) { article.set(value); }
    public void setType(String value) { type.set(value); }
    public void setQuantite(int value) { quantite.set(value); }
    public void setMotif(String value) { motif.set(value); }
    public void setDate(LocalDateTime value) { date.set(value); }
    public void setUtilisateur(String value) { utilisateur.set(value); }

    public LocalDate getDate1() {
        return date.get().toLocalDate();
    }
}