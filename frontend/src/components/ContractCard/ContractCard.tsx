import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faArrowRight, faBuilding } from "@fortawesome/free-solid-svg-icons";
import type { Contract } from "../../services/contracts";
import ButtonLink from "../Button/ButtonLink";
import Card from "../Card/Card";
import ContractBadges from "./ContractBadges";
import ContractDates from "./ContractDates";

interface ContractCardProps {
    contract: Contract;
}

const ContractCard = ({ contract }: ContractCardProps) => {
    return (
        <Card
            as="article"
            interactive
            className="group grid items-center gap-4 px-6 py-4 sm:grid-cols-3 sm:gap-6"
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

            <ContractDates contract={contract} className="sm:justify-center" />

            <div className="flex flex-wrap items-center gap-3 sm:justify-end">
                <ContractBadges contract={contract} />
                <ButtonLink
                    to={`/contracts/${contract.id}`}
                    variant="tertiary"
                    aria-label={`View contract details for ${contract.role}`}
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

export default ContractCard;
