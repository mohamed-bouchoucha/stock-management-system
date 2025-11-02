package com.example.newprojet.User;

import javafx.beans.property.*;
import java.util.Objects;

public class LigneCommandeInterne {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final ObjectProperty<Article> article = new SimpleObjectProperty<>();
    private final IntegerProperty quantite = new SimpleIntegerProperty();
    private final ObjectProperty<LocalStockage> local = new SimpleObjectProperty<>();
    private final DoubleProperty prixUnitaire = new SimpleDoubleProperty();
    private final ObjectProperty<CommandeInterne> commandeInterne = new SimpleObjectProperty<>();

    public LigneCommandeInterne() {
    }

    public LigneCommandeInterne(int id, Article article, int quantite,
                                LocalStockage local, double prixUnitaire,
                                CommandeInterne commandeInterne) {
        setId(id);
        setArticle(article);
        setQuantite(quantite);
        setLocal(local);
        setPrixUnitaire(prixUnitaire);
        setCommandeInterne(commandeInterne);
    }

    // Property accessors
    public IntegerProperty idProperty() { return id; }
    public ObjectProperty<Article> articleProperty() { return article; }
    public IntegerProperty quantiteProperty() { return quantite; }
    public ObjectProperty<LocalStockage> localProperty() { return local; }
    public DoubleProperty prixUnitaireProperty() { return prixUnitaire; }
    public ObjectProperty<CommandeInterne> commandeInterneProperty() { return commandeInterne; }

    // Getters
    public int getId() { return id.get(); }
    public Article getArticle() { return article.get(); }
    public int getQuantite() { return quantite.get(); }
    public LocalStockage getLocal() { return local.get(); }
    public double getPrixUnitaire() { return prixUnitaire.get(); }
    public CommandeInterne getCommandeInterne() { return commandeInterne.get(); }

    // Setters
    public void setId(int value) { id.set(value); }
    public void setArticle(Article value) { article.set(value); }
    public void setQuantite(int value) { quantite.set(value); }
    public void setLocal(LocalStockage value) { local.set(value); }
    public void setPrixUnitaire(double value) { prixUnitaire.set(value); }
    public void setCommandeInterne(CommandeInterne value) { commandeInterne.set(value); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LigneCommandeInterne that = (LigneCommandeInterne) o;
        return getId() == that.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return "LigneCommandeInterne{" +
                "id=" + getId() +
                ", article=" + getArticle() +
                ", quantite=" + getQuantite() +
                ", local=" + getLocal() +
                ", prixUnitaire=" + getPrixUnitaire() +
                '}';
    }
}