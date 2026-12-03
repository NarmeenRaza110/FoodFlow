const API_BASE = "";

async function apiGet(path) {
    const res = await fetch(`${API_BASE}${path}`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || "Request failed");
    return data;
}

async function apiPostForm(path, paramsObj) {
    const res = await fetch(`${API_BASE}${path}`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams(paramsObj)
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || "Request failed");
    return data;
}

function getCart() {
    return JSON.parse(localStorage.getItem("ff_cart") || "[]");
}

function saveCart(cart) {
    localStorage.setItem("ff_cart", JSON.stringify(cart));
    updateCartBadge();
}

function pushUndoState(prevCart) {
    const stack = JSON.parse(localStorage.getItem("ff_undo_stack") || "[]");
    stack.push(prevCart);
    localStorage.setItem("ff_undo_stack", JSON.stringify(stack));
}

function popUndoState() {
    const stack = JSON.parse(localStorage.getItem("ff_undo_stack") || "[]");
    if (stack.length === 0) return null;
    const prev = stack.pop();
    localStorage.setItem("ff_undo_stack", JSON.stringify(stack));
    return prev;
}

function addToCart(item) {
    const cart = getCart();
    pushUndoState(JSON.parse(JSON.stringify(cart)));
    const existing = cart.find(c => c.id === item.id);
    if (existing) {
        existing.qty += 1;
    } else {
        cart.push({ ...item, qty: 1 });
    }
    saveCart(cart);
}

function getBudget() {
    return parseFloat(localStorage.getItem("ff_budget") || "0") || 0;
}

function setBudget(val) {
    localStorage.setItem("ff_budget", String(val || 0));
}

function updateCartBadge() {
    const count = getCart().reduce((sum, i) => sum + i.qty, 0);
    document.querySelectorAll(".cart-count").forEach(el => {
        el.textContent = count;
    });
}

document.addEventListener("DOMContentLoaded", updateCartBadge);
