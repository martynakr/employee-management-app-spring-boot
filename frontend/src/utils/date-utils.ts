export const parseIsoDate = (isoDate: string) => {
    const [year, month, day] = isoDate.split("-").map(Number);
    return new Date(year, month - 1, day);
};

export const formatDate = (isoDate: string) =>
    parseIsoDate(isoDate).toLocaleDateString(undefined, {
        day: "numeric",
        month: "short",
        year: "numeric",
    });

export const formatTime = (date: Date) =>
    date.toLocaleTimeString([], {
        hour: "2-digit",
        minute: "2-digit",
    });
