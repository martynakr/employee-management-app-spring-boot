import type { ReactNode } from "react";
import { Link, type LinkProps } from "react-router";
import { buttonClasses, type ButtonProps } from "./Button";

interface ButtonLinkProps extends LinkProps {
    children: ReactNode;
    variant?: ButtonProps["variant"];
    className?: string;
}

const ButtonLink = ({
    children,
    variant = "primary",
    className,
    ...props
}: ButtonLinkProps) => {
    return (
        <Link className={buttonClasses(variant, className)} {...props}>
            {children}
        </Link>
    );
};

export default ButtonLink;
