package fr.urn.mastersime.mealplanner.model;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class RecipeRepository {

    private final List<Recipe> recipes = new ArrayList<>();
    private int nextId = 1;
    @PostConstruct
    public void init() {
        try (InputStream input = getClass().getResourceAsStream("/recipes.json");
             Jsonb jsonb = JsonbBuilder.create()) {
            if (input == null) {
                throw new IllegalStateException("recipes.json not found");
            }
            Recipe[] data = jsonb.fromJson(input, Recipe[].class);
            for (Recipe recipe : data) {
                recipes.add(recipe);
                if (recipe.getId() >= nextId) {
                    nextId = recipe.getId() + 1;
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load recipes", e);
        }
    }
    public List<Recipe> findAll() {
        return new ArrayList<>(recipes);
    }
    public Recipe findById(int id) {
        for (Recipe recipe : recipes) {
            if (recipe.getId() == id) {
                return recipe;
            }
        }
        return null;
    }
}
