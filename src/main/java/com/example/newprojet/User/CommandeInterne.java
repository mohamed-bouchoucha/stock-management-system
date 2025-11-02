package com.example.newprojet.User;

import com.example.newprojet.DAO.LocalStockageDAOImpl;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;

public class CommandeInterne {
    private final StringProperty numero = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateCommande = new SimpleObjectProperty<>();
    private final ObjectProperty<Service> service = new SimpleObjectProperty<>();
    private final StringProperty etat = new SimpleStringProperty();
    private final ListProperty<LigneCommandeInterne> lignes = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final StringProperty utilisateurCreation = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateCreation = new SimpleObjectProperty<>();
    private final StringProperty utilisateurModification = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateModification = new SimpleObjectProperty<>();
    private final StringProperty codeLocal = new SimpleStringProperty();


    public CommandeInterne() {
        setDateCommande(LocalDate.now());
        setDateCreation(LocalDate.now());
        setEtat("BROUILLON");
    }

    public CommandeInterne(String numero, Service service, String utilisateurCreation) {
        this();
        setNumero(numero);
        setService(service);
        setUtilisateurCreation(utilisateurCreation);
    }

    public void valider(String utilisateur) {
        if (!"BROUILLON".equals(getEtat())) {
            throw new IllegalStateException("La commande ne peut être validée que si elle est à l'état BROUILLON");
        }

        setEtat("VALIDEE");
        setUtilisateurModification(utilisateur);
        setDateModification(LocalDate.now());

        // Récupérer le local associé à la commande (à implémenter selon votre DAO)
        LocalStockage local = LocalStockageDAOImpl.getCodeLocal(String.valueOf(codeLocal));

        for (LigneCommandeInterne ligne : getLignes()) {
            Article article = ligne.getArticle();
            int quantite = ligne.getQuantite();

            // Utiliser le local de la commande (plus de local par ligne)
            // Retirer l'article du local de stockage
            local.retirerArticle(article, quantite);

            // Mettre à jour la quantité en stock de l'article
            article.setQuantiteStock(article.getQuantiteStock() - quantite);

            // Créer un mouvement de stock
            MouvementStock mouvement = new MouvementStock(
                    article,
                    "SORTIE",
                    quantite,
                    "Commande interne " + getNumero() + " pour " + getService().getNom(),
                    utilisateur
            );
            article.getMouvements().add(mouvement);
        }
    }

    // Property accessors
    public StringProperty numeroProperty() { return numero; }
    public ObjectProperty<LocalDate> dateCommandeProperty() { return dateCommande; }
    public ObjectProperty<Service> serviceProperty() { return service; }
    public StringProperty etatProperty() { return etat; }
    public ListProperty<LigneCommandeInterne> lignesProperty() { return lignes; }
    public StringProperty utilisateurCreationProperty() { return utilisateurCreation; }
    public ObjectProperty<LocalDate> dateCreationProperty() { return dateCreation; }
    public StringProperty utilisateurModificationProperty() { return utilisateurModification; }
    public ObjectProperty<LocalDate> dateModificationProperty() { return dateModification; }
    public StringProperty codeLocalProperty() { return codeLocal; }
    public String getCodeLocal() { return codeLocal.get(); }
    public void setCodeLocal(String value) { codeLocal.set(value); }

    // Getters
    public String getNumero() { return numero.get(); }
    public LocalDate getDateCommande() { return dateCommande.get(); }
    public Service getService() { return service.get(); }
    public String getEtat() { return etat.get(); }
    public ObservableList<LigneCommandeInterne> getLignes() { return lignes.get(); }
    public String getUtilisateurCreation() { return utilisateurCreation.get(); }
    public LocalDate getDateCreation() { return dateCreation.get(); }
    public String getUtilisateurModification() { return utilisateurModification.get(); }
    public LocalDate getDateModification() { return dateModification.get(); }

    // Setters
    public void setNumero(String value) { numero.set(value); }
    public void setDateCommande(LocalDate value) { dateCommande.set(value); }
    public void setService(Service value) { service.set(value); }
    public void setEtat(String value) { etat.set(value); }
    public void setLignes(ObservableList<LigneCommandeInterne> value) { lignes.set(value); }
    public void setUtilisateurCreation(String value) { utilisateurCreation.set(value); }
    public void setDateCreation(LocalDate value) { dateCreation.set(value); }
    public void setUtilisateurModification(String value) { utilisateurModification.set(value); }
    public void setDateModification(LocalDate value) { dateModification.set(value); }


    public int getNbArticles() {
        return getLignes().stream()
                .mapToInt(LigneCommandeInterne::getQuantite)
                .sum();
    }
}