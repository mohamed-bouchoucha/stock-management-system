module com.example.newprojet {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.sql;
    requires mysql.connector.java;
    requires java.desktop;
    requires itextpdf;
    requires org.apache.poi.ooxml;

    opens com.example.newprojet to javafx.fxml,javafx.base;
    exports com.example.newprojet;
    opens com.example.newprojet.User to javafx.base, javafx.fxml;


}