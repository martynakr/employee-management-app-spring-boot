import type { ReactNode } from "react";
import { Link, useParams } from "react-router";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faArrowLeft, faBuilding } from "@fortawesome/free-solid-svg-icons";
import { useContract } from "../hooks/useContracts";
import type { ContractType, EmploymentBasis } from "../services/contracts";
import { formatCurrency } from "../utils/currency-utils";
import { formatDate } from "../utils/date-utils";
import ButtonLink from "../components/Button/ButtonLink";
import Card from "../components/Card/Card";
import ContractBadges from "../components/ContractCard/ContractBadges";
import Loader from "../components/Loader/Loader";
import H1 from "../components/typography/H1/H1";
import Label from "../components/typography/Label/Label";

const contractTypeLabels: Record<ContractType, string> = {
    PERMANENT: "Permanent",
    CONTRACT: "Fixed-term",
};

const employmentBasisLabels: Record<EmploymentBasis, string> = {
    FULL_TIME: "Full-time",
    PART_TIME: "Part-time",
};

interface DetailProps {
    label: string;
    children: ReactNode;
}

const Detail = ({ label, children }: DetailProps) => (
    <div>
        <Label as="dt" className="mb-1">
            {label}
        </Label>
        <dd className="text-text-main">{children}</dd>
    </div>
);

const ContractPage = () => {
    const { contractId = "" } = useParams();
    const { data: contract, isLoading, error } = useContract(contractId);

    return (
        <div className="flex flex-col gap-6">
            <ButtonLink to="/contracts" variant="tertiary" className="-ml-3 w-fit">
                <FontAwesomeIcon icon={faArrowLeft} className="text-xs" />
                Back to contracts
            </ButtonLink>

            {isLoading && <Loader label="Loading contract..." />}

            {error && (
                <p className="py-12 text-center text-error">{error.message}</p>
            )}

            {contract && (
                <Card as="section" className="p-8">
                    <div className="mb-8 flex flex-wrap items-start justify-between gap-4">
                        <div className="min-w-0">
                            <H1 className="my-0 text-4xl">{contract.role}</H1>
                            <p className="mt-2 flex items-center gap-1.5 text-text-muted">
                                <FontAwesomeIcon
                                    icon={faBuilding}
                                    className="text-sm"
                                />
                                {contract.department.name}
                            </p>
                        </div>
                        <ContractBadges contract={contract} />
                    </div>

                    <dl className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
                        <Detail label="Employee">
                            <Link
                                to={`/employees/${contract.employee.id}`}
                                className="text-primary hover:text-navy hover:underline"
                            >
                                {contract.employee.firstName}{" "}
                                {contract.employee.lastName}
                            </Link>
                        </Detail>
                        <Detail label="Salary">
                            {formatCurrency(contract.salary)}
                            <span className="text-small text-text-muted">
                                {" "}
                                per year
                            </span>
                        </Detail>
                        <Detail label="Hours per week">
                            {contract.hoursPerWeek}
                        </Detail>
                        <Detail label="Contract type">
                            {contractTypeLabels[contract.contractType]}
                        </Detail>
                        <Detail label="Employment basis">
                            {employmentBasisLabels[contract.employmentBasis]}
                        </Detail>
                        <Detail label="Start date">
                            <time dateTime={contract.startDate}>
                                {formatDate(contract.startDate)}
                            </time>
                        </Detail>
                        <Detail label="End date">
                            {contract.endDate ? (
                                <time dateTime={contract.endDate}>
                                    {formatDate(contract.endDate)}
                                </time>
                            ) : (
                                <span className="text-text-muted">Present</span>
                            )}
                        </Detail>
                    </dl>
                </Card>
            )}
        </div>
    );
};

export default ContractPage;
