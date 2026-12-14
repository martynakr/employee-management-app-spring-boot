import { useParams } from "react-router";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faArrowLeft, faPlus } from "@fortawesome/free-solid-svg-icons";
import ButtonLink from "../components/Button/ButtonLink";
import { useEmployee } from "../hooks/useEmployees";
import H1 from "../components/typography/H1/H1";
import Loader from "../components/Loader/Loader";
import Card from "../components/Card/Card";
import Avatar from "../components/Avatar/Avatar";
import Label from "../components/typography/Label/Label";
import ContractCard from "../components/ContractCard/ContractCard";

const EmployeePage = () => {
    const { employeeId = "" } = useParams();

    const { data: employee, isLoading, error } = useEmployee(employeeId);

    console.log(employee, "employee");

    return (
        <div className="flex flex-col gap-6">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <ButtonLink to="/employees" variant="tertiary" className="-ml-3">
                    <FontAwesomeIcon icon={faArrowLeft} className="text-xs" />
                    Back to employees
                </ButtonLink>

                <ButtonLink to={`/employees/${employeeId}/contracts/new`}>
                    <FontAwesomeIcon icon={faPlus} className="text-xs" />
                    Add contract
                </ButtonLink>
            </div>

            {isLoading && <Loader label="Loading employee..." />}

            {error && (
                <p className="py-12 text-center text-error">{error.message}</p>
            )}

            {employee && (
                <Card as="section" className="p-8">
                    <div className="mb-8 flex items-center gap-5">
                        <Avatar
                            name={`${employee.firstName} ${employee.lastName}`}
                            size="lg"
                        />
                        <H1 className="my-0 text-4xl">
                            {employee.firstName} {employee.lastName}
                        </H1>
                    </div>

                    <dl className="grid grid-cols-1 gap-6 sm:grid-cols-2">
                        <div>
                            <Label as="dt" className="mb-1">
                                First name
                            </Label>
                            <dd className="text-text-main">
                                {employee.firstName}
                            </dd>
                        </div>
                        <div>
                            <Label as="dt" className="mb-1">
                                Last name
                            </Label>
                            <dd className="text-text-main">
                                {employee.lastName}
                            </dd>
                        </div>
                        <div>
                            <Label as="dt" className="mb-1">
                                Personal email
                            </Label>
                            <dd>
                                <a
                                    href={`mailto:${employee.personalEmail}`}
                                    className="break-all text-text-main hover:text-primary hover:underline"
                                >
                                    {employee.personalEmail}
                                </a>
                            </dd>
                        </div>
                        <div>
                            <Label as="dt" className="mb-1">
                                Work email
                            </Label>
                            <dd>
                                <a
                                    href={`mailto:${employee.workEmail}`}
                                    className="break-all text-text-main hover:text-primary hover:underline"
                                >
                                    {employee.workEmail}
                                </a>
                            </dd>
                        </div>
                    </dl>
                </Card>
            )}

            {employee && (
                <section className="flex flex-col gap-4">
                    <h2 className="text-2xl text-text-main">Contracts</h2>

                    {employee.contracts.length === 0 ? (
                        <Card>
                            <p className="text-center text-text-muted">
                                This employee has no contracts yet.
                            </p>
                        </Card>
                    ) : (
                        <ul className="flex flex-col gap-4">
                            {employee.contracts.map((contract) => (
                                <li key={contract.id}>
                                    <ContractCard contract={contract} />
                                </li>
                            ))}
                        </ul>
                    )}
                </section>
            )}
        </div>
    );
};

export default EmployeePage;
