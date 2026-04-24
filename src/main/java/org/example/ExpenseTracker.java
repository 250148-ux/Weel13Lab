package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;

public class ExpenseTracker extends Application {
    @Override
    public void start(Stage stage){
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        TextField categoryField = new TextField();
        TextField amountField = new TextField();
        TextField noteField = new TextField();

        form.add(new Label("Category:"),0,0);
        form.add(categoryField,1,0);
        form.add(new Label("Amount:"), 0, 1);
        form.add(amountField,1, 1);
        form.add(new Label("Note:"),0, 2);
        form.add(noteField,1, 2);

        Button addBtn = new Button("Add Expense");
        Button summaryBtn = new Button("Show Summary");
        Button clearBtn = new Button("Clear Fields");

        HBox buttons = new HBox(10, addBtn, summaryBtn, clearBtn);

        Label statusLabel = new Label();

        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(150);

        addBtn.setOnAction(e -> {
            String category = categoryField.getText().trim();
            String amountStr = amountField.getText().trim();
            String note = noteField.getText().trim();

            if (category.isEmpty() || amountStr.isEmpty()) {
                statusLabel.setText("Error: Category and Amount are required.");
                statusLabel.setTextFill(Color.RED);
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                BufferedWriter writer = new BufferedWriter(new FileWriter("expenses.txt", true));
                writer.write(category + "|" + amount + "|" + note);
                writer.newLine();
                writer.close();

                statusLabel.setText("Saved!");
                statusLabel.setTextFill(Color.GREEN);

            } catch (NumberFormatException ex) {
                statusLabel.setText("Error: Amount must be a number.");
                statusLabel.setTextFill(Color.RED);
            } catch (IOException ex) {
                statusLabel.setText("Error: Could not save to file.");
                statusLabel.setTextFill(Color.RED);
            }
        });

        summaryBtn.setOnAction(e -> {
            File file = new File("expenses.txt");
            if (!file.exists()) {
                summaryArea.setText("No expenses found.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            double total = 0;

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 2) {
                        String cat    = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        String note   = parts.length >= 3 ? parts[2] : "";
                        total += amount;
                        sb.append(cat).append(" --- $")
                                .append(String.format("%.2f", amount))
                                .append(" (").append(note).append(")\n");
                    }
                }
                sb.append("\nTotal:   $").append(String.format("%.2f", total));
                summaryArea.setText(sb.toString());

            } catch (IOException ex) {
                summaryArea.setText("Error reading file.");
            }
        });

        clearBtn.setOnAction(e -> {
            categoryField.clear();
            amountField.clear();
            noteField.clear();
            statusLabel.setText("");
        });

        VBox root = new VBox(12, form, buttons, statusLabel, summaryArea);
        root.setPadding(new Insets(20));
        
        Scene scene = new Scene(root, 460, 420);
        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
