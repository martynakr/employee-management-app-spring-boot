import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { ApiRequestError } from "../services/api";
import { getEmployee, getEmployees, type GetEmployeesParams } from "../services/employees";

export const employeeKeys = {
    all: ["employees"] as const,
    list: (params: GetEmployeesParams) => [...employeeKeys.all, "list", params] as const,
    detail: (employeeId: string) => [...employeeKeys.all, "detail", employeeId] as const,
};

const isNotFound = (error: Error) => error instanceof ApiRequestError && error.status === 404;

export function useEmployees(params: GetEmployeesParams = {}) {
    return useQuery({
        queryKey: employeeKeys.list(params),
        queryFn: () => getEmployees(params),
        placeholderData: keepPreviousData,
    });
}

export function useEmployee(employeeId: string) {
    return useQuery({
        queryKey: employeeKeys.detail(employeeId),
        queryFn: () => getEmployee(employeeId),
        enabled: Boolean(employeeId),
        retry: (failureCount, error) => !isNotFound(error) && failureCount < 3,
    });
}
