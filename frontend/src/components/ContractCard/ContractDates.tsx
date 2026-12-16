import type { Contract } from "../../services/contracts";
import { formatDate } from "../../utils/date-utils";
import { cn } from "../../utils/tailwind-utils";
import Label from "../typography/Label/Label";

interface ContractDatesProps {
    contract: Contract;
    className?: string;
}

const ContractDates = ({ contract, className }: ContractDatesProps) => {
    return (
        <dl className={cn("flex gap-6", className)}>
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
    );
};

export default ContractDates;
