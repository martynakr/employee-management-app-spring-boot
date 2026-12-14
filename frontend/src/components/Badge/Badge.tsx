import type { ReactNode } from "react";
import { cn } from "../../utils/tailwind-utils";

type BadgeVariant = "success" | "warning" | "info" | "neutral";

interface BadgeProps extends React.HTMLAttributes<HTMLSpanElement> {
    children: ReactNode;
    variant?: BadgeVariant;
}

const variantClasses: Record<BadgeVariant, string> = {
    success: "border-emerald-200 bg-emerald-50 text-emerald-700",
    warning: "border-amber-200 bg-amber-50 text-amber-800",
    info: "border-border bg-primary/5 text-primary",
    neutral: "border-slate-200 bg-slate-100 text-text-muted",
};

const Badge = ({
    children,
    variant = "neutral",
    className,
    ...props
}: BadgeProps) => {
    return (
        <span
            className={cn(
                "inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-xs font-medium whitespace-nowrap",
                variantClasses[variant],
                className,
            )}
            {...props}
        >
            {children}
        </span>
    );
};

export default Badge;
