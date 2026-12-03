document.addEventListener("DOMContentLoaded", () => {
    renderCart();
    document.getElementById("undoCartBtn").addEventListener("click", () => {
        const prev = popUndoState();
        if (prev !== null) {
            saveCart(prev);
            renderCart();
        } else {
            alert("Nothing to undo on the Stack.");
        }
    });
});

function renderCart() {
    const cart = getCart();
    const container = document.getElementById("cartItemsContainer");
    const subtotalEl = document.getElementById("cartSubtotal");
    const budgetEl = document.getElementById("cartBudget");
    const statusEl = document.getElementById("budgetStatus");
    const checkoutBtn = document.getElementById("proceedCheckoutBtn");

    if (cart.length === 0) {
        container.innerHTML = `<p style="color:var(--muted);">Your cart is empty. <a href="menu.html" style="color:var(--accent);font-weight:700;">Browse Menu</a></p>`;
        subtotalEl.textContent = "PKR 0";
        checkoutBtn.style.pointerEvents = "none";
        checkoutBtn.style.opacity = "0.5";
        return;
    }

    container.innerHTML = `
        <table>
            <thead>
                <tr><th>Item</th><th>Price</th><th>Quantity</th><th>Total</th><th>Action</th></tr>
            </thead>
            <tbody>
                ${cart.map(item => `
                    <tr>
                        <td><strong>${item.name}</strong><br><small style="color:var(--muted);">${item.restaurantName}</small></td>
                        <td>PKR ${item.price}</td>
                        <td>
                            <button class="btn btn-outline btn-sm" onclick="changeQty(${item.id}, -1)">-</button>
                            <span style="margin:0 8px;">${item.qty}</span>
                            <button class="btn btn-outline btn-sm" onclick="changeQty(${item.id}, 1)">+</button>
                        </td>
                        <td><strong>PKR ${item.price * item.qty}</strong></td>
                        <td><button class="btn btn-outline btn-sm" onclick="removeItem(${item.id})">Remove</button></td>
                    </tr>
                `).join("")}
            </tbody>
        </table>
    `;

    const total = cart.reduce((sum, i) => sum + i.price * i.qty, 0);
    const budget = getBudget();
    subtotalEl.textContent = `PKR ${total}`;
    budgetEl.textContent = budget > 0 ? `PKR ${budget}` : "No limit set";

    if (budget > 0 && total > budget) {
        statusEl.textContent = `Budget exceeded by PKR ${total - budget}! Remove items or increase budget.`;
        statusEl.style.color = "var(--danger)";
        checkoutBtn.style.pointerEvents = "none";
        checkoutBtn.style.opacity = "0.5";
    } else {
        statusEl.textContent = budget > 0 ? `Remaining budget: PKR ${budget - total}` : "Within budget";
        statusEl.style.color = "var(--success)";
        checkoutBtn.style.pointerEvents = "auto";
        checkoutBtn.style.opacity = "1";
    }
}

function changeQty(id, delta) {
    const cart = getCart();
    pushUndoState(JSON.parse(JSON.stringify(cart)));
    const item = cart.find(c => c.id === id);
    if (!item) return;
    item.qty += delta;
    const updated = item.qty <= 0 ? cart.filter(c => c.id !== id) : cart;
    saveCart(updated);
    renderCart();
}

function removeItem(id) {
    const cart = getCart();
    pushUndoState(JSON.parse(JSON.stringify(cart)));
    saveCart(cart.filter(c => c.id !== id));
    renderCart();
}
