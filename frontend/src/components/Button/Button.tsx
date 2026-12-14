import type { ReactNode } from "react";
import { buttonClasses, type ButtonStyleProps } from "./button-styles";

interface ButtonProps
    extends React.ButtonHTMLAttributes<HTMLButtonElement>,
        ButtonStyleProps {
    children: ReactNode;
}

const Button = ({
    children,
    variant = "primary",
    className,
    ...props
}: ButtonProps) => {
    return (
        <button className={buttonClasses(variant, className)} {...props}>
            {children}
        </button>
    );
};

export default Button;
