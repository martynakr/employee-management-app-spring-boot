import { NavLink } from "react-router";
import { cn } from "../../utils/tailwind-utils";
import Logo from "./Logo";

const links = [
    { to: "/employees", label: "Employees" },
    { to: "/contracts", label: "Contracts" },
];

const Navbar = () => {
    return (
        <header className="sticky top-0 z-40 border-b border-border bg-surface/90 backdrop-blur">
            <nav
                aria-label="Main"
                className="mx-auto flex h-16 w-[80%] items-center justify-between gap-4"
            >
                <Logo />

                <ul className="flex items-center gap-1 sm:gap-2">
                    {links.map(({ to, label }) => (
                        <li key={to}>
                            <NavLink
                                to={to}
                                className={({ isActive }) =>
                                    cn(
                                        "rounded-lg px-3 py-2 text-small font-medium transition-colors focus:outline-none focus-visible:ring-2 focus-visible:ring-primary sm:px-4",
                                        isActive
                                            ? "bg-primary/10 text-primary"
                                            : "text-text-muted hover:bg-background hover:text-navy",
                                    )
                                }
                            >
                                {label}
                            </NavLink>
                        </li>
                    ))}
                </ul>
            </nav>
        </header>
    );
};

export default Navbar;
