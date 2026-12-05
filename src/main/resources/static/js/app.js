
"use strict";

// =========================================
// API CONFIGURATION
// =========================================

const API_BASE_URL = "/api";

// =========================================
// INITIALIZATION
// =========================================

document.addEventListener("DOMContentLoaded", () => {

    initializeNavigation();

    document
        .getElementById("refresh-dashboard")
        .addEventListener("click", loadDashboard);

    document
        .getElementById("refresh-customers")
        .addEventListener("click", loadCustomers);

    document
        .getElementById("refresh-accounts")
        .addEventListener("click", loadAccounts);

    loadDashboard();
});

// =========================================
// COMMON API REQUEST FUNCTION
// =========================================

async function apiRequest(endpoint, options = {}) {

    const response = await fetch(
        `${API_BASE_URL}${endpoint}`,
        {
            ...options,
            headers: {
                "Content-Type": "application/json",
                ...options.headers
            }
        }
    );

    const contentType =
        response.headers.get("content-type") || "";

    const data = contentType.includes("application/json")
        ? await response.json()
        : await response.text();

    if (!response.ok) {

        throw new Error(
            data?.message ||
            `Request failed with status ${response.status}`
        );
    }

    return data;
}

// =========================================
// SIDEBAR NAVIGATION
// =========================================

function initializeNavigation() {

    const navigationLinks =
        document.querySelectorAll(".nav-link");

    navigationLinks.forEach(link => {

        link.addEventListener("click", () => {

            const sectionId = link.dataset.section;

            showSection(sectionId, link);
        });
    });
}

function showSection(sectionId, selectedLink) {

    const selectedSection =
        document.getElementById(sectionId);

    if (!selectedSection) {
        return;
    }

    document.querySelectorAll(".page-section")
        .forEach(section => {

            section.classList.remove("active");
            section.hidden = true;
        });

    document.querySelectorAll(".nav-link")
        .forEach(link => {

            link.classList.remove("active");
        });

    selectedSection.hidden = false;
    selectedSection.classList.add("active");

    selectedLink.classList.add("active");

    document.getElementById("page-title").textContent =
        selectedLink.textContent.trim();

    hideNotification();

    window.scrollTo(0, 0);

    switch (sectionId) {

        case "dashboard":
            loadDashboard();
            break;

        case "customers":
            loadCustomers();
            break;

        case "accounts":
            loadAccounts();
            break;
    }
}

// =========================================
// DASHBOARD SUMMARY
// =========================================

async function loadDashboard() {

    const refreshButton =
        document.getElementById("refresh-dashboard");

    if (refreshButton.disabled) {
        return;
    }

    refreshButton.disabled = true;
    refreshButton.textContent = "Loading...";

    try {

        const data = await apiRequest(
            "/dashboard/summary"
        );

        setText(
            "total-customers",
            formatNumber(data.totalCustomers)
        );

        setText(
            "total-accounts",
            formatNumber(data.totalAccounts)
        );

        setText(
            "active-accounts",
            formatNumber(data.activeAccounts)
        );

        setText(
            "total-balance",
            formatCurrency(data.totalBalance)
        );

        setText(
            "total-transactions",
            formatNumber(data.totalTransactions)
        );

        setText(
            "successful-transactions",
            formatNumber(data.successfulTransactions)
        );

        setText(
            "failed-transactions",
            formatNumber(data.failedTransactions)
        );

        setText(
            "success-rate",
            data.successRate == null
                ? "--"
                : `${Number(data.successRate).toFixed(2)}%`
        );

        setText(
            "pending-transactions",
            formatNumber(data.pendingTransactions)
        );

        setText(
            "rejected-transactions",
            formatNumber(data.rejectedTransactions)
        );

        setText(
            "inactive-accounts",
            formatNumber(data.inactiveAccounts)
        );

        setText(
            "blocked-accounts",
            formatNumber(data.blockedAccounts)
        );

        updateSystemStatus(true);

    } catch (error) {

        updateSystemStatus(false);

        showNotification(
            "Unable to load dashboard: " + error.message,
            "error"
        );

        console.error("Dashboard error:", error);

    } finally {

        refreshButton.disabled = false;
        refreshButton.textContent = "Refresh";
    }
}

// =========================================
// CUSTOMER MANAGEMENT
// =========================================

async function loadCustomers() {

    const tableBody =
        document.getElementById("customers-table");

    const refreshButton =
        document.getElementById("refresh-customers");

    if (refreshButton.disabled) {
        return;
    }

    refreshButton.disabled = true;
    refreshButton.textContent = "Loading...";

    showTableMessage(
        tableBody,
        5,
        "Loading customers..."
    );

    try {

        const customers = await apiRequest("/customers");

        if (!Array.isArray(customers)) {

            throw new Error(
                "Invalid customer response received"
            );
        }

        if (customers.length === 0) {

            showTableMessage(
                tableBody,
                5,
                "No customers found."
            );

            return;
        }

        tableBody.replaceChildren();

        customers.forEach(customer => {

            const row = document.createElement("tr");

            appendCell(row, customer.customerId);

            appendCell(row, customer.fullName);

            appendCell(row, customer.email);

            appendCell(row, customer.phone);

            appendCell(
                row,
                formatDateTime(customer.createdAt)
            );

            tableBody.appendChild(row);
        });

    } catch (error) {

        showTableMessage(
            tableBody,
            5,
            "Unable to load customers."
        );

        if (!document.getElementById("customers").hidden) {

            showNotification(
                "Unable to load customers: " + error.message,
                "error"
            );
        }

        console.error("Customer loading error:", error);

    } finally {

        refreshButton.disabled = false;
        refreshButton.textContent = "Refresh";
    }
}

// =========================================
// ACCOUNT MANAGEMENT
// =========================================

async function loadAccounts() {

    const tableBody =
        document.getElementById("accounts-table");

    const refreshButton =
        document.getElementById("refresh-accounts");

    if (refreshButton.disabled) {
        return;
    }

    refreshButton.disabled = true;
    refreshButton.textContent = "Loading...";

    showTableMessage(
        tableBody,
        5,
        "Loading accounts..."
    );

    try {

        const accounts = await apiRequest("/accounts");

        if (!Array.isArray(accounts)) {

            throw new Error(
                "Invalid account response received"
            );
        }

        if (accounts.length === 0) {

            showTableMessage(
                tableBody,
                5,
                "No accounts found."
            );

            return;
        }

        tableBody.replaceChildren();

        accounts.forEach(account => {

            const row = document.createElement("tr");

            appendCell(row, account.accountId);

            appendCell(row, account.accountNumber);

            appendCell(row, account.customerId);

            appendCell(
                row,
                formatCurrency(account.balance),
                "balance-cell"
            );

            const statusCell =
                document.createElement("td");

            statusCell.appendChild(
                createStatusBadge(account.accountStatus)
            );

            row.appendChild(statusCell);

            tableBody.appendChild(row);
        });

    } catch (error) {

        showTableMessage(
            tableBody,
            5,
            "Unable to load accounts."
        );

        if (!document.getElementById("accounts").hidden) {

            showNotification(
                "Unable to load accounts: " + error.message,
                "error"
            );
        }

        console.error("Account loading error:", error);

    } finally {

        refreshButton.disabled = false;
        refreshButton.textContent = "Refresh";
    }
}

// =========================================
// TABLE UTILITY FUNCTIONS
// =========================================

function appendCell(row, value, className = "") {

    const cell = document.createElement("td");

    cell.textContent = value ?? "--";

    if (className) {

        cell.className = className;
    }

    row.appendChild(cell);

    return cell;
}

function showTableMessage(tableBody, columnCount, message) {

    tableBody.replaceChildren();

    const row = document.createElement("tr");

    const cell = document.createElement("td");

    cell.colSpan = columnCount;

    cell.className = "empty-state";

    cell.textContent = message;

    row.appendChild(cell);

    tableBody.appendChild(row);
}

// =========================================
// STATUS BADGE
// =========================================

function createStatusBadge(status) {

    const badge = document.createElement("span");

    const normalizedStatus =
        String(status ?? "UNKNOWN").toUpperCase();

    const allowedStatuses = [
        "ACTIVE",
        "INACTIVE",
        "BLOCKED",
        "SUCCESS",
        "FAILED",
        "PENDING",
        "REJECTED"
    ];

    badge.className = "status-badge";

    if (allowedStatuses.includes(normalizedStatus)) {

        badge.classList.add(
            normalizedStatus.toLowerCase()
        );
    }

    badge.textContent = normalizedStatus;

    return badge;
}

// =========================================
// SYSTEM CONNECTION STATUS
// =========================================

function updateSystemStatus(isOnline) {

    const statusElement =
        document.getElementById("system-status");

    statusElement.classList.remove(
        "online",
        "offline"
    );

    if (isOnline) {

        statusElement.textContent = "System Online";
        statusElement.classList.add("online");

    } else {

        statusElement.textContent = "Connection Error";
        statusElement.classList.add("offline");
    }
}

// =========================================
// NOTIFICATION FUNCTIONS
// =========================================

let notificationTimer;

function showNotification(message, type = "success") {

    const notification =
        document.getElementById("notification");

    clearTimeout(notificationTimer);

    notification.textContent = message;
    notification.className = type;
    notification.hidden = false;

    notificationTimer = setTimeout(() => {

        hideNotification();

    }, 6000);
}

function hideNotification() {

    clearTimeout(notificationTimer);

    document.getElementById("notification").hidden = true;
}

// =========================================
// UTILITY FUNCTIONS
// =========================================

function setText(elementId, value) {

    const element =
        document.getElementById(elementId);

    if (element) {

        element.textContent = value ?? "--";
    }
}

function formatNumber(value) {

    if (value == null) {

        return "--";
    }

    return new Intl.NumberFormat("en-IN")
        .format(value);
}

function formatCurrency(value) {

    if (value == null) {

        return "--";
    }

    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(value);
}

function formatDateTime(value) {

    if (!value) {

        return "--";
    }

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) {

        return String(value);
    }

    return date.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
        hour12: true
    });
}
