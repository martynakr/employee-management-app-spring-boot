import { useState } from "react";
import { expect, fn } from "storybook/test";
import Sort from "./Sort";
import type { Meta, StoryObj } from "@storybook/react-vite";
import type { SortDirection } from "../../services/api";

const meta = {
    title: "Components/Sort",
    component: Sort,
    tags: ["autodocs"],
    args: {
        direction: "asc",
        onDirectionChange: fn(),
        labels: { asc: "A–Z", desc: "Z–A" },
    },
} satisfies Meta<typeof Sort>;
export default meta;

type Story = StoryObj<typeof meta>;

export const Ascending: Story = {
    play: async ({ args, canvas, userEvent }) => {
        const button = canvas.getByRole("button");

        await expect(
            button.querySelector('[data-icon="arrow-up"]'),
        ).toBeInTheDocument();
        await expect(
            button.querySelector('[data-icon="arrow-down"]'),
        ).not.toBeInTheDocument();

        await expect(button).toHaveTextContent("A–Z");
        await expect(button).not.toHaveTextContent("Z–A");

        await userEvent.click(button);
        await expect(args.onDirectionChange).toHaveBeenCalledWith("desc");
        await expect(args.onDirectionChange).toHaveBeenCalledTimes(1);
    },
};

export const Descending: Story = {
    args: { direction: "desc" },
    play: async ({ args, canvas, userEvent }) => {
        const button = canvas.getByRole("button");

        await expect(
            button.querySelector('[data-icon="arrow-down"]'),
        ).toBeInTheDocument();
        await expect(
            button.querySelector('[data-icon="arrow-up"]'),
        ).not.toBeInTheDocument();

        await expect(button).toHaveTextContent("Z–A");
        await expect(button).not.toHaveTextContent("A–Z");

        await userEvent.click(button);
        await expect(args.onDirectionChange).toHaveBeenCalledWith("asc");
        await expect(args.onDirectionChange).toHaveBeenCalledTimes(1);
    },
};

const ControlledSort = ({
    labels,
}: {
    labels: Record<SortDirection, string>;
}) => {
    const [direction, setDirection] = useState<SortDirection>("asc");
    return (
        <Sort
            direction={direction}
            onDirectionChange={setDirection}
            labels={labels}
        />
    );
};

export const Interactive: Story = {
    render: (args) => <ControlledSort labels={args.labels} />,
    play: async ({ canvas, userEvent }) => {
        const button = canvas.getByRole("button");

        await expect(button).toHaveTextContent("A–Z");
        await expect(
            button.querySelector('[data-icon="arrow-up"]'),
        ).toBeInTheDocument();

        await userEvent.click(button);
        await expect(button).toHaveTextContent("Z–A");
        await expect(
            button.querySelector('[data-icon="arrow-down"]'),
        ).toBeInTheDocument();

        await userEvent.click(button);
        await expect(button).toHaveTextContent("A–Z");
        await expect(
            button.querySelector('[data-icon="arrow-up"]'),
        ).toBeInTheDocument();
    },
};

export const WithAriaLabel: Story = {
    args: { ariaLabel: "Sort by name, A to Z" },
    play: async ({ canvas }) => {
        const button = canvas.getByRole("button", {
            name: "Sort by name, A to Z",
        });

        await expect(button).toHaveAccessibleName("Sort by name, A to Z");
        await expect(button).toHaveTextContent("A–Z");
    },
};

export const CustomLabels: Story = {
    args: {
        direction: "desc",
        labels: { asc: "Expiring soonest", desc: "Expiring latest" },
    },
    play: async ({ canvas }) => {
        const button = canvas.getByRole("button", { name: "Expiring latest" });

        await expect(button).toBeVisible();
        await expect(button).not.toHaveTextContent("A–Z");
    },
};
