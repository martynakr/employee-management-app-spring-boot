import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faClock } from "@fortawesome/free-solid-svg-icons";
import type { Contract } from "../../services/contracts";
import Badge from "../Badge/Badge";

interface ContractBadgesProps {
    contract: Contract;
}

const ContractBadges = ({ contract }: ContractBadgesProps) => {
    if (!contract.active && !contract.expiringSoon) {
        return null;
    }

    return (
        <div className="flex flex-wrap gap-2">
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
                    <FontAwesomeIcon icon={faClock} className="text-[0.65rem]" />
                    Expiring soon
                </Badge>
            )}
        </div>
    );
};

export default ContractBadges;
