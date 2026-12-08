import { apiRequest, type Page, type SortDirection } from "./api";

export type ContractType = "PERMANENT" | "CONTRACT";
export type EmploymentBasis = "FULL_TIME" | "PART_TIME";

export interface Contract {
    id: number;
    startDate: string;
    endDate: string | null;
    contractType: ContractType;
    employmentBasis: EmploymentBasis;
    hoursPerWeek: number;
    salary: number;
    expiringSoon: boolean;
}

export interface Employee {
    id: number;
    firstName: string;
    lastName: string;
    personalEmail: string;
    workEmail: string;
}

export interface EmployeeDetails extends Employee {
    contracts: Contract[];
}

export interface GetEmployeesParams {
    search?: string;
    page?: number;
    size?: number;
    sort?: SortDirection;
}

export async function getEmployees({ search, page = 0, size = 10, sort }: GetEmployeesParams = {}) {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (search) params.set("search", search);
    if (sort) {
        params.append("sort", `firstName,${sort}`);
        params.append("sort", `lastName,${sort}`);
    }

    try {
        return await apiRequest<Page<Employee>>(`/employees?${params}`);
    } catch (error) {
        throw new Error("Could not fetch employees. Please try again later.", { cause: error });
    }
}

export function getEmployee(employeeId: string | number) {
    return apiRequest<EmployeeDetails>(`/employees/${employeeId}`);
}
