let allFoods = [];

document.addEventListener("DOMContentLoaded", async () => {
    const params = new URLSearchParams(window.location.search);
    const budgetInput = document.getElementById("budgetFilter");
    const urlBudget = parseFloat(params.get("budget")) || getBudget();
    if (urlBudget > 0) budgetInput.value = urlBudget;

    await loadFoods();

    document.getElementById("applyFiltersBtn").addEventListener("click", renderMenu);
    document.getElementById("searchInput").addEventListener("input", renderMenu);
    document.getElementById("categoryFilter").addEventListener("change", renderMenu);
    document.getElementById("sortSelect").addEventListener("change", renderMenu);
});

async function loadFoods() {
    allFoods = await apiGet("/api/foods");
    const categories = [...new Set(allFoods.map(f => f.category))];
    const catSelect = document.getElementById("categoryFilter");
    categories.forEach(c => {
        const opt = document.createElement("option");
        opt.value = c;
        opt.textContent = c;
        catSelect.appendChild(opt);
    });
    renderMenu();
}

function renderMenu() {
    const q = document.getElementById("searchInput").value.trim().toLowerCase();
    const cat = document.getElementById("categoryFilter").value;
    const budget = parseFloat(document.getElementById("budgetFilter").value) || 0;
    const sort = document.getElementById("sortSelect").value;

    setBudget(budget);

    let filtered = allFoods.filter(f => {
        if (q && !f.name.toLowerCase().includes(q) && !f.restaurantName.toLowerCase().includes(q)) return false;
        if (cat && f.category !== cat) return false;
        if (budget > 0 && f.price > budget) return false;
        return true;
    });

    if (sort === "price-asc") filtered.sort((a, b) => a.price - b.price);
    else if (sort === "price-desc") filtered.sort((a, b) => b.price - a.price);
    else if (sort === "name-asc") filtered.sort((a, b) => a.name.localeCompare(b.name));

    const grid = document.getElementById("menuGrid");
    if (filtered.length === 0) {
        grid.innerHTML = `<div class="panel" style="grid-column: 1/-1;">No food items match your current filters.</div>`;
        return;
    }

    grid.innerHTML = filtered.map(f => `
        <div class="card">
            <div class="card-img"><img src="${f.imageUrl}" alt="${f.name}"></div>
            <div class="card-body">
                <div class="card-meta">
                    <span class="badge">${f.category}</span>
                    <span>${f.restaurantName}</span>
                </div>
                <div class="card-title">${f.name}</div>
                <div class="card-desc">${f.description}</div>
                <div class="card-footer">
                    <span class="price">PKR ${f.price}</span>
                    <button class="btn btn-primary btn-sm" onclick='handleAdd(${JSON.stringify(f)})'>+ Add to Cart</button>
                </div>
            </div>
        </div>
    `).join("");
}

function handleAdd(item) {
    addToCart(item);
}
