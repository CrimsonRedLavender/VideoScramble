module com.crimsonredlavender.videoscramble {
    requires javafx.controls;
    requires javafx.fxml;
    requires opencv;
    requires java.desktop;
    requires javafx.swing;


    opens com.crimsonredlavender.videoscramble to javafx.fxml;
    exports com.crimsonredlavender.videoscramble;
}