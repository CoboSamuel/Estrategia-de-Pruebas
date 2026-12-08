const byId = (id) => document.getElementById(id);

const setResult = (id, value) => {
    byId(id).textContent = typeof value === "string" ? value : JSON.stringify(value, null, 2);
};

const requestJson = async (url, options = {}) => {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    });
    const body = await response.json().catch(() => ({ message: "El servidor no devolvió JSON." }));
    if (!response.ok) {
        throw new Error(body.message || `HTTP ${response.status}`);
    }
    return body;
};

const showError = (id, error) => setResult(id, `ERROR: ${error.message}`);

const nowWithoutSeconds = () => {
    const date = new Date();
    date.setSeconds(0, 0);
    return date.toISOString().slice(0, 16);
};

const startOfYear = () => `${new Date().getFullYear()}-01-01T00:00`;

byId("transaction-date").value = nowWithoutSeconds();
byId("range-from").value = startOfYear();
byId("range-to").value = nowWithoutSeconds();

byId("commission-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        const result = await requestJson("/api/demo/commission", {
            method: "POST",
            body: JSON.stringify({ amount: Number(byId("commission-amount").value) })
        });
        setResult("commission-result", result);
    } catch (error) {
        showError("commission-result", error);
    }
});

byId("transaction-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        const result = await requestJson("/api/demo/transactions", {
            method: "POST",
            body: JSON.stringify({
                reference: byId("transaction-reference").value,
                amount: Number(byId("transaction-amount").value),
                transactionDate: byId("transaction-date").value,
                status: byId("transaction-status").value
            })
        });
        setResult("transaction-result", result);
    } catch (error) {
        showError("transaction-result", error);
    }
});

byId("query-transactions").addEventListener("click", async () => {
    try {
        const from = encodeURIComponent(byId("range-from").value);
        const to = encodeURIComponent(byId("range-to").value);
        const result = await requestJson(`/api/demo/transactions?from=${from}&to=${to}`, { method: "GET" });
        setResult("transaction-result", result);
    } catch (error) {
        showError("transaction-result", error);
    }
});

byId("payment-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        const result = await requestJson("/api/demo/payment", {
            method: "POST",
            body: JSON.stringify({
                transactionId: byId("payment-transaction").value,
                amount: Number(byId("payment-amount").value),
                currency: byId("payment-currency").value,
                outcome: byId("payment-outcome").value
            })
        });
        setResult("payment-result", result);
    } catch (error) {
        showError("payment-result", error);
    }
});

byId("run-smoke").addEventListener("click", async () => {
    const button = byId("run-smoke");
    const container = byId("smoke-result");
    button.disabled = true;
    button.textContent = "Ejecutando...";
    container.className = "smoke-result";
    container.textContent = "Ejecutando checks...";
    try {
        const result = await requestJson("/api/demo/smoke", { method: "POST" });
        container.className = `smoke-result ${result.passed ? "success" : "failure"}`;
        const items = result.checks.map((check) => `<div class="check-item ${check.passed ? "" : "failed"}"><span>${check.name}<br><small>${check.detail}</small></span><strong>${check.passed ? "PASS" : "FAIL"}</strong></div>`).join("");
        container.innerHTML = `<div class="smoke-title"><h2>${result.passed ? "Todos los checks pasaron" : "Hay checks pendientes"}</h2><strong>${result.passedCount}/${result.total}</strong></div><div class="check-list">${items}</div>`;
    } catch (error) {
        container.className = "smoke-result failure";
        container.textContent = `ERROR: ${error.message}`;
    } finally {
        button.disabled = false;
        button.textContent = "Ejecutar prueba automática";
    }
});
