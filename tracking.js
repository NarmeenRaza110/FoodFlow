
const idInput = document.getElementById("trackingId");
const trackButton = document.getElementById("trackButton");
const message = document.getElementById("trackingMessage");
const resultBox = document.getElementById("trackingResult");

const params = new URLSearchParams(window.location.search);

if (params.get("id")) {
    idInput.value = params.get("id");
} else if (localStorage.getItem("foodflowLastOrderId")) {
    idInput.value = localStorage.getItem("foodflowLastOrderId");
}

async function trackOrder() {
    const id = idInput.value.trim();

    if (!id) {
        message.textContent = "Please enter your order ID.";
        return;
    }

    message.textContent = "Finding your order...";
    resultBox.hidden = true;

    try {
        const response = await fetch(
            `/api/track?id=${encodeURIComponent(id)}`
        );

        const order = await response.json();

        if (!response.ok) {
            throw new Error(order.error || "Order not found.");
        }

        document.getElementById("orderNumber").textContent =
            order.orderId;

        document.getElementById("trackCustomer").textContent =
            order.customer;

        document.getElementById("trackPhone").textContent =
            order.phone || "Not available";

        document.getElementById("trackAddress").textContent =
            order.address;

        document.getElementById("trackArea").textContent =
            order.area;

        document.getElementById("trackTotal").textContent =
            order.total;

        document.getElementById("trackStatus").textContent =
            order.status;

        document.getElementById("trackRider").textContent =
            order.rider || "Not assigned";

        document.getElementById("trackRiderPhone").textContent =
            order.riderPhone || "Not available";

        document.getElementById("routeDetails").textContent =
            Array.isArray(order.route)
                ? order.route.join(" → ")
                : (order.route || "Route unavailable");

        document.getElementById("routeDistance").textContent =
            order.distance ?? "N/A";

        const historyList = document.getElementById("statusHistory");
        historyList.innerHTML = "";

        (order.history || []).forEach(item => {
            const li = document.createElement("li");
            li.textContent = item;
            historyList.appendChild(li);
        });

        message.textContent = "Order found.";
        resultBox.hidden = false;

    } catch (error) {
        message.textContent = error.message;
    }
}

trackButton.addEventListener("click", trackOrder);

idInput.addEventListener("keydown", event => {
    if (event.key === "Enter") {
        trackOrder();
    }
});

if (idInput.value) {
    trackOrder();
}
