package fr.urn.mastersime.mealplanner.rest;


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


@Path("/recipes")
public class RecipeResource {

    @Inject
    private RecipeRepository repository;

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