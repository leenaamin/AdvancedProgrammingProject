
package com.plantcare.plantcare.controller;

import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.plantcare.plantcare.model.CareHistory;
import com.plantcare.plantcare.service.DataStore;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

public class ReportsController {

    @FXML private Label totalPlantsLabel;
    @FXML private Label totalRecordsLabel;
    @FXML private Label wateringLabel;
    @FXML private Label fertilizingLabel;
    @FXML private Label mostCaredPlantLabel;

    @FXML private PieChart carePieChart;
    @FXML private BarChart<String, Number> plantBarChart;

    @FXML
    public void initialize() {
        generateReports();
    }

    @FXML
    private void onRefresh() {
        generateReports();
    }

    private void generateReports() {

        // Total number of plants
        int totalPlants = DataStore.plants.size();

        // Total number of care records
        int totalRecords = DataStore.careHistory.size();

        // Functional interfaces
        Predicate<CareHistory> isWatering =
            record -> "Watering".equals(record.getCareType());

        Predicate<CareHistory> isFertilizing =
            record -> "Fertilizing".equals(record.getCareType());

        // Count watering activities using Streams
        long wateringCount = DataStore.careHistory.stream()
                .filter(isWatering)
                .count();

        // Count fertilizing activities using Streams
        long fertilizingCount = DataStore.careHistory.stream()
                .filter(isFertilizing)
                .count();

        // Display statistics
        totalPlantsLabel.setText(String.valueOf(totalPlants));
        totalRecordsLabel.setText(String.valueOf(totalRecords));
        wateringLabel.setText(String.valueOf(wateringCount));
        fertilizingLabel.setText(String.valueOf(fertilizingCount));

        // Group care records by plant name
        Map<String, Long> activitiesByPlant =
            DataStore.careHistory.stream()
                .collect(Collectors.groupingBy(
                    CareHistory::getPlantName,
                    Collectors.counting()
                ));

        // Find the most cared-for plant
        String mostCaredPlant = activitiesByPlant.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> entry.getKey() +
                    " (" + entry.getValue() + " activities)")
                .orElse("No records available");

        mostCaredPlantLabel.setText(mostCaredPlant);

        // Update charts
        updatePieChart(wateringCount, fertilizingCount);
        updateBarChart(activitiesByPlant);
    }

    // Display watering and fertilizing statistics
    private void updatePieChart(long watering, long fertilizing) {

        carePieChart.getData().clear();

        if (watering > 0) {
            carePieChart.getData().add(
                new PieChart.Data("Watering", watering)
            );
        }

        if (fertilizing > 0) {
            carePieChart.getData().add(
                new PieChart.Data("Fertilizing", fertilizing)
            );
        }
    }

    // Display the number of activities for each plant
    private void updateBarChart(Map<String, Long> activities) {

        plantBarChart.getData().clear();

        XYChart.Series<String, Number> series =
            new XYChart.Series<>();

        series.setName("Care Activities");

        activities.entrySet().stream()
                .sorted(Map.Entry.<String, Long>
                    comparingByValue().reversed())
                .forEach(entry ->
                    series.getData().add(
                        new XYChart.Data<>(
                            entry.getKey(),
                            entry.getValue()
                        )
                    )
                );

        if (!activities.isEmpty()) {
            plantBarChart.getData().add(series);
        }
    }
}
