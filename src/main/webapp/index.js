async function loadTags() {
    const response = await fetch("api/tags");
    const tags = await response.json();

    if (!response.ok) {
        document.getElementById("error").textContent = tags.message;
        return;
    }
    const select = document.getElementById("tag");

    for (const tag of tags) {
        const option = document.createElement("option");
        option.value = tag.tag;
        option.textContent = tag.tag + " (" + tag.count + ")";
        select.appendChild(option);
    }
}

async function loadRecipes() {

    const params = new URLSearchParams();

    const keyword = document.getElementById("keyword").value;
    const tag = document.getElementById("tag").value;
    const maxTime = document.getElementById("maxTime").value;
    if (keyword) {
        params.set("q", keyword);
    }
    if (tag) {
        params.set("tag", tag);
    }
    if (maxTime) {
        params.set("maxTime", maxTime);
    }

    const response = await fetch("api/recipes?" + params.toString());
    const recipes = await response.json();
    const container = document.getElementById("recipes");
    container.innerHTML = "";
    document.getElementById("error").textContent = "";
    if (!response.ok) {
        document.getElementById("error").textContent = recipes.message;
        return;
    }
    for (const recipe of recipes) {
        const card = document.createElement("article");
        card.className = "card";
        const title = document.createElement("h2");
        const link = document.createElement("a");
        link.href = "recipe.html?id=" + recipe.id;
        link.textContent = recipe.title;
        title.appendChild(link);
        card.appendChild(title);
        const description = document.createElement("p");
        description.textContent = recipe.description;
        card.appendChild(description);
        const information = document.createElement("p");
        information.textContent = recipe.duration + " min - "
            + recipe.servings + " servings";
        card.appendChild(information);
        const tags = document.createElement("p");
        tags.className = "tags";
        tags.textContent = recipe.tags.join(", ");
        card.appendChild(tags);
        const actions = document.createElement("div");
        for (let i = 1; i <= 5; i++) {
            const star = document.createElement("button");
            star.className = "star";
            star.textContent = i <= recipe.rating ? "★" : "☆";
            star.setAttribute("aria-label", "Rate " + i);
            star.onclick = function () {
                updateRecipe(recipe.id, {rating: i});
            };
            actions.appendChild(star);
        }
        const favorite = document.createElement("button");
        favorite.className = "favorite";
        favorite.textContent = recipe.favorite ? "♥" : "♡";
        favorite.setAttribute("aria-label", "Favorite");
        favorite.onclick = function () {
            updateRecipe(recipe.id, {
                favorite: !recipe.favorite
            });
        };
        actions.appendChild(favorite);
        card.appendChild(actions);
        container.appendChild(card);
    }
    if (recipes.length === 0) {
        container.textContent = "No recipes found.";
    }
}

async function updateRecipe(id, changes) {
    const response = await fetch("api/recipes/" + id, {
        method: "PATCH",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(changes)
    });
    if (response.ok) {
        loadRecipes();
    } else {
        const error = await response.json();
        document.getElementById("error").textContent = error.message;
    }
}
document.getElementById("filters")
    .addEventListener("submit", function (event) {
        event.preventDefault();
        loadRecipes();
    });
loadTags();
loadRecipes();
