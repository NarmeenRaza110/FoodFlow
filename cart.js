
const cartItems = document.getElementById("cartItems");
const itemCount = document.getElementById("itemCount");
const cartSubtotal = document.getElementById("cartSubtotal");
const cartTotal = document.getElementById("cartTotal");

const customerName = document.getElementById("customerName");
const customerPhone = document.getElementById("customerPhone");
const deliveryAddress = document.getElementById("deliveryAddress");
const deliveryArea = document.getElementById("deliveryArea");

const placeOrderBtn = document.getElementById("placeOrderBtn");
const orderMessage = document.getElementById("orderMessage");
const cartBudgetMessage = document.getElementById("cartBudgetMessage");

let cart = JSON.parse(localStorage.getItem("foodflowCart") || "[]");
const budget = Number(localStorage.getItem("foodflowBudget")) || 0;

function saveCart() {
    localStorage.setItem("foodflowCart", JSON.stringify(cart));
}

function calculateTotal() {
    return cart.reduce((total, item) => total + item.price * item.quantity, 0);
}

function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

function renderCart() {
    cart = cart.filter(item => item.quantity > 0);
    saveCart();

    const total = calculateTotal();

    itemCount.textContent = cart.reduce(
        (sum, item) => sum + item.quantity, 0
    );

    cartSubtotal.textContent = `Rs. ${total}`;
    cartTotal.textContent = `Rs. ${total}`;

    if (budget > 0) {
        cartBudgetMessage.textContent =
            `Your budget: Rs. ${budget} | Remaining: Rs. ${budget - total}`;

        cartBudgetMessage.style.color =
            total > budget ? "#c0392b" : "#39805b";
    } else {
        cartBudgetMessage.textContent = "No budget limit selected.";
    }

    if (cart.length === 0) {
        cartItems.innerHTML = `
            <div class="empty-cart">
                <h3>Your cart is empty</h3>
                <p>Discover something delicious from our menu.</p>
                <a href="menu.html">Explore Menu</a>
            </div>
        `;

        placeOrderBtn.disabled = true;
        return;
    }

    placeOrderBtn.disabled = false;

    cartItems.innerHTML = cart.map(item => `
        <article class="cart-item">
            <div class="cart-item-info">
                <h3>${escapeHTML(item.name)}</h3>
                <p>Rs. ${item.price} each</p>
            </div>

            <div class="quantity-controls">
                <button data-action="decrease" data-id="${item.id}">−</button>
                <strong>${item.quantity}</strong>
                <button data-action="increase" data-id="${item.id}">+</button>
            </div>

            <strong class="cart-item-price">
                Rs. ${item.price * item.quantity}
            </strong>

            <button class="remove-item"
                data-action="remove" data-id="${item.id}">
                Remove
            </button>
        </article>
    `).join("");
}

cartItems.addEventListener("click", event => {
    const button = event.target.closest("button[data-action]");

    if (!button) return;

    const id = Number(button.dataset.id);
    const action = button.dataset.action;

    const item = cart.find(food => food.id === id);

    if (!item) return;

    if (action === "increase") {
        if (budget > 0 && calculateTotal() + item.price > budget) {
            alert("This would exceed your budget.");
            return;
        }

        item.quantity++;
    }

    if (action === "decrease") {
        item.quantity--;

        if (item.quantity <= 0) {
            cart = cart.filter(food => food.id !== id);
        }
    }

    if (action === "remove") {
        cart = cart.filter(food => food.id !== id);
    }

    saveCart();
    renderCart();
});

placeOrderBtn.addEventListener("click", async () => {
    const name = customerName.value.trim();
    const phone = customerPhone.value.trim();
    const address = deliveryAddress.value.trim();
    const area = deliveryArea.value;
    const total = calculateTotal();

    orderMessage.textContent = "";

    if (!name || !phone || !address) {
        orderMessage.textContent =
            "Please complete all delivery details.";
        return;
    }

    if (!/^[0-9+\-\s]{10,15}$/.test(phone)) {
        orderMessage.textContent =
            "Please enter a valid phone number.";
        return;
    }

    if (cart.length === 0) {
        orderMessage.textContent = "Your cart is empty.";
        return;
    }

    if (budget > 0 && total > budget) {
        orderMessage.textContent =
            "Your cart exceeds your selected budget.";
        return;
    }

    const orderIds = [];

    cart.forEach(item => {
        for (let i = 0; i < item.quantity; i++) {
            orderIds.push(item.id);
        }
    });

    placeOrderBtn.disabled = true;
    placeOrderBtn.textContent = "Placing Order...";

    try {
        const response = await fetch("/api/order", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams({
                customer: name,
                phone: phone,
                address: address,
                area: area,
                ids: orderIds.join(","),
                budget: String(budget)
            })
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Order could not be placed.");
        }

        localStorage.removeItem("foodflowCart");
        localStorage.removeItem("foodflowBudget");

        localStorage.setItem("foodflowLastOrderId", result.orderId);

        window.location.href =
            `tracking.html?id=${result.orderId}`;

    } catch (error) {
        orderMessage.textContent =
            error.message || "Could not connect to the server.";

        placeOrderBtn.disabled = false;
        placeOrderBtn.textContent = "Place Order";
    }
});

renderCart();
