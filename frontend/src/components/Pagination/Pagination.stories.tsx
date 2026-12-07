import { useState } from "react";
import type { Meta, StoryObj } from "@storybook/react-vite";
import { expect, fn } from "storybook/test";
import Pagination from "./Pagination";

const meta = {
    title: "Components/Pagination",
    component: Pagination,
    tags: ["autodocs"],
    args: {
        currentPage: 0,
        totalPages: 5,
        onPageChange: fn(),
    },
} satisfies Meta<typeof Pagination>;

export default meta;

type Story = StoryObj<typeof meta>;

export const FewPages: Story = {
    args: { currentPage: 0, totalPages: 5 },
    play: async ({ args, canvas, userEvent }) => {
        for (const page of [1, 2, 3, 4, 5]) {
            await expect(canvas.getByRole("button", { name: `Page ${page}` })).toBeVisible();
        }
        await expect(canvas.queryByText("…")).not.toBeInTheDocument();
        await expect(canvas.getByRole("button", { name: "Page 1" })).toHaveAttribute(
            "aria-current",
            "page",
        );

        await userEvent.click(canvas.getByRole("button", { name: "Page 3" }));
        await expect(args.onPageChange).toHaveBeenCalledWith(2);
    },
};

export const FirstPage: Story = {
    args: { currentPage: 0, totalPages: 20 },
    play: async ({ args, canvas, userEvent }) => {
        await expect(canvas.getByRole("button", { name: "Previous" })).toBeDisabled();
        await expect(canvas.getByRole("button", { name: "Next" })).toBeEnabled();

        await userEvent.click(canvas.getByRole("button", { name: "Next" }));
        await expect(args.onPageChange).toHaveBeenCalledWith(1);
    },
};

export const MiddlePage: Story = {
    args: { currentPage: 9, totalPages: 20 },
    play: async ({ args, canvas, userEvent }) => {
        for (const page of [1, 9, 10, 11, 20]) {
            await expect(canvas.getByRole("button", { name: `Page ${page}` })).toBeVisible();
        }
        await expect(canvas.queryByRole("button", { name: "Page 2" })).not.toBeInTheDocument();
        await expect(canvas.queryByRole("button", { name: "Page 19" })).not.toBeInTheDocument();
        await expect(canvas.getAllByText("…")).toHaveLength(2);

        await expect(canvas.getByRole("button", { name: "Page 10" })).toHaveAttribute(
            "aria-current",
            "page",
        );
        await expect(canvas.getByRole("button", { name: "Page 9" })).not.toHaveAttribute(
            "aria-current",
        );

        await userEvent.click(canvas.getByRole("button", { name: "Previous" }));
        await expect(args.onPageChange).toHaveBeenCalledWith(8);

        await userEvent.click(canvas.getByRole("button", { name: "Next" }));
        await expect(args.onPageChange).toHaveBeenCalledWith(10);

        await userEvent.click(canvas.getByRole("button", { name: "Page 20" }));
        await expect(args.onPageChange).toHaveBeenCalledWith(19);
    },
};

export const LastPage: Story = {
    args: { currentPage: 19, totalPages: 20 },
    play: async ({ canvas }) => {
        await expect(canvas.getByRole("button", { name: "Next" })).toBeDisabled();
        await expect(canvas.getByRole("button", { name: "Previous" })).toBeEnabled();
        await expect(canvas.getByRole("button", { name: "Page 20" })).toHaveAttribute(
            "aria-current",
            "page",
        );
    },
};

export const SinglePage: Story = {
    args: { currentPage: 0, totalPages: 1 },
    play: async ({ canvas }) => {
        await expect(canvas.queryByRole("navigation")).not.toBeInTheDocument();
    },
};

const ControlledPagination = ({ totalPages }: { totalPages: number }) => {
    const [page, setPage] = useState(0);
    return <Pagination currentPage={page} totalPages={totalPages} onPageChange={setPage} />;
};

export const Interactive: Story = {
    args: { totalPages: 20 },
    render: (args) => <ControlledPagination totalPages={args.totalPages} />,
    play: async ({ canvas, userEvent }) => {
        await userEvent.click(canvas.getByRole("button", { name: "Next" }));
        await userEvent.click(canvas.getByRole("button", { name: "Next" }));
        await expect(canvas.getByRole("button", { name: "Page 3" })).toHaveAttribute(
            "aria-current",
            "page",
        );

        await userEvent.click(canvas.getByRole("button", { name: "Page 20" }));
        await expect(canvas.getByRole("button", { name: "Next" })).toBeDisabled();
        await expect(canvas.getByRole("button", { name: "Page 20" })).toHaveAttribute(
            "aria-current",
            "page",
        );
    },
};
