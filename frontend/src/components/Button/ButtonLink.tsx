import type { ReactNode } from "react";
import { Link, type LinkProps } from "react-router";
import { buttonClasses, type ButtonStyleProps } from "./button-styles";

interface ButtonLinkProps extends LinkProps, ButtonStyleProps {
    children: ReactNode;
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
