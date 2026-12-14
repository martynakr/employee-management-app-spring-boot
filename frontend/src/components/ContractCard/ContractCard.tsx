import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faBuilding, faClock } from "@fortawesome/free-solid-svg-icons";
import type { Contract } from "../../services/contracts";
import { formatDate } from "../../utils/date-utils";
import Badge from "../Badge/Badge";
import Card from "../Card/Card";
import Label from "../typography/Label/Label";

interface ContractCardProps {
    contract: Contract;
}

const ContractCard = ({ contract }: ContractCardProps) => {
    return (
        <Card
            as="article"
            className="grid items-center gap-4 px-6 py-4 sm:grid-cols-3 sm:gap-6"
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

            <dl className="flex gap-6 sm:justify-center">
                <div>
                    <Label as="dt" className="mb-0.5">
                        Start date
                    </Label>
                    <dd className="text-small whitespace-nowrap text-text-main">
                        <time dateTime={contract.startDate}>
                            {formatDate(contract.startDate)}
                        </time>
                    </dd>
                </div>
                <div>
                    <Label as="dt" className="mb-0.5">
                        End date
                    </Label>
                    <dd className="text-small whitespace-nowrap text-text-main">
                        {contract.endDate ? (
                            <time dateTime={contract.endDate}>
                                {formatDate(contract.endDate)}
                            </time>
                        ) : (
                            <span className="text-text-muted">Present</span>
                        )}
                    </dd>
                </div>
            </dl>

            <div className="flex flex-wrap gap-2 sm:justify-end">
                {contract.active && (
                    <Badge variant="success">
                        <span
                            className="size-1.5 rounded-full bg-current"
                            aria-hidden="true"
                        />
                        Active
                    </Badge>
                )}
                {contract.expiringSoon && (
                    <Badge variant="warning">
                        <FontAwesomeIcon
                            icon={faClock}
                            className="text-[0.65rem]"
                        />
                        Expiring soon
                    </Badge>
                )}
            </div>
        </Card>
    );
};

export default ContractCard;
