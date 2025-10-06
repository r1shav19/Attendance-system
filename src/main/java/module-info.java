module com.example.myattendancesystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires org.apache.poi.ooxml;
    requires org.apache.poi.poi;

    opens com.example.myattendancesystem to javafx.fxml;
    opens com.example.myattendancesystem.controller to javafx.fxml;
    exports com.example.myattendancesystem;
    exports com.example.myattendancesystem.controller;
    exports com.example.myattendancesystem.model;
    exports com.example.myattendancesystem.service;
    exports com.example.myattendancesystem.dao;
    exports com.example.myattendancesystem.database;
}