package com.example.newprojet.User;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import java.time.LocalDate;

public class CommandeExterne {
    private final StringProperty numero = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateCommande = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> dateLivraison = new SimpleObjectProperty<>();
    private final ObjectProperty<Fournisseur> fournisseur = new SimpleObjectProperty<>();
    private final StringProperty etat = new SimpleStringProperty();
    private final ListProperty<LigneCommandeExterne> lignes = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final StringProperty utilisateurCreation = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateCreation = new SimpleObjectProperty<>();
    private final StringProperty utilisateurModification = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateModification = new SimpleObjectProperty<>();

    public CommandeExterne() {
        setDateCommande(LocalDate.now());
        setDateCreation(LocalDate.now());
        setEtat("BROUILLON");
        lignes.addListener((ListChangeListener.Change<? extends LigneCommandeExterne> c) -> {
            total.set(getTotal());
        });
    }

    public CommandeExterne(String numero, Fournisseur fournisseur, String utilisateurCreation) {
        this();
        setNumero(numero);
        setFournisseur(fournisseur);
        setUtilisateurCreation(utilisateurCreation);
    }

    public double getMontantTotal() {
        return getLignes().stream()
                .mapToDouble(LigneCommandeExterne::getMontant)
                .sum();
    }

    public void valider(String utilisateur) {
        if (!"BROUILLON".equals(getEtat())) {
            throw new IllegalStateException("La commande ne peut être validée que si elle est à l'état BROUILLON");
        }
        setEtat("VALIDEE");
        setUtilisateurModification(utilisateur);
        setDateModification(LocalDate.now());
    }

    public void livrer(String utilisateur, LocalStockage local) {
        if (!"VALIDEE".equals(getEtat())) {
            throw new IllegalStateException("La commande ne peut être livrée que si elle est à l'état VALIDEE");
        }

        setEtat("LIVREE");
        setDateLivraison(LocalDate.now());
        setUtilisateurModification(utilisateur);
        setDateModification(LocalDate.now());

        // Mettre à jour le stock
        for (LigneCommandeExterne ligne : getLignes()) {
            Article article = ligne.getArticle();
            int quantite = ligne.getQuantite();

            // Ajouter l'article au local de stockage
            local.ajouterArticle(article, quantite);

            // Mettre à jour la quantité en stock de l'article
            article.setQuantiteStock(article.getQuantiteStock() + quantite);

            // Créer un mouvement de stock avec le nouveau constructeur
            MouvementStock mouvement = new MouvementStock(
                    article,                    // Article
                    "ENTREE",                   // Type de mouvement
                    quantite,                   // Quantité
                    "Livraison commande " + getNumero(),  // Motif
                    utilisateur                 // Utilisateur responsable
            );
            article.getMouvements().add(mouvement);
        }
    }
    private final ReadOnlyDoubleWrapper total =
            new ReadOnlyDoubleWrapper(this, "total", 0);

    // Property accessors
    public StringProperty numeroProperty() { return numero; }
    public ObjectProperty<LocalDate> dateCommandeProperty() { return dateCommande; }
    public ObjectProperty<LocalDate> dateLivraisonProperty() { return dateLivraison; }
    public ObjectProperty<Fournisseur> fournisseurProperty() { return fournisseur; }
    public StringProperty etatProperty() { return etat; }
    public ListProperty<LigneCommandeExterne> lignesProperty() { return lignes; }
    public StringProperty utilisateurCreationProperty() { return utilisateurCreation; }
    public ObjectProperty<LocalDate> dateCreationProperty() { return dateCreation; }
    public StringProperty utilisateurModificationProperty() { return utilisateurModification; }
    public ObjectProperty<LocalDate> dateModificationProperty() { return dateModification; }

    // Getters
    public String getNumero() { return numero.get(); }
    public LocalDate getDateCommande() { return dateCommande.get(); }
    public LocalDate getDateLivraison() { return dateLivraison.get(); }
    public Fournisseur getFournisseur() { return fournisseur.get(); }
    public String getEtat() { return etat.get(); }
    public ObservableList<LigneCommandeExterne> getLignes() { return lignes.get(); }
    public String getUtilisateurCreation() { return utilisateurCreation.get(); }
    public LocalDate getDateCreation() { return dateCreation.get(); }
    public String getUtilisateurModification() { return utilisateurModification.get(); }
    public LocalDate getDateModification() { return dateModification.get(); }

    // Setters
    public void setNumero(String value) { numero.set(value); }
    public void setDateCommande(LocalDate value) { dateCommande.set(value); }
    public void setDateLivraison(LocalDate value) { dateLivraison.set(value); }
    public void setFournisseur(Fournisseur value) { fournisseur.set(value); }
    public void setEtat(String value) { etat.set(value); }
    public void setLignes(ObservableList<LigneCommandeExterne> value) { lignes.set(value); }
    public void setUtilisateurCreation(String value) { utilisateurCreation.set(value); }
    public void setDateCreation(LocalDate value) { dateCreation.set(value); }
    public void setUtilisateurModification(String value) { utilisateurModification.set(value); }
    public void setDateModification(LocalDate value) { dateModification.set(value); }

    public int getNbArticles() {
        return getLignes().stream()
                .mapToInt(LigneCommandeExterne::getQuantite)
                .sum();
    }

    public double getTotal() {
        return getLignes().stream()
                .mapToDouble(LigneCommandeExterne::getMontant)
                .sum();
    }
}