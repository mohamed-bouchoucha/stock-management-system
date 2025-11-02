package com.example.newprojet.User;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Fournisseur {
    // Properties for JavaFX
    private final StringProperty code = new SimpleStringProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty adresse = new SimpleStringProperty();
    private final StringProperty telephone = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final ObservableList<CommandeExterne> commandes = FXCollections.observableArrayList();

    // Default Constructor
    public Fournisseur() {
        // Initialize default values if needed
    }

    // Parameterized Constructor
    public Fournisseur(String code, String nom, String adresse, String telephone, String email) {
        setCode(code);
        setNom(nom);
        setAdresse(adresse);
        setTelephone(telephone);
        setEmail(email);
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

    public String getAdresse() {
        return adresse.get();
    }

    public void setAdresse(String adresse) {
        this.adresse.set(adresse);
    }

    public StringProperty adresseProperty() {
        return adresse;
    }

    public String getTelephone() {
        return telephone.get();
    }

    public void setTelephone(String telephone) {
        this.telephone.set(telephone);
    }

    public StringProperty telephoneProperty() {
        return telephone;
    }

    public String getEmail() {
        return email.get();
    }

    public void setEmail(String email) {
        this.email.set(email);
    }

    public StringProperty emailProperty() {
        return email;
    }

    public ObservableList<CommandeExterne> getCommandes() {
        return commandes;
    }

    public void setCommandes(ObservableList<CommandeExterne> commandes) {
        this.commandes.setAll(commandes);
    }

    // Override toString for display purposes
    @Override
    public String toString() {
        return nom.get(); // Use the property value
    }
}