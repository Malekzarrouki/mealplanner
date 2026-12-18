package fr.urn.mastersime.mealplanner.rest;


import fr.urn.mastersime.mealplanner.model.MenuRepository;
import fr.urn.mastersime.mealplanner.model.Recipe;
import fr.urn.mastersime.mealplanner.model.RecipeRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import fr.urn.mastersime.mealplanner.model.MealSlot;
import fr.urn.mastersime.mealplanner.model.MenuRepository;


@Path("/recipes")
public class RecipeResource {

    @Inject
    private RecipeRepository repository;
    private MenuRepository menuRepository;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipes(
            @QueryParam("q") String keyword,
            @QueryParam("tag") String tag,
            @QueryParam("maxTime") String maxTime) {
        Integer duration = null;
        if (maxTime != null) {
            try {
                duration = Integer.valueOf(maxTime);
            } catch (NumberFormatException e) {
                return error(400, "Invalid maxTime");
            }
            if (duration <= 0) {
                return error(400, "maxTime must be positive");
            }
        }
        return Response.ok(
                repository.find(keyword, tag, duration)
        ).build();
    }

    @GET
    @Path("/{id}")
    @Produces({
        MediaType.APPLICATION_JSON,
        MediaType.APPLICATION_XML
    })
    public Response getRecipe(
            @PathParam("id") int id,
            @QueryParam("servings") String servings) {
        Recipe recipe = repository.findById(id);
        if (recipe == null) {
            return error(404, "Recipe " + id + " not found");
        }
        if (servings != null) {
            try {
                int number = Integer.parseInt(servings);
                if (number <= 0) {
                    return error(400, "Servings must be positive");
                }
                recipe = repository.findByServings(id, number);
            } catch (NumberFormatException e) {
                return error(400, "Invalid servings");
            }
        }
        return Response.ok(recipe).build();
    }
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRecipe(Recipe recipe, @Context UriInfo uriInfo) {

        String message = repository.validate(recipe);

        if (message != null) {
            return error(400, message);
        }

        repository.add(recipe);

        URI uri = uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(recipe.getId()))
                .build();

        return Response.created(uri).entity(recipe).build();
    }
    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRecipeForm(
            @FormParam("title") String title,
            @FormParam("duration") String duration,
            @FormParam("servings") String servings,
            @FormParam("tags") String tags,
            @Context UriInfo uriInfo) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription("");
        recipe.setRating(3);
        recipe.setFavorite(false);
        try {
            recipe.setDuration(Integer.parseInt(duration));
            recipe.setServings(Integer.parseInt(servings));
        } catch (NumberFormatException e) {
            return error(400, "Invalid duration or servings");
        }
        if (tags != null && !tags.isBlank()) {
            for (String tag : tags.split(",")) {
                if (!tag.isBlank()) {
                    recipe.getTags().add(tag.trim());
                }
            }
        }
        String message = repository.validate(recipe);
        if (message != null) {
            return error(400, message);
        }
        repository.add(recipe);
        URI uri = uriInfo.getBaseUri()
                .resolve("../recipe.html?id=" + recipe.getId());
        return Response.seeOther(uri).build();
    }
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateRecipe(@PathParam("id") int id, Recipe recipe) {
        if (repository.findById(id) == null) {
            return error(404, "Recipe " + id + " not found");
        }
        String message = repository.validate(recipe);
        if (message != null) {
            return error(400, message);
        }
        Recipe updated = repository.update(id, recipe);
        return Response.ok(updated).build();
    }

    @PATCH
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchRecipe(
            @PathParam("id") int id,
            Map<String, Object> changes) {
        if (repository.findById(id) == null) {
            return error(404, "Recipe " + id + " not found");
        }
        if (changes == null || changes.isEmpty()) {
            return error(400, "No changes provided");
        }
        Integer rating = null;
        Boolean favorite = null;
        for (String key : changes.keySet()) {
            if (!key.equals("rating") && !key.equals("favorite")) {
                return error(400, "Invalid field: " + key);
            }
        }
        if (changes.containsKey("rating")) {
            Object value = changes.get("rating");
            if (!(value instanceof Number)) {
                return error(400, "Invalid rating");
            }
            double number = ((Number) value).doubleValue();
            if (number < 1 || number > 5 || number != (int) number) {
                return error(400, "Rating must be between 1 and 5");
            }
            rating = (int) number;
        }
        if (changes.containsKey("favorite")) {
            Object value = changes.get("favorite");
            if (!(value instanceof Boolean)) {
                return error(400, "Invalid favorite value");
            }
            favorite = (Boolean) value;
        }
        Recipe recipe = repository.patch(id, rating, favorite);
        return Response.ok(recipe).build();
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRecipe(@PathParam("id") int id) {
        if (repository.findById(id) == null) {
            return error(404, "Recipe " + id + " not found");
        }
        MealSlot slot = menuRepository.findByRecipe(id);
        if (slot != null) {
            return error(409,
                    "Recipe " + id
                    + " is used in this week's menu ("
                    + slot.getDay() + ", "
                    + slot.getMeal() + ")");
        }
        repository.delete(id);
        return Response.noContent().build();
    }

    private Response error(int status, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "status", status,
                        "message", message
                ))
                .build();
    }
}