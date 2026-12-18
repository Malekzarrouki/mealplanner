const id = new URLSearchParams(window.location.search).get("id");

async function loadRecipe(servings = null) {

    let url = "api/recipes/" + id;
    if (servings !== null) {
        url += "?servings=" + servings;
    }
    const response = await fetch(url);
    const recipe = await response.json();
    if (!response.ok) {
        document.getElementById("error").textContent = recipe.message;
        return;
    }

    document.getElementById("error").textContent = "";
    document.getElementById("title").textContent = recipe.title;
    document.getElementById("description").textContent = recipe.description;
    document.getElementById("duration").textContent = recipe.duration + " min";
    document.getElementById("tags").textContent = recipe.tags.join(", ");
    document.getElementById("rating").textContent = "Rating: " + recipe.rating + "/5";
    document.getElementById("servings").value = recipe.servings;

    const ingredients = document.getElementById("ingredients");
    ingredients.innerHTML = "";

    for (const ingredient of recipe.ingredients) {
        const item = document.createElement("li");
        item.textContent = ingredient.quantity + " "
            + ingredient.unit + " " + ingredient.name;
        ingredients.appendChild(item);
    }
    const steps = document.getElementById("steps");
    steps.innerHTML = "";
    for (const step of recipe.steps) {
        const item = document.createElement("li");
        item.textContent = step;
        steps.appendChild(item);
    }
    document.getElementById("editLink").href = "edit.html?id=" + id;
}

async function deleteRecipe() {
    if (!confirm("Delete this recipe?")) {
        return;
    }
    const response = await fetch("api/recipes/" + id, {
        method: "DELETE"
    });
    if (response.status === 204) {
        window.location.href = "index.html";
    } else {
        const error = await response.json();
        document.getElementById("error").textContent = error.message;
    }
}

document.getElementById("servingsForm")
    .addEventListener("submit", function (event) {
        event.preventDefault();
        const servings = document.getElementById("servings").value;
        loadRecipe(servings);
    });
document.getElementById("deleteButton")
    .addEventListener("click", deleteRecipe);
if (id !== null) {
    loadRecipe();
} else {
    document.getElementById("error").textContent = "Missing recipe id";
}