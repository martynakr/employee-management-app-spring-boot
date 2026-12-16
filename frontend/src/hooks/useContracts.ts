import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { ApiRequestError } from "../services/api";
import {
    getAllContracts,
    getContract,
    type GetContractsParams,
} from "../services/contracts";

export const contractKeys = {
    all: ["contracts"] as const,
    list: (params: GetContractsParams) => [...contractKeys.all, "list", params] as const,
    detail: (contractId: string) => [...contractKeys.all, "detail", contractId] as const,
};

const isNotFound = (error: Error) => error instanceof ApiRequestError && error.status === 404;

export function useContracts(params: GetContractsParams = {}) {
    return useQuery({
        queryKey: contractKeys.list(params),
        queryFn: () => getAllContracts(params),
        placeholderData: keepPreviousData,
    });
}

export function useContract(contractId: string) {
    return useQuery({
        queryKey: contractKeys.detail(contractId),
        queryFn: () => getContract(contractId),
        enabled: Boolean(contractId),
        retry: (failureCount, error) => !isNotFound(error) && failureCount < 3,
    });
}
