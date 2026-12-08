import { Link } from "react-router";

const Logo = () => {
    return (
        <Link
            to="/"
            aria-label="Dashboard"
            className="flex items-center rounded-full focus:outline-none focus-visible:ring-2 focus-visible:ring-primary"
        >
            <svg
                viewBox="0 0 64 64"
                className="h-9 w-9"
                aria-hidden="true"
            >
                <circle cx="32" cy="32" r="32" className="fill-primary" />
                <g className="fill-surface">
                    <rect x="22" y="18" width="8" height="28" rx="1" />
                    <rect x="22" y="18" width="20" height="7" rx="1" />
                    <rect x="22" y="28.5" width="17" height="7" rx="1" />
                    <rect x="22" y="39" width="20" height="7" rx="1" />
                </g>
            </svg>
        </Link>
    );
};

export default Logo;
