import { useEmployees } from "../hooks/useEmployees";
import H1 from "../components/typography/H1/H1";
import EmployeeList from "../components/EmployeeList/EmployeeList";
import { useState } from "react";
import Searchbar from "../components/Form/Searchbar/Searchbar";
import Loader from "../components/Loader/Loader";

const EmployeesPage = () => {
    const [search, setSearch] = useState("");
    const { data: employeesPage, isLoading, error } = useEmployees({ search });

    return (
        <div>
            <div className="flex items-center justify-between">
                <H1>Employees</H1>
                <Searchbar onSearch={setSearch} label="Search for employees" />
            </div>

            {isLoading && <Loader label="Loading employees..." />}
            {error && (
                <p className="py-12 text-center text-error">{error.message}</p>
            )}
            {employeesPage && <EmployeeList employees={employeesPage.content} />}
        </div>
    );
};

export default EmployeesPage;
