import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import {
    faArrowRight,
    faBuilding,
    faUser,
} from "@fortawesome/free-solid-svg-icons";
import { Link } from "react-router";
import type { ContractSummary } from "../../services/contracts";
import ButtonLink from "../Button/ButtonLink";
import Card from "../Card/Card";
import ContractBadges from "./ContractBadges";
import ContractDates from "./ContractDates";

interface ContractSummaryCardProps {
    contract: ContractSummary;
}

const ContractSummaryCard = ({ contract }: ContractSummaryCardProps) => {
    const fullName = `${contract.employee.firstName} ${contract.employee.lastName}`;

    return (
        <Card
            as="article"
            interactive
            className="group grid items-center gap-4 px-6 py-4 sm:grid-cols-2 sm:gap-6 lg:grid-cols-4"
        >
            <div className="min-w-0">
                <h3 className="truncate font-heading text-body font-semibold text-text-main">
                    {contract.role}
                </h3>
                <p className="flex items-center gap-1.5 text-small text-text-muted">
                    <FontAwesomeIcon
                        icon={faBuilding}
                        className="text-[0.7rem]"
                    />
                    <span className="truncate">{contract.department.name}</span>
                </p>
            </div>

            <div className="min-w-0">
                <p className="flex items-center gap-1.5 text-small font-medium text-text-main">
                    <FontAwesomeIcon
                        icon={faUser}
                        className="text-[0.7rem] text-text-muted"
                    />
                    <Link
                        to={`/employees/${contract.employee.id}`}
                        className="truncate hover:text-primary hover:underline"
                    >
                        {fullName}
                    </Link>
                </p>
                <p className="truncate text-small text-text-muted">
                    {contract.employee.workEmail}
                </p>
            </div>

            <ContractDates contract={contract} />

            <div className="flex flex-wrap items-center gap-3 lg:justify-end">
                <ContractBadges contract={contract} />
                <ButtonLink
                    to={`/contracts/${contract.id}`}
                    variant="tertiary"
                    aria-label={`View contract details for ${contract.role}, ${fullName}`}
                >
                    View details
                    <FontAwesomeIcon
                        icon={faArrowRight}
                        className="text-xs transition-transform group-hover:translate-x-0.5"
                    />
                </ButtonLink>
            </div>
        </Card>
    );
};

export default ContractSummaryCard;
