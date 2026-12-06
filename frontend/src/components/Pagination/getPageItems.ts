export type PageItem = number | "ellipsis-start" | "ellipsis-end";

const MAX_VISIBLE_WITHOUT_ELLIPSIS = 7;

const range = (start: number, end: number) =>
    Array.from({ length: end - start + 1 }, (_, i) => start + i);

export function getPageItems(
    currentPage: number,
    totalPages: number,
    siblingCount = 1,
): PageItem[] {
    if (totalPages <= MAX_VISIBLE_WITHOUT_ELLIPSIS) {
        return range(0, totalPages - 1);
    }

    const lastPage = totalPages - 1;
    const windowStart = Math.max(currentPage - siblingCount, 1);
    const windowEnd = Math.min(currentPage + siblingCount, lastPage - 1);

    const items: PageItem[] = [0];

    if (windowStart > 2) {
        items.push("ellipsis-start");
    } else if (windowStart === 2) {
        items.push(1);
    }

    items.push(...range(windowStart, windowEnd));

    if (windowEnd < lastPage - 2) {
        items.push("ellipsis-end");
    } else if (windowEnd === lastPage - 2) {
        items.push(lastPage - 1);
    }

    items.push(lastPage);

    return items;
}
