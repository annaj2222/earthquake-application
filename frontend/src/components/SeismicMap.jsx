import { formatMagnitude } from "../utils/formatters";

export default function SeismicMap({ earthquakes }) {
    const points = earthquakes.slice(0, 60).map((quake) => {
        const longitude = Number(quake.longitude ?? 0);
        const latitude = Number(quake.latitude ?? 0);
        const magnitude = Number(quake.magnitude ?? 0);

        return {
            id: quake.id,
            cx: ((longitude + 180) / 360) * 100,
            cy: ((90 - latitude) / 180) * 100,
            radius: Math.max(2.5, magnitude * 1.4),
            magnitude: formatMagnitude(magnitude)
        };
    });

    return (
        <section className="panel">
            <div className="panel-heading">
                <div>
                    <p className="eyebrow">Spatial overview</p>
                    <h2>Seismic activity grid</h2>
                </div>
                <span className="panel-note">First 60 points mapped by latitude and longitude</span>
            </div>
            <div className="map-shell">
                <div className="map-legend">
                    <span><i className="legend-dot legend-dot-soft"></i> medium</span>
                    <span><i className="legend-dot legend-dot-strong"></i> strong</span>
                </div>
                <svg className="map-svg" viewBox="0 0 100 50" preserveAspectRatio="none" aria-label="Earthquake coordinate map">
                    <defs>
                        <pattern id="grid" width="12.5" height="12.5" patternUnits="userSpaceOnUse">
                            <path d="M 12.5 0 L 0 0 0 12.5" fill="none" stroke="rgba(146, 168, 174, 0.14)" strokeWidth="0.25" />
                        </pattern>
                    </defs>
                    <rect x="0" y="0" width="100" height="50" fill="url(#grid)" />
                    <line x1="0" y1="25" x2="100" y2="25" className="map-axis" />
                    <line x1="50" y1="0" x2="50" y2="50" className="map-axis" />
                    {points.map((point) => (
                        <circle
                            key={point.id}
                            cx={point.cx}
                            cy={point.cy / 2}
                            r={point.radius / 5}
                            className="map-point"
                        >
                            <title>{`Magnitude ${point.magnitude}`}</title>
                        </circle>
                    ))}
                </svg>
            </div>
        </section>
    );
}
