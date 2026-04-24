package com.example.week13lab;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;

public class FlashcardApp extends Application {

    private ArrayList<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingQuestion = true;

    private Label indexLabel;
    private Label cardLabel;


    private final String FILE_NAME = "cards.txt";

    @Override
    public void start(Stage stage) {


        if (!loadCards()) {
            Label error = new Label("No cards found. Add cards to cards.txt and restart.");
            VBox root = new VBox(error);
            root.setAlignment(Pos.CENTER);
            Scene scene = new Scene(root, 480, 300);
            stage.setScene(scene);
            stage.setTitle("Flashcard App");
            stage.show();
            return;
        }


        indexLabel = new Label();
        cardLabel = new Label();
        cardLabel.setWrapText(true);
        cardLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 20;");

        updateCard();


        Button flipButton = new Button("Flip");
        Button nextButton = new Button("Next");
        Button prevButton = new Button("Previous");



        flipButton.setOnAction(e -> {
            showingQuestion = !showingQuestion;
            updateCard();
        });


        nextButton.setOnAction(e -> {
            currentIndex = (currentIndex + 1) % cards.size();
            showingQuestion = true;
            updateCard();
        });


        prevButton.setOnAction(e -> {
            currentIndex = (currentIndex - 1 + cards.size()) % cards.size();
            showingQuestion = true;
            updateCard();
        });



        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                indexLabel,
                cardLabel,
                flipButton,
                nextButton,
                prevButton
        );

        Scene scene = new Scene(root, 480, 300);
        stage.setTitle("Flashcard App");
        stage.setScene(scene);
        stage.show();
    }

    private boolean loadCards() {
        File file = new File(FILE_NAME);

        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    cards.add(parts);
                }
            }
        } catch (IOException e) {
            return false;
        }

        return !cards.isEmpty();
    }

    private void updateCard() {
        String[] card = cards.get(currentIndex);

        indexLabel.setText("Card " + (currentIndex + 1) + " / " + cards.size());

        if (showingQuestion) {
            cardLabel.setText(card[0]);
            cardLabel.setStyle(
                    "-fx-font-size: 20px; " +
                            "-fx-font-weight: bold; " +
                            "-fx-padding: 20; " +
                            "-fx-background-color: lightblue;"
            );
        } else {
            cardLabel.setText(card[1]);
            cardLabel.setStyle(
                    "-fx-font-size: 20px; " +
                            "-fx-font-weight: bold; " +
                            "-fx-padding: 20; " +
                            "-fx-background-color: lightgreen;"
            );
        }
    }

}