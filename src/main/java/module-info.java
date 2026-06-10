module ru.mikro.animeplayer {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires java.sql;
    requires jdk.jsobject;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;
    requires javafx.media;
    requires java.prefs;

    opens ru.mikro.animeplayer to javafx.fxml;
    opens ru.mikro.animeplayer.controller to javafx.fxml;
    opens ru.mikro.animeplayer.database to javafx.fxml;
    opens ru.mikro.animeplayer.dao to javafx.fxml;
    opens ru.mikro.animeplayer.model to javafx.fxml;


    exports ru.mikro.animeplayer;
}