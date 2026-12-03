document.addEventListener("DOMContentLoaded", async () => {
    const budgetInput = document.getElementById("homeBudgetInput");
    const exploreBtn = document.getElementById("homeExploreBtn");

    const saved = getBudget();
    if (saved > 0) budgetInput.value = saved;

    exploreBtn.addEventListener("click", () => {
        const val = parseFloat(budgetInput.value) || 0;
        setBudget(val);
        window.location.href = val > 0 ? `menu.html?budget=${val}` : "menu.html";
    });

    try {
        const [restaurants, foods] = await Promise.all([
            apiGet("/api/restaurants"),
            apiGet("/api/foods")
        ]);

        const restGrid = document.getElementById("featuredRestaurants");
        restGrid.innerHTML = restaurants.slice(0, 3).map(r => `
            <div class="card">
                <div class="card-img"><img src="${r.imageUrl}" alt="${r.name}"></div>
                <div class="card-body">
                    <div class="card-meta">
                        <span class="badge">★ ${r.rating}</span>
                        <span>${r.area} • ${r.deliveryTime}</span>
                    </div>
                    <div class="card-title">${r.name}</div>
                    <div class="card-desc">${r.menuCount} signature items available</div>
                    <a href="menu.html" class="btn btn-outline btn-sm">Browse Menu</a>
                </div>
            </div>
        `).join("");

        const foodGrid = document.getElementById("recommendedFoods");
        foodGrid.innerHTML = foods.slice(0, 4).map(f => `
            <div class="card">
                <div class="card-img"><img src="${f.imageUrl}" alt="${f.name}"></div>
                <div class="card-body">
                    <div class="card-meta">
                        <span class="badge">${f.category}</span>
                        <span>${f.restaurantName}</span>
                    </div>
                    <div class="card-title">${f.name}</div>
                    <div class="card-footer">
                        <span class="price">PKR ${f.price}</span>
                        <button class="btn btn-primary btn-sm" onclick='addToCart(${JSON.stringify(f)})'>+ Add</button>
                    </div>
                </div>
            </div>
        `).join("");
    } catch (err) {
        console.error(err);
    }
});
