
const foodGrid = document.getElementById("foodGrid");
const searchInput = document.getElementById("searchInput");
const sortSelect = document.getElementById("sortSelect");
const resultCount = document.getElementById("resultCount");
const budgetInput = document.getElementById("budgetInput");
const findButton = document.getElementById("findButton");
const clearBudget = document.getElementById("clearBudget");
const budgetMessage = document.getElementById("budgetMessage");

let foods = [];

let selectedCategory =
    new URLSearchParams(window.location.search).get("category") || "All";

let activeBudget =
    Number(localStorage.getItem("foodflowBudget")) || 0;

const restaurantNames = {
    101: "Burger Hub",
    102: "Burger Hub",
    103: "Burger Hub",
    104: "Burger Hub",
    201: "Pizza Point",
    202: "Pizza Point",
    203: "Pizza Point",
    204: "Pizza Point",
    301: "Food Corner",
    302: "Food Corner",
    303: "Food Corner",
    304: "Food Corner",
    305: "Daily Bites",
    306: "Daily Bites",
    307: "Daily Bites",
    308: "Daily Bites",
    309: "Daily Bites",
    310: "Daily Bites",
    311: "Daily Bites",
    312: "Daily Bites"
};

const foodImages = {
    101: "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=700",
    102: "https://images.unsplash.com/photo-1550547660-d9450f859349?w=700",
    103: "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=700",
    104: "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=700",

    201: "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=700",
    202: "https://images.unsplash.com/photo-1571407970349-bc81e7e96d47?w=700",
    203: "https://images.unsplash.com/photo-1593560708920-61dd98c46a4e?w=700",
    204: "https://images.unsplash.com/photo-1556008531-57e6eefc7be4?w=700",

    301: "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=700",
    302: "https://images.unsplash.com/photo-1553909489-cd47e0ef937f?w=700",
    303: "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?w=700",
    304: "https://images.unsplash.com/photo-1544145945-f90425340c7e?w=700",

    305: "https://images.unsplash.com/photo-1473093295043-cdd812d0e601?w=700",
    306: "https://images.unsplash.com/photo-1551183053-bf91a1d81141?w=700",
    307: "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=700",
    308: "https://images.unsplash.com/photo-1563379091339-03246963d96c?w=700",
    309: "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?w=700",
    310: "https://images.unsplash.com/photo-1562967914-608f82629710?w=700",
    311: "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=700",
    312: "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=700"
};

const fallbackImage =
    "https://placehold.co/700x450/FFF7EF/393431?text=Food+Image";

function getFoodImage(food) {
    const name = food.name.toLowerCase().trim();

    // Club sandwich
    if (name.includes("club sandwich")) {
        return "https://images.pexels.com/photos/1600711/pexels-photo-1600711.jpeg?auto=compress&cs=tinysrgb&w=700";
    }

    // Chicken biryani
    if (name.includes("chicken biryani")) {
        return "https://images.pexels.com/photos/12737656/pexels-photo-12737656.jpeg?auto=compress&cs=tinysrgb&w=700";
    }

    // Beef biryani
    if (name.includes("beef biryani")) {
        return "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=700";
    }

    // Other biryani
    if (name.includes("biryani")) {
        return "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=700";
    }

    if (name.includes("chocolate") && name.includes("shake")) {
        return "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=700";
    }

    if (name.includes("shake")) {
        return "https://images.unsplash.com/photo-1579954115545-a95591f28bfc?w=700";
    }

    if (name.includes("cold drink") || name.includes("soft drink")) {
    return "https://images.pexels.com/photos/2775860/pexels-photo-2775860.jpeg?auto=compress&cs=tinysrgb&w=700";
}

    if (name.includes("juice")) {
        return "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=700";
    }

    if (name.includes("burger")) {
        return foodImages[food.id] || foodImages[101];
    }

    if (name.includes("pizza")) {
        return foodImages[food.id] || foodImages[201];
    }

    if (name.includes("fries")) {
        return foodImages[104];
    }

    if (name.includes("garlic bread")) {
        return foodImages[204];
    }

    if (name.includes("sandwich")) {
        return foodImages[301];
    }

    if (name.includes("roll")) {
        return foodImages[303];
    }

    if (name.includes("pasta")) {
        return foodImages[305];
    }

    if (name.includes("rice")) {
        return foodImages[307];
    }

    if (name.includes("wrap")) {
        return foodImages[309];
    }

    if (name.includes("chocolate") || name.includes("brownie")) {
        return foodImages[311];
    }

    return foodImages[food.id] || fallbackImage;
}

function getCart() {
    return JSON.parse(localStorage.getItem("foodflowCart") || "[]");
}

function saveCart(cart) {
    localStorage.setItem("foodflowCart", JSON.stringify(cart));
}

function showFoods() {
    let filtered = foods.filter(food => {
        const matchesCategory =
            selectedCategory === "All" ||
            food.category.toLowerCase() === selectedCategory.toLowerCase();

        const matchesSearch =
            food.name.toLowerCase().includes(searchInput.value.toLowerCase());

        const matchesBudget =
            activeBudget === 0 || food.price <= activeBudget;

        return matchesCategory && matchesSearch && matchesBudget;
    });

    if (sortSelect.value === "price-low") {
        filtered.sort((a, b) => a.price - b.price);
    } else if (sortSelect.value === "price-high") {
        filtered.sort((a, b) => b.price - a.price);
    } else if (sortSelect.value === "name") {
        filtered.sort((a, b) => a.name.localeCompare(b.name));
    }

    resultCount.textContent = `${filtered.length} items found`;

    if (filtered.length === 0) {
        foodGrid.innerHTML = `
            <p class="no-food">
                No food items found. Try another search or budget.
            </p>
        `;
        return;
    }

    foodGrid.innerHTML = filtered.map(food => `
        <article class="food-card">
            <img
                class="food-image"
                src="${getFoodImage(food)}"
                alt="${food.name}"
                onerror="this.onerror=null;this.src='${fallbackImage}';"
            >

            <div class="food-card-content">
                <p class="food-restaurant">
                    ${restaurantNames[food.id] || "FoodFlow Restaurant"}
                </p>

                <h3>${food.name}</h3>
                <p class="food-category">${food.category}</p>

                <div class="food-card-bottom">
                    <strong>Rs. ${food.price}</strong>
                    <button class="add-food-btn" data-id="${food.id}">
                        Add to Cart
                    </button>
                </div>
            </div>
        </article>
    `).join("");

    document.querySelectorAll(".add-food-btn").forEach(button => {
        button.addEventListener("click", () => {
            addToCart(Number(button.dataset.id));
        });
    });
}

function addToCart(id) {
    const food = foods.find(item => item.id === id);

    if (!food) return;

    const cart = getCart();
    const existingItem = cart.find(item => item.id === id);

    const currentTotal = cart.reduce(
        (total, item) => total + item.price * item.quantity,
        0
    );

    if (activeBudget > 0 && currentTotal + food.price > activeBudget) {
        alert("Sorry! This item exceeds your remaining budget.");
        return;
    }

    if (existingItem) {
        existingItem.quantity++;
    } else {
        cart.push({
            id: food.id,
            name: food.name,
            price: food.price,
            quantity: 1
        });
    }

    saveCart(cart);
    alert(`${food.name} added to your cart!`);
}

document.querySelectorAll(".filter-btn").forEach(button => {
    if (button.dataset.category === selectedCategory) {
        document.querySelectorAll(".filter-btn").forEach(btn => {
            btn.classList.remove("active");
        });

        button.classList.add("active");
    }

    button.addEventListener("click", () => {
        document.querySelectorAll(".filter-btn").forEach(btn => {
            btn.classList.remove("active");
        });

        button.classList.add("active");
        selectedCategory = button.dataset.category;
        showFoods();
    });
});

searchInput.addEventListener("input", showFoods);
sortSelect.addEventListener("change", showFoods);

findButton.addEventListener("click", () => {
    const value = Number(budgetInput.value);

    if (!value || value < 1) {
        budgetMessage.textContent = "Please enter a valid budget.";
        return;
    }

    activeBudget = value;
    localStorage.setItem("foodflowBudget", value);

    budgetMessage.textContent = `Showing food within Rs. ${value}`;
    showFoods();
});

clearBudget.addEventListener("click", () => {
    activeBudget = 0;
    budgetInput.value = "";

    localStorage.removeItem("foodflowBudget");

    budgetMessage.textContent = "Budget filter cleared.";
    showFoods();
});

async function loadFoods() {
    try {
        const response = await fetch("/api/foods");

        if (!response.ok) {
            throw new Error("Could not load food menu.");
        }

        foods = await response.json();

        if (activeBudget > 0) {
            budgetInput.value = activeBudget;
            budgetMessage.textContent =
                `Showing food within Rs. ${activeBudget}`;
        }

        showFoods();

    } catch (error) {
        foodGrid.innerHTML = `
            <p class="no-food">
                Unable to load the menu. Please refresh the page.
            </p>
        `;

        console.error(error);
    }
}

loadFoods();
