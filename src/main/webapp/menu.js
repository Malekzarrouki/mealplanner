const days = [ "monday","tuesday","wednesday","thursday","friday","saturday","sunday"];
   
let recipes = [];

async function loadMenu() {
    const recipesResponse = await fetch("api/recipes");
    const menuResponse = await fetch("api/menu");

    if (!recipesResponse.ok || !menuResponse.ok) {
        document.getElementById("error").textContent =
            "Unable to load weekly menu";
        return;
    }
    recipes = await recipesResponse.json();
    const menu = await menuResponse.json();
    document.getElementById("week").textContent =
        "Week: " + menu.week;
    const container = document.getElementById("menuSlots");
    container.innerHTML = "";

    for (const day of days) {
        const row = document.createElement("tr");
        const dayCell = document.createElement("th");
        dayCell.textContent =
            day.charAt(0).toUpperCase() + day.substring(1);
        row.appendChild(dayCell);
        row.appendChild(createSlot(day, "lunch", menu.slots));
        row.appendChild(createSlot(day, "dinner", menu.slots));
        container.appendChild(row);
    }
}

function createSlot(day, meal, slots) {
    const cell = document.createElement("td");
    const slot = slots.find(function (item) {
        return item.day === day && item.meal === meal;
    });

    const select = document.createElement("select");
    const empty = document.createElement("option");
    empty.value = "";
    empty.textContent = "No recipe";
    select.appendChild(empty);

    for (const recipe of recipes) {
        const option = document.createElement("option");
        option.value = recipe.id;
        option.textContent = recipe.title;
        select.appendChild(option);
    }
    const servings = document.createElement("input");
    servings.type = "number";
    servings.min = "1";
    servings.step = "1";
    servings.value = 2;
    servings.setAttribute("aria-label", "Servings");
    if (slot) {
        select.value = slot.recipeId;
        servings.value = slot.servings;
    } else {
        servings.disabled = true;
    }

    select.addEventListener("change", function () {
        if (select.value === "") {
            deleteSlot(day, meal);
        } else {
            const recipe = recipes.find(function (item) {
                return item.id === Number(select.value);
            });
            servings.value = recipe.servings;
            saveSlot(day, meal,
                Number(select.value),
                Number(servings.value));
        }
    });

    servings.addEventListener("change", function () {
        if (select.value !== "") {
            saveSlot(day, meal,
                Number(select.value),
                Number(servings.value));
        }
    });

    const label = document.createElement("span");
    label.textContent = "Servings:";
    cell.appendChild(select);
    cell.appendChild(label);
    cell.appendChild(servings);
    return cell;
}

async function saveSlot(day, meal, recipeId, servings) {

    if (!Number.isInteger(servings) || servings <= 0) {
        document.getElementById("error").textContent =
            "Servings must be a positive integer";
        return;
    }

    const response = await fetch("api/menu/" + day + "/" + meal, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            recipeId: recipeId,
            servings: servings
        })
    });

    if (response.ok) {
        document.getElementById("error").textContent = "";
        await loadMenu();
    } else {
        const error = await response.json();
        document.getElementById("error").textContent =
            error.message;
    }
}

async function deleteSlot(day, meal) {
    const response = await fetch("api/menu/" + day + "/" + meal, {
        method: "DELETE"
    });

    if (response.status === 204) {
        document.getElementById("error").textContent = "";
        await loadMenu();
    } else {
        const error = await response.json();
        document.getElementById("error").textContent =
            error.message;
    }
}

async function clearMenu() {
    if (!confirm("Clear the entire weekly menu?")) {
        return;
    }
    const response = await fetch("api/menu", {
        method: "DELETE"
    });

    if (response.status === 204) {
        document.getElementById("error").textContent = "";
        await loadMenu();
    } else {
        const error = await response.json();
        document.getElementById("error").textContent =
            error.message;
    }
}

document.getElementById("clearMenu")
    .addEventListener("click", clearMenu);
loadMenu();