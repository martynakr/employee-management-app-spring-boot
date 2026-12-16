import { apiRequest, type Page } from "./api";
import type { Employee } from "./employees";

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

export interface ContractSummary extends Contract {
    employee: Employee;
}

export interface GetContractsParams {
    page?: number;
    size?: number;
}

export async function getAllContracts({
    page = 0,
    size = 10,
}: GetContractsParams = {}): Promise<Page<ContractSummary>> {
    const params = new URLSearchParams({
        page: String(page),
        size: String(size),
    });

    try {
        return await apiRequest<Page<ContractSummary>>(`/contracts?${params}`);
    } catch (error) {
        throw new Error("Could not fetch contracts. Please try again later.", {
            cause: error,
        });
    }
}

export function getContract(contractId: string | number) {
    return apiRequest<ContractSummary>(`/contracts/${contractId}`);
}
