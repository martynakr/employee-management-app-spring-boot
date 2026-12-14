import { apiRequest, type Page } from "./api";

export type ContractType = "PERMANENT" | "CONTRACT";
export type EmploymentBasis = "FULL_TIME" | "PART_TIME";

export interface Department {
    id: number;
    name: string;
}

export interface Contract {
    id: number;
    department: Department;
    role: string;
    startDate: string;
    endDate: string | null;
    contractType: ContractType;
    employmentBasis: EmploymentBasis;
    hoursPerWeek: number;
    salary: number;
    active: boolean;
    expiringSoon: boolean;
}

export async function getAllContracts({
    page = 0,
    size = 10,
}): Promise<Page<Contract>> {
    const params = new URLSearchParams({
        page: String(page),
        size: String(size),
    });

    try {
        return apiRequest<Page<Contract>>(`/contracts?${params}`);
    } catch (error) {
        throw new Error("Could not fetch contracts. Please try again later.", {
            cause: error,
        });
    }
}
