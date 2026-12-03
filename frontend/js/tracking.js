document.addEventListener("DOMContentLoaded", () => {
    const input = document.getElementById("trackIdInput");
    const params = new URLSearchParams(window.location.search);
    input.value = params.get("id") || localStorage.getItem("ff_last_order") || "FF-101";

    document.getElementById("trackBtn").addEventListener("click", loadOrder);
    if (input.value) loadOrder();

    setInterval(() => {
        if (!document.getElementById("trackResult").hidden && input.value.trim()) {
            loadOrder();
        }
    }, 5000);
});

async function loadOrder() {
    const id = document.getElementById("trackIdInput").value.trim();
    const msg = document.getElementById("trackMsg");
    const box = document.getElementById("trackResult");
    if (!id) return;

    try {
        const o = await apiGet(`/api/track?id=${encodeURIComponent(id)}`);
        document.getElementById("resOrderId").textContent = o.orderId;
        document.getElementById("resStatus").textContent = o.status;
        document.getElementById("resCustomer").textContent = o.customer;
        document.getElementById("resPhone").textContent = o.phone;
        document.getElementById("resAddress").textContent = o.address;
        document.getElementById("resArea").textContent = o.area;
        document.getElementById("resTotal").textContent = o.total;
        document.getElementById("resRider").textContent = o.rider;
        document.getElementById("resRiderPhone").textContent = o.riderPhone;
        document.getElementById("resRoute").textContent = (o.route || []).join(" → ");
        document.getElementById("resDistance").textContent = o.distance;
        document.getElementById("resHistory").innerHTML = (o.history || []).map(h => `<li>${h}</li>`).join("");
        msg.textContent = "";
        box.hidden = false;
    } catch (err) {
        box.hidden = true;
        msg.textContent = err.message;
    }
}
