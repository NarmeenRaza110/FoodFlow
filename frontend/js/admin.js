document.addEventListener("DOMContentLoaded", () => {
    refreshAdmin();

    document.getElementById("processQueueBtn").addEventListener("click", async () => {
        try {
            const order = await apiPostForm("/api/order/process", {});
            alert(`Processed ${order.orderId} -> Confirmed & assigned to ${order.rider}`);
            refreshAdmin();
        } catch (err) {
            alert(err.message);
        }
    });

    document.getElementById("addFoodForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            const item = await apiPostForm("/api/admin/food", {
                restaurantId: document.getElementById("foodRestId").value,
                name: document.getElementById("foodName").value,
                category: document.getElementById("foodCat").value,
                price: document.getElementById("foodPrice").value,
                description: document.getElementById("foodDesc").value
            });
            document.getElementById("adminFoodMsg").textContent = `Added "${item.name}" (PKR ${item.price})`;
            e.target.reset();
        } catch (err) {
            alert(err.message);
        }
    });
});

async function refreshAdmin() {
    const [orders, riders] = await Promise.all([
        apiGet("/api/orders"),
        apiGet("/api/riders")
    ]);

    document.getElementById("statTotal").textContent = orders.length;
    document.getElementById("statPending").textContent = orders.filter(o => o.status === "Placed").length;
    document.getElementById("statPreparing").textContent = orders.filter(o => o.status === "Preparing").length;
    document.getElementById("statDelivered").textContent = orders.filter(o => o.status === "Delivered").length;

    document.getElementById("ordersTableBody").innerHTML = orders.map(o => `
        <tr>
            <td><strong>${o.orderId}</strong></td>
            <td>${o.customer}</td>
            <td>${o.area}<br><small style="color:var(--muted);">${(o.route || []).join(" → ")} (${o.distance} km)</small></td>
            <td>PKR ${o.total}</td>
            <td>${o.rider}</td>
            <td><span class="badge">${o.status}</span></td>
            <td>
                <select class="input" onchange="changeStatus('${o.orderId}', this.value)">
                    ${["Placed", "Confirmed", "Preparing", "Out for Delivery", "Delivered"].map(s =>
                        `<option value="${s}" ${o.status === s ? "selected" : ""}>${s}</option>`
                    ).join("")}
                </select>
            </td>
        </tr>
    `).join("");

    document.getElementById("ridersTableBody").innerHTML = riders.map(r => `
        <tr>
            <td>${r.name}</td>
            <td>${r.vehicle}</td>
            <td>${r.currentArea}</td>
            <td><span class="badge">${r.available ? "Available" : "Busy"}</span></td>
        </tr>
    `).join("");
}

async function changeStatus(orderId, status) {
    await apiPostForm("/api/order/status", { id: orderId, status });
    refreshAdmin();
}
