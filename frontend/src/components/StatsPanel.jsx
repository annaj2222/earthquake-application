import { useMemo } from "react";
import { formatDate, formatMagnitude } from "../utils/formatters";

export default function StatsPanel({ earthquakes }) {
    const stats = useMemo(() => {
        if (earthquakes.length === 0) {
            return {
                total: 0,
                strongest: "-",
                average: "-",
                lastEvent: "-"
            };
        }

        const strongest = earthquakes.reduce((max, item) => {
            return item.magnitude > max.magnitude ? item : max;
        }, earthquakes[0]);

        const average =
            earthquakes.reduce((sum, item) => sum + (item.magnitude || 0), 0) / earthquakes.length;

        const sortedByTime = [...earthquakes].sort((a, b) => {
            return new Date(b.occurredAt) - new Date(a.occurredAt);
        });

        return {
            total: earthquakes.length,
            strongest: formatMagnitude(strongest.magnitude),
            average: average.toFixed(2),
            lastEvent: formatDate(sortedByTime[0].occurredAt)
        };
    }, [earthquakes]);

    return (
        <section className="stats-grid">
            <article className="stat-card">
                <span className="stat-label">Stored events</span>
                <strong className="stat-value">{stats.total}</strong>
                <p className="stat-meta">Records currently loaded from PostgreSQL.</p>
            </article>
            <article className="stat-card">
                <span className="stat-label">Strongest magnitude</span>
                <strong className="stat-value">{stats.strongest}</strong>
                <p className="stat-meta">Highest seismic reading in the visible result set.</p>
            </article>
            <article className="stat-card">
                <span className="stat-label">Average magnitude</span>
                <strong className="stat-value">{stats.average}</strong>
                <p className="stat-meta">Quick signal for the overall activity trend.</p>
            </article>
            <article className="stat-card">
                <span className="stat-label">Most recent event</span>
                <strong className="stat-value stat-value-small">{stats.lastEvent}</strong>
                <p className="stat-meta">Latest timestamp returned by the selected filters.</p>
            </article>
        </section>
    );
}
