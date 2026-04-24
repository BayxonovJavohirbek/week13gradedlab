module com.example.week13lab {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.week13lab to javafx.fxml;
    exports com.example.week13lab;
}