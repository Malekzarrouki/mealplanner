package fr.urn.mastersime.mealplanner.rest;

import fr.urn.mastersime.mealplanner.model.Recipe;
import fr.urn.mastersime.mealplanner.model.RecipeRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/tags")
@Produces(MediaType.APPLICATION_JSON)

public class TagResource {

    @Inject
    private RecipeRepository repository;
    @GET
    public Response getTags() {
        return Response.ok(repository.findTags()).build();
    }
    @GET
    @Path("/{tag}/recipes")
    public Response getRecipesByTag(@PathParam("tag") String tag) {
        List<Recipe> recipes = repository.find(null, tag, null);
        if (recipes.isEmpty()) {
            return Response.status(404).entity(Map.of("status", 404, "message", "Tag " + tag + " not found")).build();        }
        return Response.ok(recipes).build();
    }
}
