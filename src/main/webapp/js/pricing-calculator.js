document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("booking-form");
    const pickupInput = document.getElementById("pickupDatetime");
    const returnInput = document.getElementById("returnDatetime");
    const errorEl = document.getElementById("pricing-live-error");
    const daysEl = document.getElementById("summary-days");
    const baseEl = document.getElementById("summary-base");
    const addonsEl = document.getElementById("summary-addons");
    const totalEl = document.getElementById("summary-total");
    const depositEl = document.getElementById("summary-deposit");

    if (!form || !pickupInput || !returnInput) {
        return;
    }

    const carId = form.dataset.carId;
    const checkboxes = Array.from(document.querySelectorAll(".addon-checkbox"));

    const setError = (message) => {
        if (!errorEl) {
            return;
        }
        if (!message) {
            errorEl.textContent = "";
            errorEl.style.display = "none";
            return;
        }
        errorEl.textContent = message;
        errorEl.style.display = "block";
    };

    const refreshPricing = async () => {
        setError("");
        if (!carId || !pickupInput.value || !returnInput.value) {
            return;
        }

        const params = new URLSearchParams();
        params.set("pickupDatetime", pickupInput.value);
        params.set("returnDatetime", returnInput.value);

        checkboxes.forEach((cb) => {
            if (cb.checked) {
                params.append("addons", cb.value);
            }
        });

        try {
            const response = await fetch(`/vehicles/${encodeURIComponent(carId)}/pricing-preview?${params.toString()}`);
            const data = await response.json();
            if (!response.ok) {
                setError(data.error || "Unable to calculate rental cost.");
                return;
            }

            if (daysEl) daysEl.textContent = String(data.rentalDays);
            if (baseEl) baseEl.textContent = Number(data.baseRentalCost).toFixed(2);
            if (addonsEl) addonsEl.textContent = Number(data.addonsCost).toFixed(2);
            if (totalEl) totalEl.textContent = Number(data.totalRentalCost).toFixed(2);
            if (depositEl) depositEl.textContent = Number(data.depositAmount).toFixed(2);
        } catch (err) {
            setError("Failed to refresh pricing preview.");
        }
    };

    pickupInput.addEventListener("change", refreshPricing);
    returnInput.addEventListener("change", refreshPricing);
    checkboxes.forEach((cb) => cb.addEventListener("change", refreshPricing));
});