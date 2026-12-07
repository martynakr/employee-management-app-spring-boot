import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faArrowDown, faArrowUp } from "@fortawesome/free-solid-svg-icons";
import Button from "../Button/Button";
import type { SortDirection } from "../../services/api";

interface SortProps {
    direction: SortDirection;
    onDirectionChange: (direction: SortDirection) => void;
    labels: Record<SortDirection, string>;
    ariaLabel?: string;
}

const Sort = ({ direction, onDirectionChange, labels, ariaLabel }: SortProps) => {
    const handleClick = () => {
        onDirectionChange(direction === "asc" ? "desc" : "asc");
    };

    return (
        <Button
            type="button"
            variant="secondary"
            onClick={handleClick}
            aria-label={ariaLabel}
        >
            {labels[direction]}
            <FontAwesomeIcon
                icon={direction === "asc" ? faArrowUp : faArrowDown}
                className="text-xs"
            />
        </Button>
    );
};

export default Sort;
