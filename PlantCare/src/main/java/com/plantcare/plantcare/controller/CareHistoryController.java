
package com.plantcare.plantcare.controller;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.stream.Collectors;

import com.plantcare.plantcare.model.CareHistory;
import com.plantcare.plantcare.model.Plant;
import com.plantcare.plantcare.service.DataStore;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class CareHistoryController {

    @FXML private ComboBox<Plant> plantBox;
    @FXML private ComboBox<String> careTypeBox;
    @FXML private ComboBox<String> filterBox;
    @FXML private DatePicker datePicker;
    @FXML private TextArea notesArea;
    @FXML private TextField searchField;
    @FXML private Label messageLabel;

    @FXML private TableView<CareHistory> historyTable;

    @FXML private TableColumn<CareHistory, String> plantCol;
    @FXML private TableColumn<CareHistory, String> typeCol;
    @FXML private TableColumn<CareHistory, LocalDate> dateCol;
    @FXML private TableColumn<CareHistory, String> notesCol;

    @FXML
    public void initialize() {

        plantBox.setItems(
            FXCollections.observableArrayList(DataStore.plants)
        );

        careTypeBox.getItems().addAll(
            "Watering", "Fertilizing"
        );

        filterBox.getItems().addAll(
            "All Activities", "Watering", "Fertilizing"
        );

        filterBox.setValue("All Activities");
        datePicker.setValue(LocalDate.now());

        plantCol.setCellValueFactory(
            new PropertyValueFactory<>("plantName")
        );

        typeCol.setCellValueFactory(
            new PropertyValueFactory<>("careType")
        );

        dateCol.setCellValueFactory(
            new PropertyValueFactory<>("date")
        );

        notesCol.setCellValueFactory(
            new PropertyValueFactory<>("notes")
        );

        // Live search using a lambda expression
        searchField.textProperty().addListener(
            (observable, oldValue, newValue) -> refreshTable()
        );

        // Filter records
        filterBox.setOnAction(event -> refreshTable());

        // Select a record by double-clicking
        historyTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                loadSelectedRecord();
            }
        });

        refreshTable();
    }

    // Display, search, filter and sort records
    private void refreshTable() {

        String search = searchField.getText()
                                   .trim().toLowerCase();

        String filter = filterBox.getValue();

        historyTable.setItems(
            FXCollections.observableArrayList(
                DataStore.careHistory.stream()
                    .filter(record ->
                        record.getPlantName()
                              .toLowerCase().contains(search))
                    .filter(record ->
                        "All Activities".equals(filter)
                        || record.getCareType().equals(filter))
                    .sorted(Comparator.comparing(
                        CareHistory::getDate).reversed())
                    .collect(Collectors.toList())
            )
        );
    }

    // Add a new care record
    @FXML
    private void onAdd() {

        if (!validateInput()) {
            return;
        }

        if (isDuplicate(null)) {
    showMessage("This care record already exists.", true);
    return;
}

        CareHistory record = new CareHistory(
            plantBox.getValue(),
            careTypeBox.getValue(),
            datePicker.getValue(),
            notesArea.getText().trim()
        );

        DataStore.careHistory.add(record);

        refreshTable();
        onClear();
        showMessage("Record added successfully.", false);
    }

    // Load selected record into the form
    private void loadSelectedRecord() {

        CareHistory selected =
            historyTable.getSelectionModel().getSelectedItem();

        if (selected != null) {
            plantBox.setValue(selected.getPlant());
            careTypeBox.setValue(selected.getCareType());
            datePicker.setValue(selected.getDate());
            notesArea.setText(selected.getNotes());
        }
    }

    // Update an existing record
    @FXML
    private void onUpdate() {

        CareHistory selected =
            historyTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Please select a record.", true);
            return;
        }

        if (!validateInput()) {
            return;
        }

        if (isDuplicate(selected)) {
    showMessage("This care record already exists.", true);
    return; }

        selected.setPlant(plantBox.getValue());
        selected.setCareType(careTypeBox.getValue());
        selected.setDate(datePicker.getValue());
        selected.setNotes(notesArea.getText().trim());

        refreshTable();
        onClear();
        showMessage("Record updated successfully.", false);
    }

    // Delete a care record
    @FXML
    private void onDelete() {

        CareHistory selected =
            historyTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Please select a record.", true);
            return;
        }

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Record");
        confirmation.setHeaderText(null);
        confirmation.setContentText(
            "Are you sure you want to delete this record?"
        );

        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK) {

            DataStore.careHistory.remove(selected);

            refreshTable();
            onClear();
            showMessage("Record deleted successfully.", false);
        }
    }

    // Clear input fields
    @FXML
    private void onClear() {

        plantBox.setValue(null);
        careTypeBox.setValue(null);
        datePicker.setValue(LocalDate.now());
        notesArea.clear();
        messageLabel.setText("");

        historyTable.getSelectionModel().clearSelection();
    }

    // Validate user input
   
    private boolean validateInput() {

    if (plantBox.getValue() == null) {
        showMessage("Please choose a plant.", true);
        return false;
    }

    if (careTypeBox.getValue() == null) {
        showMessage("Please choose a care type.", true);
        return false;
    }

    if (datePicker.getValue() == null) {
        showMessage("Please choose a date.", true);
        return false;
    }

    if (datePicker.getValue().isAfter(LocalDate.now())) {
        showMessage("Date cannot be in the future.", true);
        return false;
    }

    return true;
}

private boolean isDuplicate(CareHistory excludedRecord) {

    return DataStore.careHistory.stream()
        .anyMatch(record ->
            record != excludedRecord
            && record.getPlant() == plantBox.getValue()
            && record.getCareType().equals(careTypeBox.getValue())
            && record.getDate().equals(datePicker.getValue())
        );
}



    // Display success or error messages
    private void showMessage(String message, boolean error) {

        messageLabel.setText(message);

        if (error) {
            messageLabel.setStyle("-fx-text-fill: red;");
        } else {
            messageLabel.setStyle("-fx-text-fill: green;");
        }
    }
}
