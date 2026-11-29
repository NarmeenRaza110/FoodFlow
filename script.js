
const budgetInput = document.getElementById("budgetInput");
const findButton = document.getElementById("findButton");
const budgetMessage = document.getElementById("budgetMessage");

if (findButton && budgetInput) {
    findButton.addEventListener("click", () => {
        const budget = Number(budgetInput.value);

        if (!budget || budget < 1) {
            if (budgetMessage) {
                budgetMessage.textContent = "Please enter a valid budget.";
            }
            return;
        }

        localStorage.setItem("foodflowBudget", budget);
        window.location.href = "menu.html";
    });
}
