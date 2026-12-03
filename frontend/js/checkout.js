document.addEventListener("DOMContentLoaded", () => {
    const cart = getCart();
    const summaryEl = document.getElementById("summaryItems");
    const totalEl = document.getElementById("summaryTotal");
    const msgEl = document.getElementById("checkoutMsg");

    const total = cart.reduce((s, i) => s + i.price * i.qty, 0);
    summaryEl.innerHTML = cart.length
        ? cart.map(i => `<div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>${i.qty}x ${i.name}</span><span>PKR ${i.price * i.qty}</span></div>`).join("")
        : `<p style="color:var(--muted);">Cart is empty.</p>`;
    totalEl.textContent = `PKR ${total}`;

    document.getElementById("checkoutForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        msgEl.textContent = "";
        if (cart.length === 0) {
            msgEl.textContent = "Your cart is empty.";
            return;
        }
        const ids = [];
        cart.forEach(item => {
            for (let k = 0; k < item.qty; k++) ids.push(item.id);
        });

        try {
            const order = await apiPostForm("/api/order", {
                customer: document.getElementById("custName").value,
                phone: document.getElementById("custPhone").value,
                address: document.getElementById("custAddress").value,
                area: document.getElementById("custArea").value,
                ids: ids.join(","),
                budget: getBudget()
            });
            localStorage.setItem("ff_last_order", order.orderId);
            saveCart([]);
            window.location.href = `tracking.html?id=${encodeURIComponent(order.orderId)}`;
        } catch (err) {
            msgEl.textContent = err.message;
        }
    });
});
