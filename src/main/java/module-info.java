module co.edu.poli.mathshoprush {
    requires javafx.controls;
    requires javafx.fxml;

    opens co.edu.poli.mathshoprush.controlador to javafx.fxml;

    exports co.edu.poli.mathshoprush;
}
