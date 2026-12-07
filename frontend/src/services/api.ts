export type SortDirection = "asc" | "desc";

export interface Page<T> {
    content: T[];
    page: {
        size: number;
        number: number;
        totalElements: number;
        totalPages: number;
    };
}

interface ApiErrorBody {
    status: number;
    message: string;
    path: string;
    details?: Record<string, string[]> | null;
}

export class ApiRequestError extends Error {
    status: number;
    details?: Record<string, string[]>;

    constructor(status: number, message: string, details?: Record<string, string[]>) {
        super(message);
        this.name = "ApiRequestError";
        this.status = status;
        this.details = details;
    }
}

const API_BASE_URL = import.meta.env.VITE_API_URL;

export async function apiRequest<T>(path: string, init: RequestInit = {}): Promise<T> {
    const headers = new Headers(init.headers);
    if (init.body && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }

    const response = await fetch(`${API_BASE_URL}${path}`, { ...init, headers });

    if (!response.ok) {
        const body: ApiErrorBody | null = await response.json().catch(() => null);
        throw new ApiRequestError(
            response.status,
            body?.message ?? `Request failed with status ${response.status}`,
            body?.details ?? undefined,
        );
    }

    if (response.status === 204) {
        return undefined as T;
    }

    return response.json() as Promise<T>;
}
