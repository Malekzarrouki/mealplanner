package fr.urn.mastersime.mealplanner.model;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.HashSet;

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
    public String validate(Recipe recipe) {
    if (recipe == null) {
        return "Recipe is required";
    }
    if (recipe.getTitle() == null || recipe.getTitle().isBlank()) {
        return "Title is required";
    }
    if (recipe.getDuration() <= 0) {
        return "Duration must be positive";
    }
    if (recipe.getServings() <= 0) {
        return "Servings must be positive";
    }
    if (recipe.getRating() < 1 || recipe.getRating() > 5) {
        return "Rating must be between 1 and 5";
    }
    if (recipe.getTags() == null) {
        return "Tags are required";
    }
    if (recipe.getSteps() == null) {
        return "Steps are required";
    }
    if (recipe.getIngredients() == null) {
        return "Ingredients are required";
    }
    for (Ingredient ingredient : recipe.getIngredients()) {
        if (ingredient == null ||
                ingredient.getName() == null ||
                ingredient.getName().isBlank()) {
            return "Ingredient name is required";
        }
        if (ingredient.getQuantity() <= 0) {
            return "Ingredient quantity must be positive";
        }
    }
    return null;
    }
    public List<Map<String, Object>> findTags() {
    Map<String, Integer> counts = new TreeMap<>();
    for (Recipe recipe : recipes) {
        for (String tag : new HashSet<>(recipe.getTags())) {
            if (tag != null && !tag.isBlank()) {
                counts.put(tag, counts.getOrDefault(tag, 0) + 1);
            }
        }
    }
    List<Map<String, Object>> tags = new ArrayList<>();
    for (String tag : counts.keySet()) {
        tags.add(Map.of(
                "tag", tag,
                "count", counts.get(tag)
        ));
    }
    return tags;
    }
}

