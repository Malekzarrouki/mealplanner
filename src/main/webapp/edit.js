const id = new URLSearchParams(window.location.search).get("id");

function addIngredient(ingredient = null) {
    const row = document.createElement("div");
    row.className = "ingredient";
    const name = document.createElement("input");
    name.type = "text";
    name.name = "name";
    name.placeholder = "Name";
    name.required = true;
    const quantity = document.createElement("input");
    quantity.type = "number";
    quantity.name = "quantity";
    quantity.placeholder = "Quantity";
    quantity.min = "0";
    quantity.step = "any";
    quantity.required = true;
    const unit = document.createElement("input");
    unit.type = "text";
    unit.name = "unit";
    unit.placeholder = "Unit";
    const category = document.createElement("input");
    category.type = "text";
    category.name = "category";
    category.placeholder = "Category";
    category.required = true;
    if (ingredient !== null) {
        name.value = ingredient.name;
        quantity.value = ingredient.quantity;
        unit.value = ingredient.unit;
        category.value = ingredient.category;
    }

    const remove = document.createElement("button");
    remove.type = "button";
    remove.textContent = "Remove";
    remove.onclick = function () {
        row.remove();
    };
    row.appendChild(name);
    row.appendChild(quantity);
    row.appendChild(unit);
    row.appendChild(category);
    row.appendChild(remove);
    document.getElementById("ingredients").appendChild(row);
}

async function loadRecipe() {
    const response = await fetch("api/recipes/" + id);
    const recipe = await response.json();
    if (!response.ok) {
        document.getElementById("error").textContent = recipe.message;
        return;
    }
    document.getElementById("title").value = recipe.title;
    document.getElementById("description").value = recipe.description;
    document.getElementById("duration").value = recipe.duration;
    document.getElementById("servings").value = recipe.servings;
    document.getElementById("tags").value = recipe.tags.join(", ");
    document.getElementById("rating").value = recipe.rating;
    document.getElementById("favorite").checked = recipe.favorite;
    document.getElementById("steps").value = recipe.steps.join("\n");
    for (const ingredient of recipe.ingredients) {
        addIngredient(ingredient);
    }
    document.getElementById("saveButton").disabled = false;
}
async function saveRecipe(event) {
    event.preventDefault();
    const ingredients = [];
    for (const row of document.querySelectorAll(".ingredient")) {
        ingredients.push({
            name: row.querySelector('[name="name"]').value,
            quantity: Number(row.querySelector('[name="quantity"]').value),
            unit: row.querySelector('[name="unit"]').value,
            category: row.querySelector('[name="category"]').value
        });
    }
    const tags = [];
    for (const tag of document.getElementById("tags").value.split(",")) {
        if (tag.trim() !== "") {
            tags.push(tag.trim());
        }
    }
    const steps = [];
    for (const step of document.getElementById("steps").value.split("\n")) {
        if (step.trim() !== "") {
            steps.push(step.trim());
        }
    }
    const recipe = {
        title: document.getElementById("title").value,
        description: document.getElementById("description").value,
        duration: Number(document.getElementById("duration").value),
        servings: Number(document.getElementById("servings").value),
        tags: tags,
        rating: Number(document.getElementById("rating").value),
        favorite: document.getElementById("favorite").checked,
        ingredients: ingredients,
        steps: steps
    };
    let url = "api/recipes";
    let method = "POST";
    if (id !== null) {
        url += "/" + id;
        method = "PUT";
    }

    const response = await fetch(url, {
        method: method,
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(recipe)
    });
    const result = await response.json();
    if (response.ok) {
        window.location.href = "recipe.html?id=" + result.id;
    } else {
        document.getElementById("error").textContent = result.message;
    }
}

document.getElementById("addIngredient")
    .addEventListener("click", function () {
        addIngredient();
    });
    
document.getElementById("recipeForm")
    .addEventListener("submit", saveRecipe);
if (id !== null) {
    document.getElementById("pageTitle").textContent = "Edit recipe";
    document.getElementById("quickCreation").hidden = true;
    document.getElementById("saveButton").disabled = true;
    loadRecipe();
}