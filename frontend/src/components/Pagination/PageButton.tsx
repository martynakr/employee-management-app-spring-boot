import Button from "../Button/Button";

interface PageButtonProps {
    pageNumber: number;
    isActive: boolean;
    onClick: (pageNumber: number) => void;
}

const PageButton = ({ pageNumber, isActive, onClick }: PageButtonProps) => {
    const displayNumber = pageNumber + 1;

    return (
        <Button
            type="button"
            variant={isActive ? "primary" : "secondary"}
            className="size-10 p-0"
            aria-label={`Page ${displayNumber}`}
            aria-current={isActive ? "page" : undefined}
            onClick={() => onClick(pageNumber)}
        >
            {displayNumber}
        </Button>
    );
};

export default PageButton;
