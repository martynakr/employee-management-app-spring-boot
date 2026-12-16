import { useState } from "react";
import { useContracts } from "../hooks/useContracts";
import Card from "../components/Card/Card";
import ContractSummaryCard from "../components/ContractCard/ContractSummaryCard";
import Loader from "../components/Loader/Loader";
import Pagination from "../components/Pagination/Pagination";
import H1 from "../components/typography/H1/H1";

const ContractsPage = () => {
    const [page, setPage] = useState(0);
    const { data: contractsPage, isLoading, error } = useContracts({ page });

    const handlePageChange = (newPage: number) => {
        setPage(newPage);
        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    return (
        <div>
            <div className="mb-8">
                <H1>Contracts</H1>
            </div>

            {isLoading && <Loader label="Loading contracts..." />}
            {error && (
                <p className="py-12 text-center text-error">{error.message}</p>
            )}
            {contractsPage && contractsPage.content.length === 0 && (
                <Card>
                    <p className="text-center text-text-muted">
                        There are no contracts yet.
                    </p>
                </Card>
            )}
            {contractsPage && contractsPage.content.length > 0 && (
                <>
                    <ul className="flex flex-col gap-4">
                        {contractsPage.content.map((contract) => (
                            <li key={contract.id}>
                                <ContractSummaryCard contract={contract} />
                            </li>
                        ))}
                    </ul>
                    <Pagination
                        className="mt-8"
                        currentPage={page}
                        totalPages={contractsPage.page.totalPages}
                        onPageChange={handlePageChange}
                    />
                </>
            )}
        </div>
    );
};

export default ContractsPage;
