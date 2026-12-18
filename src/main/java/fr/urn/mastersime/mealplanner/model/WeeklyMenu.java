package fr.urn.mastersime.mealplanner.model;

import java.util.ArrayList;
import java.util.List;

public class WeeklyMenu {

    private String week;
    private List<MealSlot> slots = new ArrayList<>();

    public WeeklyMenu() {
    }
    public String getWeek() {
        return week;
    }
    public void setWeek(String week) {
        this.week = week;
    }
    public List<MealSlot> getSlots() {
        return slots;
    }
    public void setSlots(List<MealSlot> slots) {
        this.slots = slots;
    }
}