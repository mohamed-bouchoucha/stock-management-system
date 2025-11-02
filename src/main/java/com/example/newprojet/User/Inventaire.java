package com.example.newprojet.User;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant un inventaire de stock.
 * Un inventaire permet de vérifier et ajuster les quantités réelles en stock.
 */
public class Inventaire {
    private final IntegerProperty id = new SimpleIntegerProperty(this, "id");
    private final ObjectProperty<LocalDate> dateInventaire = new SimpleObjectProperty<>(this, "dateInventaire");
    private final StringProperty reference = new SimpleStringProperty(this, "reference");
    private final StringProperty description = new SimpleStringProperty(this, "description");
    private final StringProperty etat = new SimpleStringProperty(this, "etat");
    private final StringProperty responsable = new SimpleStringProperty(this, "responsable");
    private final ObjectProperty<LocalStockage> localStockage = new SimpleObjectProperty<>(this, "localStockage");
    private final List<LigneInventaire> lignesInventaire = new ArrayList<>();

    /**
     * Constructeur par défaut.
     */
    public Inventaire() {
        this(0, LocalDate.now(), "", "", "BROUILLON", "", null);
    }

    /**
     * Constructeur avec paramètres.
     *
     * @param id            Identifiant de l'inventaire
     * @param dateInventaire Date de l'inventaire
     * @param reference     Référence de l'inventaire
     * @param description   Description de l'inventaire
     * @param etat          État de l'inventaire (BROUILLON, EN_COURS, TERMINÉ)
     * @param responsable   Nom du responsable de l'inventaire
     * @param localStockage Local de stockage concerné par l'inventaire
     */
    public Inventaire(int id, LocalDate dateInventaire, String reference, String description,
                      String etat, String responsable, LocalStockage localStockage) {
        this.id.set(id);
        this.dateInventaire.set(dateInventaire);
        this.reference.set(reference);
        this.description.set(description);
        this.etat.set(etat);
        this.responsable.set(responsable);
        this.localStockage.set(localStockage);
    }

    // Getters et setters pour id
    public int getId() {
        return id.get();
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public IntegerProperty idProperty() {
        return id;
    }

    // Getters et setters pour dateInventaire
    public LocalDate getDateInventaire() {
        return dateInventaire.get();
    }

    public void setDateInventaire(LocalDate dateInventaire) {
        this.dateInventaire.set(dateInventaire);
    }

    public ObjectProperty<LocalDate> dateInventaireProperty() {
        return dateInventaire;
    }

    // Getters et setters pour reference
    public String getReference() {
        return reference.get();
    }

    public void setReference(String reference) {
        this.reference.set(reference);
    }

    public StringProperty referenceProperty() {
        return reference;
    }

    // Getters et setters pour description
    public String getDescription() {
        return description.get();
    }

    public void setDescription(String description) {
        this.description.set(description);
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    // Getters et setters pour etat
    public String getEtat() {
        return etat.get();
    }

    public void setEtat(String etat) {
        this.etat.set(etat);
    }

    public StringProperty etatProperty() {
        return etat;
    }

    // Getters et setters pour responsable
    public String getResponsable() {
        return responsable.get();
    }

    public void setResponsable(String responsable) {
        this.responsable.set(responsable);
    }

    public StringProperty responsableProperty() {
        return responsable;
    }

    // Getters et setters pour localStockage
    public LocalStockage getLocalStockage() {
        return localStockage.get();
    }

    public void setLocalStockage(LocalStockage localStockage) {
        this.localStockage.set(localStockage);
    }

    public ObjectProperty<LocalStockage> localStockageProperty() {
        return localStockage;
    }

    // Méthodes pour gérer les lignes d'inventaire
    public List<LigneInventaire> getLignesInventaire() {
        return new ArrayList<>(lignesInventaire);
    }

    public void addLigneInventaire(LigneInventaire ligne) {
        lignesInventaire.add(ligne);
    }

    public void removeLigneInventaire(LigneInventaire ligne) {
        lignesInventaire.remove(ligne);
    }

    public void clearLignesInventaire() {
        lignesInventaire.clear();
    }

    /**
     * Calcule l'écart total entre les quantités théoriques et réelles.
     *
     * @return Le nombre total d'articles en écart
     */
    public int calculerEcartTotal() {
        int ecartTotal = 0;
        for (LigneInventaire ligne : lignesInventaire) {
            ecartTotal += Math.abs(ligne.getQuantiteTheorique() - ligne.getQuantiteReelle());
        }
        return ecartTotal;
    }

    /**
     * Vérifie si l'inventaire est équilibré (pas d'écart).
     *
     * @return true si l'inventaire est équilibré, false sinon
     */
    public boolean isEquilibre() {
        return calculerEcartTotal() == 0;
    }

    /**
     * Valide l'inventaire en mettant à jour les stocks des articles.
     * Cette méthode devrait être appelée lorsque l'inventaire est terminé.
     */
    public void validerInventaire() {
        if ("TERMINÉ".equals(getEtat())) {
            // La logique pour mettre à jour les stocks serait implémentée ici
            // Par exemple, appeler une méthode du com.example.newprojet.DAO pour mettre à jour les quantités
        }
    }

    @Override
    public String toString() {
        return "Inventaire{" +
                "id=" + getId() +
                ", reference='" + getReference() + '\'' +
                ", date=" + getDateInventaire() +
                ", état='" + getEtat() + '\'' +
                ", lignes=" + lignesInventaire.size() +
                '}';
    }

    /**
     * Classe interne représentant une ligne d'inventaire.
     */
    public static class LigneInventaire {
        private final IntegerProperty id = new SimpleIntegerProperty(this, "id");
        private final ObjectProperty<Article> article = new SimpleObjectProperty<>(this, "article");
        private final IntegerProperty quantiteTheorique = new SimpleIntegerProperty(this, "quantiteTheorique");
        private final IntegerProperty quantiteReelle = new SimpleIntegerProperty(this, "quantiteReelle");
        private final StringProperty observations = new SimpleStringProperty(this, "observations");

        /**
         * Constructeur par défaut.
         */
        public LigneInventaire() {
            this(0, null, 0, 0, "");
        }

        /**
         * Constructeur avec paramètres.
         *
         * @param id                Identifiant de la ligne
         * @param article           Article concerné
         * @param quantiteTheorique Quantité théorique en stock
         * @param quantiteReelle    Quantité réelle comptée
         * @param observations      Observations sur la ligne d'inventaire
         */
        public LigneInventaire(int id, Article article, int quantiteTheorique, int quantiteReelle, String observations) {
            this.id.set(id);
            this.article.set(article);
            this.quantiteTheorique.set(quantiteTheorique);
            this.quantiteReelle.set(quantiteReelle);
            this.observations.set(observations);
        }

        // Getters et setters pour id
        public int getId() {
            return id.get();
        }

        public void setId(int id) {
            this.id.set(id);
        }

        public IntegerProperty idProperty() {
            return id;
        }

        // Getters et setters pour article
        public Article getArticle() {
            return article.get();
        }

        public void setArticle(Article article) {
            this.article.set(article);
        }

        public ObjectProperty<Article> articleProperty() {
            return article;
        }

        // Getters et setters pour quantiteTheorique
        public int getQuantiteTheorique() {
            return quantiteTheorique.get();
        }

        public void setQuantiteTheorique(int quantiteTheorique) {
            this.quantiteTheorique.set(quantiteTheorique);
        }

        public IntegerProperty quantiteTheoriqueProperty() {
            return quantiteTheorique;
        }

        // Getters et setters pour quantiteReelle
        public int getQuantiteReelle() {
            return quantiteReelle.get();
        }

        public void setQuantiteReelle(int quantiteReelle) {
            this.quantiteReelle.set(quantiteReelle);
        }

        public IntegerProperty quantiteReelleProperty() {
            return quantiteReelle;
        }

        // Getters et setters pour observations
        public String getObservations() {
            return observations.get();
        }

        public void setObservations(String observations) {
            this.observations.set(observations);
        }

        public StringProperty observationsProperty() {
            return observations;
        }

        /**
         * Calcule l'écart entre la quantité théorique et la quantité réelle.
         *
         * @return L'écart (peut être négatif)
         */
        public int calculerEcart() {
            return getQuantiteReelle() - getQuantiteTheorique();
        }

        @Override
        public String toString() {
            return "LigneInventaire{" +
                    "id=" + getId() +
                    ", article=" + (getArticle() != null ? getArticle().getDesignation() : "null") +
                    ", théorique=" + getQuantiteTheorique() +
                    ", réelle=" + getQuantiteReelle() +
                    ", écart=" + calculerEcart() +
                    '}';
        }
    }
}