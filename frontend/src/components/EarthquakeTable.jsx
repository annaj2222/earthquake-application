import {
    formatCoordinate,
    formatDate,
    formatDepth,
    formatMagnitude
} from "../utils/formatters";

export default function EarthquakeTable({ earthquakes, onDelete, deletingId }) {
    if (earthquakes.length === 0) {
        return (
            <section className="panel">
                <div className="empty-state">
                    <h3>No earthquakes found</h3>
                    <p>Try loading fresh data or relax the current filters.</p>
                </div>
            </section>
        );
    }

    return (
        <section className="panel">
            <div className="panel-heading">
                <div>
                    <p className="eyebrow">Result list</p>
                    <h2>Tracked earthquake events</h2>
                </div>
                <span className="panel-note">{earthquakes.length} visible records</span>
            </div>
            <div className="table-wrapper">
                <table className="earthquake-table">
                    <thead>
                        <tr>
                            <th>Magnitude</th>
                            <th>Title</th>
                            <th>Location</th>
                            <th>Coordinates</th>
                            <th>Depth</th>
                            <th>Occurred at</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        {earthquakes.map((quake) => (
                            <tr key={quake.id}>
                                <td>
                                    <span className={`magnitude-pill magnitude-${Math.floor(Number(quake.magnitude || 0)) >= 5 ? "high" : "normal"}`}>
                                        {formatMagnitude(quake.magnitude)}
                                    </span>
                                </td>
                                <td>
                                    <div className="cell-title">{quake.eventTitle || "Untitled event"}</div>
                                    <div className="cell-subtitle">{quake.magnitudeType || "Unknown scale"}</div>
                                </td>
                                <td>{quake.locationDescription || "Unknown location"}</td>
                                <td>
                                    {formatCoordinate(quake.latitude, "N", "S")}
                                    <br />
                                    {formatCoordinate(quake.longitude, "E", "W")}
                                </td>
                                <td>{formatDepth(quake.depth)}</td>
                                <td>{formatDate(quake.occurredAt)}</td>
                                <td>
                                    <button
                                        className="ghost-button"
                                        onClick={() => onDelete(quake.id)}
                                        disabled={deletingId === quake.id}
                                    >
                                        {deletingId === quake.id ? "Deleting..." : "Delete"}
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </section>
    );
}
