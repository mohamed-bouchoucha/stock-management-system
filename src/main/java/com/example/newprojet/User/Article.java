package com.example.newprojet.User;
import javafx.beans.property.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Article {
    private final StringProperty reference = new SimpleStringProperty();
    private final StringProperty designation = new SimpleStringProperty();
    private final BooleanProperty consommable = new SimpleBooleanProperty();
    private final StringProperty categorie = new SimpleStringProperty();
    private final DoubleProperty prix = new SimpleDoubleProperty();
    private final IntegerProperty quantiteStock = new SimpleIntegerProperty();
    private final IntegerProperty stockMinimal = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> datePeremption = new SimpleObjectProperty<>();
    private final BooleanProperty critique = new SimpleBooleanProperty();
    private List<MouvementStock> mouvements = new ArrayList<>();
    private List<LocalStockage> locauxStockage = new ArrayList<>();

    public Article() {
    }

    public Article(String reference, String designation, boolean consommable, String categorie,
                   double prix, int quantiteStock, int stockMinimal) {
        this();
        setReference(reference);
        setDesignation(designation);
        setConsommable(consommable);
        setCategorie(categorie);
        setPrix(prix);
        setQuantiteStock(quantiteStock);
        setStockMinimal(stockMinimal);
    }

    // Méthodes de statut
    public boolean estEnAlerte() {
        return getQuantiteStock() <= getStockMinimal();
    }

    public boolean estPerime() {
        return datePeremption.get() != null &&
                LocalDate.now().isAfter(datePeremption.get());
    }

    public boolean estEnAlertePeremption() {
        if (datePeremption.get() == null) return false;
        LocalDate alerteDate = datePeremption.get().minusMonths(1);
        return LocalDate.now().isAfter(alerteDate) && !estPerime();
    }

    // Getters/Setters standard
    public String getReference() { return reference.get(); }
    public void setReference(String value) { reference.set(value); }
    public StringProperty referenceProperty() { return reference; }

    public String getDesignation() { return designation.get(); }
    public void setDesignation(String value) { designation.set(value); }
    public StringProperty designationProperty() { return designation; }

    public boolean isConsommable() { return consommable.get(); }
    public void setConsommable(boolean value) { consommable.set(value); }
    public BooleanProperty consommableProperty() { return consommable; }

    public String getCategorie() { return categorie.get(); }
    public void setCategorie(String value) { categorie.set(value); }
    public StringProperty categorieProperty() { return categorie; }

    public double getPrix() { return prix.get(); }
    public void setPrix(double value) { prix.set(value); }
    public DoubleProperty prixProperty() { return prix; }

    public int getQuantiteStock() { return quantiteStock.get(); }
    public void setQuantiteStock(int value) { quantiteStock.set(value); }
    public IntegerProperty quantiteStockProperty() { return quantiteStock; }

    public int getStockMinimal() { return stockMinimal.get(); }
    public void setStockMinimal(int value) { stockMinimal.set(value); }
    public IntegerProperty stockMinimalProperty() { return stockMinimal; }

    public LocalDate getDatePeremption() { return datePeremption.get(); }
    public void setDatePeremption(LocalDate value) { datePeremption.set(value); }
    public ObjectProperty<LocalDate> datePeremptionProperty() { return datePeremption; }

    public boolean isCritique() { return critique.get(); }
    public void setCritique(boolean value) { critique.set(value); }
    public BooleanProperty critiqueProperty() { return critique; }

    // Gestion des collections
    public List<MouvementStock> getMouvements() { return mouvements; }
    public void setMouvements(List<MouvementStock> value) { mouvements = value; }

    public List<LocalStockage> getLocauxStockage() { return locauxStockage; }
    public void setLocauxStockage(List<LocalStockage> value) { locauxStockage = value; }

    @Override
    public String toString() {
        return getDesignation();
    }

    // Alias pour prix unitaire
    public double getPrixUnitaire() { return getPrix(); }
}