import { useEffect, useState } from "react";
import {
    defaultFilters,
    deleteEarthquake,
    fetchAndSaveEarthquakes,
    fetchEarthquakes
} from "./api/earthquakes";
import EarthquakeTable from "./components/EarthquakeTable";
import SeismicMap from "./components/SeismicMap";
import StatsPanel from "./components/StatsPanel";

function sortByTime(data) {
    return [...data].sort((a, b) => new Date(b.occurredAt) - new Date(a.occurredAt));
}

export default function App() {
    const [earthquakes, setEarthquakes] = useState([]);
    const [filters, setFilters] = useState(defaultFilters);
    const [loading, setLoading] = useState(true);
    const [actionLoading, setActionLoading] = useState(false);
    const [deletingId, setDeletingId] = useState("");
    const [error, setError] = useState("");
    const [status, setStatus] = useState("Loading saved earthquakes from the database...");

    async function loadEarthquakes(currentFilters = filters) {
        setLoading(true);
        setError("");

        try {
            const data = await fetchEarthquakes(currentFilters);
            const sorted = sortByTime(data);
            setEarthquakes(sorted);
            setStatus(`Loaded ${sorted.length} earthquake records.`);
        } catch (requestError) {
            setError(requestError.message);
            setStatus("Failed to load data.");
        } finally {
            setLoading(false);
        }
    }

    useEffect(() => {
        loadEarthquakes(defaultFilters);
    }, []);

    async function handleFetchAndSave() {
        setActionLoading(true);
        setError("");
        setStatus("Fetching fresh earthquake feed from USGS and saving it locally...");

        try {
            const data = await fetchAndSaveEarthquakes();
            const sorted = sortByTime(data);
            setEarthquakes(sorted);
            setStatus(`Fetch complete. Saved ${sorted.length} earthquakes to the database.`);
        } catch (requestError) {
            setError(requestError.message);
            setStatus("Fetch operation failed.");
        } finally {
            setActionLoading(false);
        }
    }

    async function handleApplyFilters(event) {
        event.preventDefault();
        await loadEarthquakes(filters);
    }

    async function handleResetFilters() {
        setFilters(defaultFilters);
        await loadEarthquakes(defaultFilters);
    }

    async function handleDelete(id) {
        setDeletingId(id);
        setError("");

        try {
            await deleteEarthquake(id);
            setEarthquakes((current) => current.filter((item) => item.id !== id));
            setStatus("Earthquake record deleted successfully.");
        } catch (requestError) {
            setError(requestError.message);
            setStatus("Delete operation failed.");
        } finally {
            setDeletingId("");
        }
    }

    return (
        <main className="app">
            <section className="hero">
                <div className="hero-copy">
                    <p className="eyebrow">Codeit Solution Assignment</p>
                    <h1>Earthquake monitoring dashboard</h1>
                    <div className="hero-actions">
                        <button
                            className="primary-button"
                            onClick={handleFetchAndSave}
                            disabled={actionLoading}
                        >
                            {actionLoading ? "Syncing..." : "Fetch & Save Latest Feed"}
                        </button>
                        <button
                            className="secondary-button"
                            onClick={() => loadEarthquakes(filters)}
                            disabled={loading}
                        >
                            Refresh visible data
                        </button>
                    </div>
                </div>

                <aside className="hero-highlight">
                    <span className="highlight-label">Active API</span>
                    <strong>/api/earthquakes</strong>
                </aside>
            </section>

            <StatsPanel earthquakes={earthquakes} />

            <section className="workspace-grid">
                <section className="panel">
                    <div className="panel-heading">
                        <div>
                            <p className="eyebrow">Controls</p>
                            <h2>Filter the seismic feed</h2>
                        </div>
                    </div>

                    <form className="filter-form" onSubmit={handleApplyFilters}>
                        <label className="field">
                            <span>Minimum magnitude</span>
                            <input
                                type="number"
                                min="0"
                                step="0.1"
                                value={filters.minMagnitude}
                                onChange={(event) =>
                                    setFilters((current) => ({
                                        ...current,
                                        minMagnitude: event.target.value
                                    }))
                                }
                            />
                        </label>

                        <label className="field">
                            <span>Occurred after</span>
                            <input
                                type="datetime-local"
                                value={filters.after}
                                onChange={(event) =>
                                    setFilters((current) => ({
                                        ...current,
                                        after: event.target.value
                                    }))
                                }
                            />
                        </label>

                        <div className="form-actions">
                            <button className="primary-button" type="submit" disabled={loading}>
                                Apply filters
                            </button>
                            <button className="secondary-button" type="button" onClick={handleResetFilters}>
                                Reset
                            </button>
                        </div>
                    </form>

                    <div className="status-box">
                        <span className="status-label">System status</span>
                        <p>{status}</p>
                        {error ? <p className="error-text">{error}</p> : null}
                    </div>
                </section>

                <SeismicMap earthquakes={earthquakes} />
            </section>

            {loading ? (
                <section className="panel">
                    <div className="empty-state">
                        <h3>Loading earthquake records</h3>
                        <p>Please wait while the dashboard syncs with the backend.</p>
                    </div>
                </section>
            ) : (
                <EarthquakeTable
                    earthquakes={earthquakes}
                    onDelete={handleDelete}
                    deletingId={deletingId}
                />
            )}
        </main>
    );
}
