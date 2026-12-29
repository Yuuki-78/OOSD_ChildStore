const paymentType = document.getElementById("paymentType");
const cashPanel = document.getElementById("cash-panel");

function updateCashPanel() {
    if (cashPanel) {
        cashPanel.hidden = paymentType?.value !== "CASH";
    }
}

paymentType?.addEventListener("change", updateCashPanel);
updateCashPanel();
