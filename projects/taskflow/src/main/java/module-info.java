module com.example.taskflow {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.prefs;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    exports com.example.taskflow;

    opens com.example.taskflow.ui to javafx.fxml;
    opens com.example.taskflow.domain.model to com.fasterxml.jackson.databind;
    opens com.example.taskflow.infrastructure.persistence to com.fasterxml.jackson.databind;
}
