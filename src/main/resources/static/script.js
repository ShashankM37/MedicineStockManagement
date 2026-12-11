
const API = "/api/medicines";

let allMedicines = [];

async function apiRequest(url, options = {}) {
    const response = await fetch(url, options);
    const message = await response.text();

    if (!response.ok) {
        throw new Error(message || "Request failed");
    }

    return message;
}

function showMessage(id, text, isError = false) {
    const element = document.getElementById(id);

    element.textContent = text;
    element.className = isError
        ? "message error"
        : "message success";
}

function addCell(row, value) {
    const cell = document.createElement("td");
    cell.textContent = value;
    row.appendChild(cell);
}

function updateDashboard(medicines) {
    const totalStock = medicines.reduce(
        (sum, medicine) => sum + medicine.quantity, 0
    );

    const lowStock = medicines.filter(
        medicine => medicine.quantity > 0 && medicine.quantity < 10
    ).length;

    const inventoryValue = medicines.reduce(
        (sum, medicine) =>
            sum + medicine.quantity * Number(medicine.price), 0
    );

    document.getElementById("totalMedicines").textContent =
        medicines.length;

    document.getElementById("totalStock").textContent =
        totalStock;

    document.getElementById("lowStock").textContent =
        lowStock;

    document.getElementById("inventoryValue").textContent =
        "₹" + inventoryValue.toFixed(2);
}

function getStockStatus(quantity) {
    if (quantity === 0) {
        return {
            text: "Out of Stock",
            className: "stock-out"
        };
    }

    if (quantity < 10) {
        return {
            text: "Low Stock",
            className: "stock-low"
        };
    }

    return {
        text: "In Stock",
        className: "stock-good"
    };
}

function renderMedicines(medicines) {
    const table = document.getElementById("medicineTable");
    table.innerHTML = "";

    if (medicines.length === 0) {
        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = 8;
        cell.className = "empty-row";
        cell.textContent = "No medicines found.";

        row.appendChild(cell);
        table.appendChild(row);
        return;
    }

    medicines.forEach(medicine => {
        const row = document.createElement("tr");

        addCell(row, medicine.medicineId);
        addCell(row, medicine.medicineName);
        addCell(row, medicine.category);
        addCell(row, medicine.quantity);
        addCell(row, Number(medicine.price).toFixed(2));
        addCell(row, medicine.expiryDate);

        const status = getStockStatus(medicine.quantity);

        const statusCell = document.createElement("td");
        const badge = document.createElement("span");

        badge.className = "stock-badge " + status.className;
        badge.textContent = status.text;

        statusCell.appendChild(badge);
        row.appendChild(statusCell);

        const actionCell = document.createElement("td");
        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Delete";
        deleteButton.className = "delete-btn";

        deleteButton.addEventListener("click", () => {
            deleteMedicine(medicine.medicineId);
        });

        actionCell.appendChild(deleteButton);
        row.appendChild(actionCell);

        if (medicine.quantity > 0 && medicine.quantity < 10) {
            row.classList.add("low-stock");
        }

        table.appendChild(row);
    });
}

// Load complete inventory and dashboard information
async function loadMedicines() {
    const message = document.getElementById("message");

    message.textContent = "Loading inventory...";

    try {
        const response = await fetch(API);

        if (!response.ok) {
            throw new Error(await response.text());
        }

        allMedicines = await response.json();

        updateDashboard(allMedicines);
        renderMedicines(allMedicines);

        message.textContent = "Inventory loaded successfully.";

    } catch (error) {
        showMessage("message", "Error: " + error.message, true);
    }
}

// Add medicine
document.getElementById("medicineForm")
    .addEventListener("submit", async event => {

        event.preventDefault();

        const medicine = {
            medicineName: document.getElementById("medicineName").value.trim(),
            category: document.getElementById("category").value.trim(),
            quantity: document.getElementById("quantity").value,
            price: document.getElementById("price").value,
            expiryDate: document.getElementById("expiryDate").value
        };

        try {
            const result = await apiRequest(API, {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: new URLSearchParams(medicine)
            });

            showMessage("formMessage", result);

            event.target.reset();

            await loadMedicines();

        } catch (error) {
            showMessage("formMessage", error.message, true);
        }
    });

// Search medicine by ID or name
async function searchMedicine() {
    const value = document.getElementById("searchInput")
        .value.trim();

    if (!value) {
        showMessage(
            "searchMessage",
            "Enter an ID or medicine name.",
            true
        );
        return;
    }

    try {
        const url = API + "?search=" + encodeURIComponent(value);
        const response = await fetch(url);

        if (!response.ok) {
            throw new Error(await response.text());
        }

        const medicines = await response.json();

        renderMedicines(medicines);

        showMessage(
            "searchMessage",
            medicines.length
                ? medicines.length + " matching medicine(s) found."
                : "No matching medicine found.",
            medicines.length === 0
        );

        document.getElementById("inventory").scrollIntoView({
            behavior: "smooth"
        });

    } catch (error) {
        showMessage("searchMessage", error.message, true);
    }
}

document.getElementById("searchButton")
    .addEventListener("click", searchMedicine);

document.getElementById("searchInput")
    .addEventListener("keydown", event => {
        if (event.key === "Enter") {
            searchMedicine();
        }
    });

// Show all medicines
document.getElementById("showAllButton")
    .addEventListener("click", () => {
        document.getElementById("searchInput").value = "";

        showMessage("searchMessage", "Showing all medicines.");

        renderMedicines(allMedicines);
    });

// Update stock
document.getElementById("updateButton")
    .addEventListener("click", async () => {

        const id = document.getElementById("updateId").value;
        const quantity = document.getElementById("updateQuantity").value;

        if (!id || quantity === "" ||
            Number(id) <= 0 || Number(quantity) < 0 ||
            !Number.isInteger(Number(quantity))) {

            showMessage(
                "updateMessage",
                "Enter a valid medicine ID and whole-number quantity.",
                true
            );
            return;
        }

        try {
            const result = await apiRequest(API + "/" + id, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: new URLSearchParams({ quantity })
            });

            showMessage("updateMessage", result);

            document.getElementById("updateId").value = "";
            document.getElementById("updateQuantity").value = "";

            await loadMedicines();

        } catch (error) {
            showMessage("updateMessage", error.message, true);
        }
    });

// Delete medicine
async function deleteMedicine(id) {
    if (!confirm(
        "Are you sure you want to delete medicine ID " + id + "?"
    )) {
        return;
    }

    try {
        const result = await apiRequest(API + "/" + id, {
            method: "DELETE"
        });

        showMessage("message", result);

        await loadMedicines();

    } catch (error) {
        showMessage("message", error.message, true);
    }
}

// Refresh inventory
document.getElementById("refreshButton")
    .addEventListener("click", loadMedicines);

// Display current date
document.getElementById("currentDate").textContent =
    new Date().toLocaleDateString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric"
    });

// Sidebar active navigation
document.querySelectorAll(".nav-link").forEach(link => {
    link.addEventListener("click", () => {
        document.querySelectorAll(".nav-link")
            .forEach(item => item.classList.remove("active"));

        link.classList.add("active");
    });
});

// Initial load
loadMedicines();
