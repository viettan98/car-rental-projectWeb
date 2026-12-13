document.addEventListener("DOMContentLoaded", () => {
    const originInput = document.getElementById("originInput");
    const destinationInput = document.getElementById("destinationInput");
    const checkBtn = document.getElementById("checkQuoteBtn");
    const errorBox = document.getElementById("quoteErrorMsg");
    const resultBox = document.getElementById("quoteResultBox");
    const routeText = document.getElementById("quoteRouteText");
    const priceText = document.getElementById("quotePriceText");

    if (!originInput || !destinationInput || !checkBtn) {
        return;
    }

    let selectedType = "4-SEATER";
    let selectedTrip = "ONE_WAY";

    const suggestionChips = Array.from(document.querySelectorAll(".suggestion-chip"));
    suggestionChips.forEach((chip) => {
        chip.addEventListener("click", () => {
            if (chip.dataset.target === "origin") {
                originInput.value = chip.dataset.value || "";
            }
        });
    });

    const passengerPills = Array.from(document.querySelectorAll(".passenger-pill"));
    const typeCards = Array.from(document.querySelectorAll(".type-option-card"));

    const selectVehicleType = (typeCode) => {
        selectedType = typeCode;
        typeCards.forEach((card) => {
            card.classList.toggle("selected", card.dataset.type === typeCode);
        });
    };

    passengerPills.forEach((pill) => {
        pill.addEventListener("click", () => {
            passengerPills.forEach((p) => p.classList.remove("active"));
            pill.classList.add("active");
            const group = pill.dataset.seats;
            if (group === "1-3" || group === "4-6") {
                selectVehicleType("4-SEATER");
            } else if (group === "7-15") {
                selectVehicleType("16-SEATER");
            } else if (group === "16-28") {
                selectVehicleType("29-SEATER");
            } else {
                selectVehicleType("45-SEATER");
            }
        });
    });

    typeCards.forEach((card) => {
        card.addEventListener("click", () => {
            selectVehicleType(card.dataset.type || "4-SEATER");
        });
    });

    const tripButtons = Array.from(document.querySelectorAll(".trip-mode-btn"));
    tripButtons.forEach((btn) => {
        btn.addEventListener("click", () => {
            tripButtons.forEach((b) => b.classList.remove("active"));
            btn.classList.add("active");
            selectedTrip = btn.dataset.trip || "ONE_WAY";
        });
    });

    checkBtn.addEventListener("click", async () => {
        const origin = originInput.value.trim();
        const destination = destinationInput.value.trim();

        if (errorBox) {
            errorBox.style.display = "none";
            errorBox.textContent = "";
        }
        if (resultBox) {
            resultBox.style.display = "none";
        }

        if (!origin || !destination) {
            if (errorBox) {
                errorBox.textContent = "Vui lòng nhập điểm đi và điểm đến.";
                errorBox.style.display = "block";
            }
            return;
        }

        try {
            const params = new URLSearchParams({
                origin,
                destination,
                vehicleType: selectedType,
                tripType: selectedTrip
            });
            const response = await fetch(`/quote/calculate?${params.toString()}`);
            const data = await response.json();

            if (!response.ok) {
                if (errorBox) {
                    errorBox.textContent = data.error || "Không thể tính báo giá.";
                    errorBox.style.display = "block";
                }
                return;
            }

            if (routeText) {
                routeText.textContent = `${data.origin} -> ${data.destination} (${data.tripType}, ước tính ~${data.estimatedKm} km)`;
            }
            if (priceText) {
                const formatted = Number(data.estimatedPriceVnd).toLocaleString("vi-VN");
                priceText.textContent = `${formatted}đ`;
            }
            if (resultBox) {
                resultBox.style.display = "block";
            }
        } catch (err) {
            if (errorBox) {
                errorBox.textContent = "Lỗi kết nối khi tính báo giá.";
                errorBox.style.display = "block";
            }
        }
    });
});