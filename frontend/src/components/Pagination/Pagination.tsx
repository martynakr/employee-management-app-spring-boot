import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faChevronLeft, faChevronRight } from "@fortawesome/free-solid-svg-icons";
import { cn } from "../../utils/tailwind-utils";
import Button from "../Button/Button";
import PageButton from "./PageButton";
import { getPageItems } from "./getPageItems";

interface PaginationProps {
    currentPage: number;
    totalPages: number;
    onPageChange: (page: number) => void;
    className?: string;
}

const Pagination = ({
    currentPage,
    totalPages,
    onPageChange,
    className,
}: PaginationProps) => {
    if (totalPages <= 1) return null;

    const isFirstPage = currentPage === 0;
    const isLastPage = currentPage === totalPages - 1;

    return (
        <nav
            aria-label="Pagination"
            className={cn("flex items-center justify-center gap-2", className)}
        >
            <Button
                type="button"
                variant="tertiary"
                onClick={() => onPageChange(currentPage - 1)}
                disabled={isFirstPage}
            >
                <FontAwesomeIcon icon={faChevronLeft} className="text-xs" />
                Previous
            </Button>

            <ul className="flex items-center gap-1">
                {getPageItems(currentPage, totalPages).map((item) => (
                    <li key={item}>
                        {typeof item === "number" ? (
                            <PageButton
                                pageNumber={item}
                                isActive={item === currentPage}
                                onClick={onPageChange}
                            />
                        ) : (
                            <span aria-hidden="true" className="px-2 text-text-muted">
                                …
                            </span>
                        )}
                    </li>
                ))}
            </ul>

            <Button
                type="button"
                variant="tertiary"
                onClick={() => onPageChange(currentPage + 1)}
                disabled={isLastPage}
            >
                Next
                <FontAwesomeIcon icon={faChevronRight} className="text-xs" />
            </Button>
        </nav>
    );
};

export default Pagination;
