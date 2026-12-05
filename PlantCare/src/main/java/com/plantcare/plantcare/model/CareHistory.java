
package com.plantcare.plantcare.model;

import java.time.LocalDate;


public class CareHistory {

    private Plant plant;
    private String careType;
    private LocalDate date;
    private String notes;

    public CareHistory(Plant plant, String careType,
                       LocalDate date, String notes) {
        this.plant = plant;
        this.careType = careType;
        this.date = date;
        this.notes = notes;
    }

    public Plant getPlant() {
        return plant;
    }

    public void setPlant(Plant plant) {
        this.plant = plant;
    }

    public String getPlantName() {
        return plant.getName();
    }

    public String getCareType() {
        return careType;
    }

    public void setCareType(String careType) {
        this.careType = careType;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
