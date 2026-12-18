package fr.urn.mastersime.mealplanner.model;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDate;
import java.time.temporal.IsoFields;

@ApplicationScoped
public class MenuRepository {

    @Inject
    private RecipeRepository recipeRepository;

    private final WeeklyMenu menu = new WeeklyMenu();

    public static String currentWeek() {
        LocalDate today = LocalDate.now();
        return String.format("%d-W%02d",
                today.get(IsoFields.WEEK_BASED_YEAR),
                today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
    }

    public WeeklyMenu getMenu() {
        String week = currentWeek();
        if (!week.equals(menu.getWeek())) {
            menu.setWeek(week);
            menu.getSlots().clear();
        }
        return menu;
    }

    public MealSlot findSlot(String day, String meal) {
        for (MealSlot slot : getMenu().getSlots()) {
            if (slot.getDay().equals(day)
                    && slot.getMeal().equals(meal)) {
                return slot;
            }
        }
        return null;
    }

    public MealSlot saveSlot(String day, String meal,
                             int recipeId, int servings) {
        MealSlot slot = findSlot(day, meal);
        if (slot == null) {
            slot = new MealSlot(day, meal, recipeId, servings);
            getMenu().getSlots().add(slot);
        } else {
            slot.setRecipeId(recipeId);
            slot.setServings(servings);
        }
        return slot;
    }

    public boolean deleteSlot(String day, String meal) {
        MealSlot slot = findSlot(day, meal);
        if (slot == null) {
            return false;
        }
        return getMenu().getSlots().remove(slot);
    }
    public void clearMenu() {
        getMenu().getSlots().clear();
    }

    public MealSlot findByRecipe(int recipeId) {
        for (MealSlot slot : getMenu().getSlots()) {
            if (slot.getRecipeId() == recipeId) {
                return slot;
            }
        }
        return null;
    }

    public String validate(MealSlot slot) {
        if (slot == null) {
            return "Missing meal slot";
        }
        if (recipeRepository.findById(slot.getRecipeId()) == null) {
            return "Recipe " + slot.getRecipeId() + " not found";
        }
        if (slot.getServings() <= 0) {
            return "Servings must be positive";
        }
        return null;
    }
}