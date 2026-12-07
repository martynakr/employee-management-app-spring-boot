import { describe, expect, it } from "vitest";
import { getPageItems } from "./getPageItems";

describe("getPageItems", () => {
    describe("when there are 7 pages or fewer", () => {
        it.each([
            { currentPage: 0, totalPages: 1, expected: [0] },
            { currentPage: 2, totalPages: 5, expected: [0, 1, 2, 3, 4] },
            { currentPage: 0, totalPages: 7, expected: [0, 1, 2, 3, 4, 5, 6] },
            { currentPage: 6, totalPages: 7, expected: [0, 1, 2, 3, 4, 5, 6] },
        ])(
            "shows every page (page $currentPage of $totalPages)",
            ({ currentPage, totalPages, expected }) => {
                expect(getPageItems(currentPage, totalPages)).toEqual(expected);
            },
        );
    });

    describe("when there are more than 7 pages", () => {
        it.each([
            {
                name: "first page",
                currentPage: 0,
                expected: [0, 1, "ellipsis-end", 19],
            },
            {
                name: "window touching the first page",
                currentPage: 2,
                expected: [0, 1, 2, 3, "ellipsis-end", 19],
            },
            {
                name: "one hidden page on the left is shown instead of an ellipsis",
                currentPage: 3,
                expected: [0, 1, 2, 3, 4, "ellipsis-end", 19],
            },
            {
                name: "first page with a left ellipsis",
                currentPage: 4,
                expected: [0, "ellipsis-start", 3, 4, 5, "ellipsis-end", 19],
            },
            {
                name: "middle page",
                currentPage: 9,
                expected: [0, "ellipsis-start", 8, 9, 10, "ellipsis-end", 19],
            },
            {
                name: "last page with a right ellipsis",
                currentPage: 15,
                expected: [0, "ellipsis-start", 14, 15, 16, "ellipsis-end", 19],
            },
            {
                name: "one hidden page on the right is shown instead of an ellipsis",
                currentPage: 16,
                expected: [0, "ellipsis-start", 15, 16, 17, 18, 19],
            },
            {
                name: "last page",
                currentPage: 19,
                expected: [0, "ellipsis-start", 18, 19],
            },
        ])("$name (page $currentPage of 20)", ({ currentPage, expected }) => {
            expect(getPageItems(currentPage, 20)).toEqual(expected);
        });

        it("shows the first ellipsis case at 8 pages", () => {
            expect(getPageItems(0, 8)).toEqual([0, 1, "ellipsis-end", 7]);
        });

        it("widens the window with a larger siblingCount", () => {
            expect(getPageItems(9, 20, 2)).toEqual([
                0,
                "ellipsis-start",
                7,
                8,
                9,
                10,
                11,
                "ellipsis-end",
                19,
            ]);
        });
    });

    describe("for every page of every size up to 30 pages", () => {
        const cases = Array.from({ length: 30 }, (_, i) => i + 1).flatMap(
            (totalPages) =>
                Array.from({ length: totalPages }, (_, currentPage) => ({
                    currentPage,
                    totalPages,
                })),
        );

        it.each(cases)(
            "is valid for page $currentPage of $totalPages",
            ({ currentPage, totalPages }) => {
                const items = getPageItems(currentPage, totalPages);
                const pages = items.filter((item) => typeof item === "number");

                expect(pages[0]).toBe(0);
                expect(pages.at(-1)).toBe(totalPages - 1);
                expect(pages).toContain(currentPage);
                expect(pages).toEqual([...pages].sort((a, b) => a - b));
                expect(new Set(pages).size).toBe(pages.length);
                expect(new Set(items).size).toBe(items.length);
            },
        );
    });
});
