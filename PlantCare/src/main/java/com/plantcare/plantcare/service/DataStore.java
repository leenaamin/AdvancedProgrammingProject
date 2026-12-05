package com.plantcare.plantcare.service;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.plantcare.plantcare.model.CareHistory;
import com.plantcare.plantcare.model.CarePlan;
import com.plantcare.plantcare.model.Plant;
import com.plantcare.plantcare.model.WateringRecord;

/**
 * The data shared by all the windows. The lists are static, so they stay in memory
 * while the program is running, and every window reads and writes the same data.
 */
public class DataStore {

    public static final List<Plant> plants = new ArrayList<>();
    public static final List<CarePlan> carePlans = new ArrayList<>();
    public static final List<WateringRecord> wateringRecords = new ArrayList<>();
    public static final List<CareHistory> careHistory = new ArrayList<>();

    /** Deletes a care plan together with its watering record. */
    public static void deleteCarePlan(CarePlan plan) {
        carePlans.remove(plan);
        wateringRecords.removeIf(record -> record.getCarePlan() == plan);
    }

    /** Deletes a plant together with its care plan (and the watering record of that plan). */
    public static void deletePlant(Plant plant) {
        plants.remove(plant);
        careHistory.removeIf(record -> record.getPlant() == plant);
        carePlans.stream()
                .filter(plan -> plan.getPlant() == plant)
                .findFirst()
                .ifPresent(DataStore::deleteCarePlan);
    }


    public static void save() throws IOException {

    try (PrintWriter out = new PrintWriter("plantcare.txt")) {

        out.println(plants.size());
        for (Plant p : plants) {
            out.println(p.getName() + "|" + p.getType()
                + "|" + p.getLocation());
        }

        out.println(carePlans.size());
        for (CarePlan c : carePlans) {
            out.println(plants.indexOf(c.getPlant())
                + "|" + c.getWateringDays()
                + "|" + c.isNeedsFertilizer()
                + "|" + c.getLightLevel());
        }

        out.println(wateringRecords.size());
        for (WateringRecord w : wateringRecords) {
            out.println(carePlans.indexOf(w.getCarePlan())
                + "|" + w.getLastWatered());
        }

        out.println(careHistory.size());
        for (CareHistory h : careHistory) {
            out.println(plants.indexOf(h.getPlant())
                + "|" + h.getCareType()
                + "|" + h.getDate()
                + "|" + h.getNotes().replace("\n", " ")
                                    .replace("\r", " "));
        }

        if (out.checkError()) {
            throw new IOException("Could not save data.");
        }
    }
}

public static void load() throws IOException {

    File file = new File("plantcare.txt");

    if (!file.exists()) {
        return;
    }

    try (Scanner in = new Scanner(file)) {

        int count = Integer.parseInt(in.nextLine());

        for (int i = 0; i < count; i++) {
            String[] d = in.nextLine().split("\\|", -1);
            plants.add(new Plant(d[0], d[1], d[2]));
        }

        count = Integer.parseInt(in.nextLine());

        for (int i = 0; i < count; i++) {
            String[] d = in.nextLine().split("\\|", -1);
            carePlans.add(new CarePlan(
                plants.get(Integer.parseInt(d[0])),
                Integer.parseInt(d[1]),
                Boolean.parseBoolean(d[2]), d[3]));
        }

        count = Integer.parseInt(in.nextLine());

        for (int i = 0; i < count; i++) {
            String[] d = in.nextLine().split("\\|", -1);
            wateringRecords.add(new WateringRecord(
                carePlans.get(Integer.parseInt(d[0])),
                LocalDate.parse(d[1])));
        }

        count = Integer.parseInt(in.nextLine());

        for (int i = 0; i < count; i++) {
            String[] d = in.nextLine().split("\\|", 4);
            careHistory.add(new CareHistory(
                plants.get(Integer.parseInt(d[0])),
                d[1], LocalDate.parse(d[2]), d[3]));
        }

    } catch (RuntimeException e) {
        throw new IOException("Invalid saved data.", e);
    }
}
}
