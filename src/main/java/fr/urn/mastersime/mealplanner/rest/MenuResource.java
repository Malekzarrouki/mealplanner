package fr.urn.mastersime.mealplanner.rest;

import fr.urn.mastersime.mealplanner.model.MealSlot;
import fr.urn.mastersime.mealplanner.model.MenuRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/menu")
@Produces(MediaType.APPLICATION_JSON)
public class MenuResource {

    @Inject
    private MenuRepository repository;

    @GET
    public Response getMenu() {
        return Response.ok(repository.getMenu()).build();
    }

    @PUT
    @Path("{day: monday|tuesday|wednesday|thursday|friday|saturday|sunday}/{meal: lunch|dinner}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response saveSlot(
            @PathParam("day") String day,
            @PathParam("meal") String meal,
            MealSlot slot,
            @Context UriInfo uriInfo) {
        String message = repository.validate(slot);
        if (message != null) {
            return error(400, message);
        }
        boolean created = repository.findSlot(day, meal) == null;
        MealSlot saved = repository.saveSlot(
                day,
                meal,
                slot.getRecipeId(),
                slot.getServings());
        if (created) {
            return Response.created(uriInfo.getAbsolutePath())
                    .entity(saved)
                    .build();
        }
        return Response.ok(saved).build();
    }

    @DELETE
    @Path("{day: monday|tuesday|wednesday|thursday|friday|saturday|sunday}/{meal: lunch|dinner}")
    public Response deleteSlot(
            @PathParam("day") String day,
            @PathParam("meal") String meal) {
        if (!repository.deleteSlot(day, meal)) {
            return error(404, "Meal slot not found");
        }
        return Response.noContent().build();
    }

    @DELETE
    public Response clearMenu() {
        repository.clearMenu();
        return Response.noContent().build();
    }

    private Response error(int status, String message) {
        return Response.status(status)
                .entity(Map.of(
                        "status", status,
                        "message", message))
                .build();
    }
}