package com.example.newprojet;

import com.example.newprojet.DAO.LocalStockageDAOImpl;
import com.example.newprojet.DAO.ServiceDAOImpl;
import com.example.newprojet.User.LocalStockage;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import com.example.newprojet.User.CommandeInterne;
import com.example.newprojet.User.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CommandeInterneEditDialogController {

    @FXML public ComboBox<LocalStockage> cboLocal;
    @FXML
    private TextField txtNumero;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<Service> cboService;


    @FXML
    private TextArea txtCommentaire;

    private Stage dialogStage;
    private CommandeInterne commandeInterne;
    private ServiceDAOImpl serviceDAO;
    private boolean okClicked = false;
    private LocalStockageDAOImpl localStockageDAO;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        // Configurer le DatePicker
        datePicker.setValue(LocalDate.now());

        // Configurer le convertisseur pour le ComboBox de services
        cboService.setConverter(new StringConverter<Service>() {
            @Override
            public String toString(Service service) {
                return service == null ? null : service.getNom();
            }

            @Override
            public Service fromString(String string) {
                return null; // Non utilisé
            }
        });
        cboLocal.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalStockage local) {
                return local == null ? null : local.getNom() + " (" + local.getCode() + ")";
            }

            @Override
            public LocalStockage fromString(String string) {
                return null;
            }
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setCommandeInterne(CommandeInterne commandeInterne) {
        this.commandeInterne = commandeInterne;

        txtNumero.setText(commandeInterne.getNumero());
        datePicker.setValue(commandeInterne.getDateCommande());

        // Si c'est une nouvelle commande, le numéro est modifiable, sinon non
        txtNumero.setEditable(commandeInterne.getNumero() == null || commandeInterne.getNumero().isEmpty());
    }

    public void setServiceDAO(ServiceDAOImpl serviceDAO) {
        this.serviceDAO = serviceDAO;

        // Charger les services
        List<Service> services = serviceDAO.findAll();
        cboService.setItems(FXCollections.observableArrayList(services));

        // Sélectionner le service de la commande si disponible
        if (commandeInterne != null && commandeInterne.getService() != null) {
            for (Service service : services) {
                if (service.getCode().equals(commandeInterne.getService().getCode())) {
                    cboService.getSelectionModel().select(service);
                    break;
                }
            }
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            commandeInterne.setNumero(txtNumero.getText());
            commandeInterne.setDateCommande(datePicker.getValue());
            commandeInterne.setService(cboService.getValue());
            commandeInterne.setCodeLocal(cboLocal.getValue().getCode());

            okClicked = true;
            dialogStage.close();
        }
    }
    public void setLocalStockageDAO(LocalStockageDAOImpl localStockageDAO) {
        this.localStockageDAO = localStockageDAO;

        // Charger les locaux
        List<LocalStockage> locaux = localStockageDAO.findAll();
        cboLocal.setItems(FXCollections.observableArrayList(locaux));

        // Sélectionner le local existant
        if (commandeInterne != null && commandeInterne.getCodeLocal() != null) {
            for (LocalStockage local : locaux) {
                if (local.getCode().equals(commandeInterne.getCodeLocal())) {
                    cboLocal.getSelectionModel().select(local);
                    break;
                }
            }
        }
    }
    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (txtNumero.getText() == null || txtNumero.getText().isEmpty()) {
            errorMessage += "Numéro invalide!\n";
        }

        if (datePicker.getValue() == null) {
            errorMessage += "Date invalide!\n";
        }

        if (cboService.getValue() == null) {
            errorMessage += "Service non sélectionné!\n";
        }

        if (cboLocal.getValue() == null) {
            errorMessage += "Local non sélectionné!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Champs invalides");
            alert.setHeaderText("Veuillez corriger les champs invalides");
            alert.setContentText(errorMessage);

            alert.showAndWait();

            return false;
        }
    }
}