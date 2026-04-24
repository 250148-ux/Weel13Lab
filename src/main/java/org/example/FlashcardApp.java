package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FlashcardApp extends Application {
    private List<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingQuestion = true;

    @Override
    public void start(Stage stage){
        loadCards();

        Label indexLabel = new Label();
        indexLabel.setFont(Font.font(14));

        Label cardLabel = new Label();
        cardLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        cardLabel.setWrapText(true);
        cardLabel.setAlignment(Pos.CENTER);
        cardLabel.setMaxWidth(400);
        cardLabel.setMinHeight(80);
        cardLabel.setStyle("-fx-background-color: lightblue; -fx-padding: 16; -fx-background-radius: 8;");

        if (cards.isEmpty()) {
            indexLabel.setText("");
            cardLabel.setText("No cards found. Add cards to cards.txt and restart.");
            cardLabel.setStyle("-fx-background-color: lightyellow; -fx-padding: 16; -fx-background-radius: 8;");

            VBox root = new VBox(16, indexLabel, cardLabel);
            root.setPadding(new Insets(30));
            root.setAlignment(Pos.CENTER);
            stage.setScene(new Scene(root, 480, 300));
            stage.setTitle("Flashcard App");
            stage.show();
            return;
        }

        Button flipBtn  = new Button("Flip");
        Button prevBtn  = new Button("Previous");
        Button nextBtn  = new Button("Next");
        HBox buttons = new HBox(16, prevBtn, flipBtn, nextBtn);
        buttons.setAlignment(Pos.CENTER);

        Runnable updateDisplay = () -> {
            String[] card = cards.get(currentIndex);
            indexLabel.setText("Card " + (currentIndex + 1) + " / " + cards.size());
            if (showingQuestion) {
                cardLabel.setText(card[0]);
                cardLabel.setStyle("-fx-background-color: lightblue; -fx-padding: 16; -fx-background-radius: 8;");
            } else {
                cardLabel.setText(card[1]);
                cardLabel.setStyle("-fx-background-color: lightgreen; -fx-padding: 16; -fx-background-radius: 8;");
            }
        };

        updateDisplay.run();

        flipBtn.setOnAction(e -> {
            showingQuestion = !showingQuestion;
            updateDisplay.run();
        });

        nextBtn.setOnAction(e -> {
            currentIndex = (currentIndex + 1) % cards.size();
            showingQuestion = true;
            updateDisplay.run();
        });

        prevBtn.setOnAction(e -> {
            currentIndex = (currentIndex - 1 + cards.size()) % cards.size();
            showingQuestion = true;
            updateDisplay.run();
        });

        VBox root = new VBox(16, indexLabel, cardLabel, buttons);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(root, 480, 300));
        stage.setTitle("Flashcard App");
        stage.show();
    }

    private void loadCards() {
        File file = new File("cards.txt");
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    cards.add(new String[]{parts[0].trim(), parts[1].trim()});
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading cards.txt");
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
