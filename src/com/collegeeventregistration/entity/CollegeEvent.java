package com.collegeeventregistration.entity;

import java.time.LocalDate;

import static java.lang.System.out;


 /* Immutable college event record with category and capacity validation support.*/

public class CollegeEvent {
    private static final String[] CATEGORIES =
            {"Technical", "Cultural", "Sports", "Other"};

    private final int id;
    private final String title;
    private final LocalDate date;
    private final String category;
    private final int capacity;

    public CollegeEvent(int id, String title, LocalDate date,
                        String category, int capacity) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.category = category;
        this.capacity = capacity;
    }


    public static String[] getCategories() {
        return CATEGORIES.clone();
    }

    public static boolean isValidCategory(String category) {
        if (category == null) {
            return false;
        }
        for (String allowed : CATEGORIES) {
            if (allowed.equals(category)) {
                return true;
            }
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public int getCapacity() {
        return capacity;
    }

    public void showDetails(int activeCount) {
        out.printf("Event ID: %d | %s | Date: %s | Category: %s"
                        + " | Capacity: %d | Registered: %d | Places left: %d%n",
                id, title, date, category, capacity, activeCount,
                capacity - activeCount);
    }
}
