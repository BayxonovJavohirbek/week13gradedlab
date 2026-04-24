package com.example.week13lab;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;

public class ContactBook extends Application {

    private Stage stage;

    private Scene listScene;
    private Scene addScene;

    private ListView<String> listView;
    private Label errorLabel;

    private TextField nameField;
    private TextField phoneField;
    private TextField emailField;

    private final String FILE_NAME = "contacts.txt";

    @Override
    public void start(Stage primaryStage) {

        this.stage = primaryStage;

        buildListScene();
        buildAddScene();

        stage.setScene(listScene);
        stage.setTitle("Contact Book");
        stage.show();
    }


    private void buildListScene() {

        listView = new ListView<>();
        errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        loadContacts();

        Button addBtn = new Button("Add New");
        Button deleteBtn = new Button("Delete Selected");
        Button refreshBtn = new Button("Refresh");

        addBtn.setOnAction(e -> stage.setScene(addScene));

        deleteBtn.setOnAction(e -> {
            String selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            deleteContact(selected);
            loadContacts();
        });

        refreshBtn.setOnAction(e -> loadContacts());

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        root.getChildren().addAll(
                listView,
                addBtn,
                deleteBtn,
                refreshBtn,
                errorLabel
        );

        listScene = new Scene(root, 480, 380);
    }


    private void buildAddScene() {

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        nameField = new TextField();
        phoneField = new TextField();
        emailField = new TextField();

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);

        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        Button saveBtn = new Button("Save");
        Button cancelBtn = new Button("Cancel");

        Label addError = new Label();
        addError.setStyle("-fx-text-fill: red;");

        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                addError.setText("All fields are required!");
                return;
            }

            try {
                BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true));
                writer.write(name + "|" + phone + "|" + email);
                writer.newLine();
                writer.close();

                // refresh list BEFORE switching back
                loadContacts();

                clearFields();
                addError.setText("");

                stage.setScene(listScene);

            } catch (IOException ex) {
                addError.setText("Error saving contact!");
            }
        });

        cancelBtn.setOnAction(e -> {
            clearFields();
            stage.setScene(listScene);
        });

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        root.getChildren().addAll(grid, saveBtn, cancelBtn, addError);

        addScene = new Scene(root, 480, 380);
    }

    private void loadContacts() {

        ArrayList<String> temp = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;
            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|");

                if (parts.length == 3) {
                    String formatted = parts[0] + " --- " + parts[1] + " / " + parts[2];
                    temp.add(formatted);
                }
            }

            listView.getItems().setAll(temp);
            errorLabel.setText("");

        } catch (IOException e) {
            errorLabel.setText("Error reading file!");
        }
    }

    private void deleteContact(String selected) {

        ArrayList<String> allLines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");

                String formatted = parts[0] + " --- " + parts[1] + " / " + parts[2];

                if (!formatted.equals(selected)) {
                    allLines.add(line);
                }
            }

        } catch (IOException e) {
            errorLabel.setText("Error deleting contact!");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, false))) {

            for (String l : allLines) {
                writer.write(l);
                writer.newLine();
            }

        } catch (IOException e) {
            errorLabel.setText("Error rewriting file!");
        }
    }

    private void clearFields() {
        nameField.clear();
        phoneField.clear();
        emailField.clear();
    }

}
