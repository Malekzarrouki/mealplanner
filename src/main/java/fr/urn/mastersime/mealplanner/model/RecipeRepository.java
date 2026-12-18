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
    public Recipe add(Recipe recipe) {
    recipe.setId(nextId);
    nextId++;
    recipes.add(recipe);
    return recipe;
    }
    public Recipe update(int id, Recipe recipe) {
    Recipe existing = findById(id);
    if (existing == null) {
        return null;
    }
    recipe.setId(id);
    int index = recipes.indexOf(existing);
    recipes.set(index, recipe);

    return recipe;
    }
    public boolean delete(int id) {
    Recipe recipe = findById(id);
    if (recipe == null) {
        return false;
    }
    return recipes.remove(recipe);
    }
    public List<Recipe> find(String keyword, String tag, Integer maxTime) {
    List<Recipe> result = new ArrayList<>();
    for (Recipe recipe : recipes) {
        if (keyword != null &&
                !recipe.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
            continue;
        }
        if (tag != null && !recipe.getTags().contains(tag)) {
            continue;
        }
        if (maxTime != null && recipe.getDuration() > maxTime) {
            continue;
        }
        result.add(recipe);
    }
    return result;
    }
    public Recipe patch(int id, Integer rating, Boolean favorite) {
    Recipe recipe = findById(id);
    if (recipe == null) {
        return null;
    }
    if (rating != null) {
        recipe.setRating(rating);
    }
    if (favorite != null) {
        recipe.setFavorite(favorite);
    }
    return recipe;
    }
    public Recipe findByServings(int id, int servings) {
    Recipe original = findById(id);
    if (original == null) {
        return null;
    }
    Recipe recipe = new Recipe();

    recipe.setId(original.getId());
    recipe.setTitle(original.getTitle());
    recipe.setDescription(original.getDescription());
    recipe.setDuration(original.getDuration());
    recipe.setServings(servings);
    recipe.setTags(new ArrayList<>(original.getTags()));
    recipe.setRating(original.getRating());
    recipe.setFavorite(original.isFavorite());
    recipe.setSteps(new ArrayList<>(original.getSteps()));

    List<Ingredient> ingredients = new ArrayList<>();
    double ratio = (double) servings / original.getServings();
    for (Ingredient ingredient : original.getIngredients()) {
        Ingredient adjusted = new Ingredient(
                ingredient.getName(),
                ingredient.getQuantity() * ratio,
                ingredient.getUnit(),
                ingredient.getCategory()
        );
        ingredients.add(adjusted);
    }
    recipe.setIngredients(ingredients);
    return recipe;
    }
}

