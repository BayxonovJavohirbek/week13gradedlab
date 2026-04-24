package com.example.week13lab;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;

public class ExpenseTracker extends Application {

    private TextField categoryField;
    private TextField amountField;
    private TextField noteField;
    private Label statusLabel;
    private TextArea summaryArea;

    private final String FILE_NAME = "expenses.txt";

    @Override
    public void start(Stage stage) {

        categoryField = new TextField();
        amountField = new TextField();
        noteField = new TextField();



        Label categoryLabel = new Label("Category:");
        Label amountLabel = new Label("Amount:");
        Label noteLabel = new Label("Note:");




        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(categoryLabel, 0, 0);
        grid.add(categoryField, 1, 0);
        grid.add(amountLabel, 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(noteLabel, 0, 2);
        grid.add(noteField, 1, 2);


        Button addButton = new Button("Add Expense");
        Button showButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");


        statusLabel = new Label();


        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(200);




        addButton.setOnAction(e -> {
            String category = categoryField.getText().trim();
            String amountText = amountField.getText().trim();
            String note = noteField.getText().trim();

            if (category.isEmpty() || amountText.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Category and Amount are required!");
                return;
            }

            try {
                double amount = Double.parseDouble(amountText);

                BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true));
                writer.write(category + "|" + amount + "|" + note);
                writer.newLine();
                writer.close();

                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("Saved!");

            } catch (NumberFormatException ex) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Invalid amount!");
            } catch (IOException ex) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Error saving file!");
            }
        });


        showButton.setOnAction(e -> {
            StringBuilder result = new StringBuilder();
            double total = 0;

            try {
                BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
                String line;

                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|");

                    if (parts.length >= 2) {
                        String category = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        String note = parts.length > 2 ? parts[2] : "";

                        result.append(category)
                                .append(" --- $")
                                .append(String.format("%.2f", amount));

                        if (!note.isEmpty()) {
                            result.append(" (").append(note).append(")");
                        }

                        result.append("\n");

                        total += amount;
                    }
                }

                reader.close();

                result.append("\nTotal: $").append(String.format("%.2f", total));
                summaryArea.setText(result.toString());

            } catch (IOException ex) {
                summaryArea.setText("Error reading file!");
            }
        });


        clearButton.setOnAction(e -> {
            categoryField.clear();
            amountField.clear();
            noteField.clear();
            statusLabel.setText("");
        });


        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        root.getChildren().addAll(
                grid,
                addButton,
                showButton,
                clearButton,
                statusLabel,
                summaryArea
        );

        Scene scene = new Scene(root, 460, 420);
        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }

}