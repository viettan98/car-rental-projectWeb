document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("vehicle-search-form");
    const pickupInput = document.getElementById("pickupDatetime");
    const returnInput = document.getElementById("returnDatetime");
    const warningEl = document.getElementById("client-date-warning");

    if (!form || !pickupInput || !returnInput || !warningEl) {
        return;
    }

    const showWarning = (message) => {
        if (!message) {
            warningEl.textContent = "";
            warningEl.style.display = "none";
            return;
        }
        warningEl.textContent = message;
        warningEl.style.display = "block";
    };

    const validateDates = () => {
        showWarning("");
        if (!pickupInput.value || !returnInput.value) {
            return true;
        }
        const pickup = new Date(pickupInput.value);
        const returnDate = new Date(returnInput.value);
        if (Number.isNaN(pickup.getTime()) || Number.isNaN(returnDate.getTime())) {
            return true;
        }
        if (returnDate <= pickup) {
            showWarning("Return date and time must be after pickup date and time.");
            return false;
        }
        return true;
    };

    pickupInput.addEventListener("change", validateDates);
    returnInput.addEventListener("change", validateDates);

    form.addEventListener("submit", (event) => {
        if (!validateDates()) {
            event.preventDefault();
        }
    });
});