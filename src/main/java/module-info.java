module com.example.parkingcontrolyouknowperro {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.parkingcontrolyouknowperro to javafx.fxml;
    exports com.example.parkingcontrolyouknowperro;
}