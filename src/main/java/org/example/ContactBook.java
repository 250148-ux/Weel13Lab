package org.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ContactBook extends Application {
    private Stage stage;
    private Scene scene1, scene2;

    private ListView<String> contactList;
    private ObservableList<String> contacts;
    private Label errorLabel1;

    private static final String FILE = "contacts.txt";

    @Override
    public void start(Stage stage){
        this.stage = stage;

        scene1 = buildScene1();
        scene2 = buildScene2();

        stage.setTitle("Contact Book");
        stage.setScene(scene1);
        stage.show();
    }

    private Scene buildScene1() {
        contacts = FXCollections.observableArrayList();
        contactList = new ListView<>(contacts);

        errorLabel1 = new Label();
        errorLabel1.setTextFill(Color.RED);

        Button addBtn = new Button("Add New");
        Button deleteBtn = new Button("Delete Selected");
        Button refreshBtn = new Button("Refresh");

        addBtn.setOnAction(e -> stage.setScene(scene2));

        deleteBtn.setOnAction(e -> {
            int idx = contactList.getSelectionModel().getSelectedIndex();
            if (idx < 0) {
                errorLabel1.setText("Select a contact to delete.");
                return;
            }
            contacts.remove(idx);
            saveAllContacts();
            errorLabel1.setText("");
        });

        refreshBtn.setOnAction(e -> loadContacts());

        HBox buttons = new HBox(10, addBtn, deleteBtn, refreshBtn);

        VBox root = new VBox(12, new Label("Contacts"), contactList, buttons, errorLabel1);
        root.setPadding(new Insets(20));

        loadContacts();

        return new Scene(root, 480, 380);
    }

    private Scene buildScene2() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        TextField nameField  = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();

        form.add(new Label("Name:"),0,0); form.add(nameField,1,0);
        form.add(new Label("Phone:"),0,1); form.add(phoneField,1,1);
        form.add(new Label("Email:"),0,2); form.add(emailField,1,2);

        Label errorLabel2 = new Label();
        errorLabel2.setTextFill(Color.RED);

        Button saveBtn   = new Button("Save");
        Button cancelBtn = new Button("Cancel");

        saveBtn.setOnAction(e -> {
            String name  = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                errorLabel2.setText("All fields are required.");
                return;
            }

            try {
                BufferedWriter writer = new BufferedWriter(new FileWriter(FILE, true));
                writer.write(name + "|" + phone + "|" + email);
                writer.newLine();
                writer.close();

                nameField.clear();
                phoneField.clear();
                emailField.clear();
                errorLabel2.setText("");

                loadContacts();
                stage.setScene(scene1);

            } catch (IOException ex) {
                errorLabel2.setText("Error saving contact.");
            }
        });

        cancelBtn.setOnAction(e -> {
            nameField.clear();
            phoneField.clear();
            emailField.clear();
            errorLabel2.setText("");
            stage.setScene(scene1);
        });

        HBox buttons = new HBox(10, saveBtn, cancelBtn);

        VBox root = new VBox(12, new Label("Add New Contact"), form, buttons, errorLabel2);
        root.setPadding(new Insets(20));

        return new Scene(root, 480, 380);
    }

    private void loadContacts() {
        contacts.clear();
        File file = new File(FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    contacts.add(parts[0] + " --- " + parts[2]);
                }
            }
        } catch (IOException e) {
            errorLabel1.setText("Error reading contacts.");
        }
    }

    private void saveAllContacts() {
        File file = new File(FILE);
        List<String> lines = new ArrayList<>();

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            } catch (IOException e) {
                errorLabel1.setText("Error reading file.");
                return;
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (String contact : contacts) {
                String[] display = contact.split(" --- ");
                for (String rawLine : lines) {
                    String[] parts = rawLine.split("\\|");
                    if (parts.length >= 3 && parts[0].equals(display[0])) {
                        writer.write(rawLine);
                        writer.newLine();
                        break;
                    }
                }
            }
        } catch (IOException e) {
            errorLabel1.setText("Error saving contacts.");
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
