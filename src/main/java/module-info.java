/**
 * Module description of the app: which libraries it needs
 * and which of its packages other libraries may look into.
 */
module kg.ecla.album {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;              // sound effects (AudioClip)
    requires javafx.swing;              // SwingFXUtils, to save the makeup picture as PNG
    requires java.desktop;              // ImageIO writes the PNG file
    requires java.sql;                  // JDBC API
    requires org.xerial.sqlitejdbc;     // SQLite driver

    opens kg.ecla.album.controller to javafx.fxml;   // FXML injects @FXML fields
    opens kg.ecla.album.model to javafx.base;        // TableView reads getters

    exports kg.ecla.album;
}
