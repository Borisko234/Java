module cz.cvut.fel.dzadobor.demo {
    requires javafx.controls;
    requires com.fasterxml.jackson.databind;
    requires java.desktop;
    requires java.logging;

    opens cz.cvut.fel.semestralka_test_mapy to javafx.fxml;
    exports cz.cvut.fel.semestralka_test_mapy;
    exports cz.cvut.fel.semestralka_test_mapy.view;

    exports cz.cvut.fel.semestralka_test_mapy.model;
    opens cz.cvut.fel.semestralka_test_mapy.model to com.fasterxml.jackson.databind, javafx.fxml;
    opens cz.cvut.fel.semestralka_test_mapy.view to com.fasterxml.jackson.databind, javafx.fxml;
}
