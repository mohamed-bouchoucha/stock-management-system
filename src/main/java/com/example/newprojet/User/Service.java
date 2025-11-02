package com.example.newprojet.User;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Service {
    // Properties for JavaFX
    private final StringProperty code = new SimpleStringProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty responsable = new SimpleStringProperty();

    // Default Constructor
    public Service() {
        // Initialize default values if needed
    }

    // Parameterized Constructor
    public Service(String code, String nom, String responsable) {
        setCode(code);
        setNom(nom);
        setResponsable(responsable);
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

    public String getResponsable() {
        return responsable.get();
    }

    public void setResponsable(String responsable) {
        this.responsable.set(responsable);
    }

    public StringProperty responsableProperty() {
        return responsable;
    }

    // Override toString for display purposes
    @Override
    public String toString() {
        return nom.get(); // Use the property value
    }
}