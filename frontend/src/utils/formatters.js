export function formatMagnitude(value) {
    if (value == null) {
        return "N/A";
    }

    return Number(value).toFixed(1);
}

export function formatDate(value) {
    if (!value) {
        return "Unknown";
    }

    return new Intl.DateTimeFormat("en-GB", {
        dateStyle: "medium",
        timeStyle: "short"
    }).format(new Date(value));
}

export function formatDepth(value) {
    if (value == null) {
        return "N/A";
    }

    return `${Number(value).toFixed(1)} km`;
}

export function formatCoordinate(value, positiveLabel, negativeLabel) {
    if (value == null) {
        return "N/A";
    }

    const label = value >= 0 ? positiveLabel : negativeLabel;
    return `${Math.abs(Number(value)).toFixed(2)} deg ${label}`;
}
