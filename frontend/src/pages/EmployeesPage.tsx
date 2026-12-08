import { useEmployees } from "../hooks/useEmployees";
import H1 from "../components/typography/H1/H1";
import EmployeeList from "../components/EmployeeList/EmployeeList";
import { useCallback, useState } from "react";
import Searchbar from "../components/Form/Searchbar/Searchbar";
import Loader from "../components/Loader/Loader";
import Pagination from "../components/Pagination/Pagination";
import Sort from "../components/Sort/Sort";
import type { SortDirection } from "../services/api";

const EmployeesPage = () => {
    const [search, setSearch] = useState("");
    const [page, setPage] = useState(0);
    const [sortDirection, setSortDirection] = useState<SortDirection>("asc");
    const {
        data: employeesPage,
        isLoading,
        error,
    } = useEmployees({ search, page, sort: sortDirection });

    const handleSearch = useCallback((value: string) => {
        setSearch(value);
        setPage(0);
    }, []);

    const handleSortChange = (direction: SortDirection) => {
        setSortDirection(direction);
        setPage(0);
    };

    const handlePageChange = (newPage: number) => {
        setPage(newPage);
        window.scrollTo({ top: 0, behavior: "smooth" });
    };

    return (
        <div>
            <div className="flex items-center justify-between">
                <H1>Employees</H1>

                <div className="flex items-center gap-4">
                    <Searchbar
                        onSearch={handleSearch}
                        label="Search for employees"
                    />
                    <Sort
                        direction={sortDirection}
                        onDirectionChange={handleSortChange}
                        labels={{ asc: "A–Z", desc: "Z–A" }}
                        ariaLabel={
                            sortDirection === "asc"
                                ? "Sorted by name A to Z, click to sort Z to A"
                                : "Sorted by name Z to A, click to sort A to Z"
                        }
                    />
                </div>
            </div>

            {isLoading && <Loader label="Loading employees..." />}
            {error && (
                <p className="py-12 text-center text-error">{error.message}</p>
            )}
            {employeesPage && (
                <>
                    <EmployeeList employees={employeesPage.content} />
                    <Pagination
                        className="mt-8"
                        currentPage={page}
                        totalPages={employeesPage.page.totalPages}
                        onPageChange={handlePageChange}
                    />
                </>
            )}
        </div>
    );
};

export default EmployeesPage;
