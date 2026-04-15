const API_BASE = "/api/earthquakes";

export const defaultFilters = {
    minMagnitude: "2.0",
    after: ""
};

function buildFilterUrl(filters) {
    const hasMagnitude = filters.minMagnitude !== "";
    const hasDate = filters.after !== "";

    if (hasMagnitude && hasDate) {
        return `${API_BASE}/filter?minMagnitude=${encodeURIComponent(filters.minMagnitude)}&after=${encodeURIComponent(new Date(filters.after).toISOString())}`;
    }

    if (hasDate) {
        return `${API_BASE}/filter/time?after=${encodeURIComponent(new Date(filters.after).toISOString())}`;
    }

    if (hasMagnitude) {
        return `${API_BASE}/filter/magnitude?minMagnitude=${encodeURIComponent(filters.minMagnitude)}`;
    }

    return API_BASE;
}

async function requestJson(url, options = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        let errorMessage = "Request failed.";

        try {
            const payload = await response.json();
            errorMessage = payload.message || payload.error || errorMessage;
        } catch {
            errorMessage = `${response.status} ${response.statusText}`;
        }

        throw new Error(errorMessage);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

export async function fetchEarthquakes(filters = defaultFilters) {
    return requestJson(buildFilterUrl(filters));
}

export async function fetchAndSaveEarthquakes() {
    return requestJson(`${API_BASE}/fetch`, { method: "POST" });
}

export async function deleteEarthquake(id) {
    return requestJson(`${API_BASE}/${id}`, { method: "DELETE" });
}
