
const orderIdInput = document.getElementById("adminOrderId");
const statusSelect = document.getElementById("newStatus");
const updateButton = document.getElementById("updateStatusButton");
const message = document.getElementById("adminMessage");

updateButton.addEventListener("click", async () => {
    const id = orderIdInput.value.trim();
    const status = statusSelect.value;

    if (!id) {
        message.textContent = "Please enter an order ID.";
        return;
    }

    updateButton.disabled = true;
    updateButton.textContent = "Updating...";

    try {
        const response = await fetch("/api/order/status", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams({
                id: id,
                status: status
            })
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Could not update status.");
        }

        message.textContent =
            "Order status updated. Refresh its tracking page to see the change.";

    } catch (error) {
        message.textContent = error.message;

    } finally {
        updateButton.disabled = false;
        updateButton.textContent = "Update Status";
    }
});
