import { BrowserRouter, Route, Routes } from "react-router";
import "./App.css";
import MainLayout from "./layouts/MainLayout";
import EmployeesPage from "./pages/EmployeesPage";
import EmployeePage from "./pages/EmployeePage";
import DashboardPage from "./pages/DashboardPage";
import ContractsPage from "./pages/ContractsPage";
import ContractPage from "./pages/ContractPage";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
const queryClient = new QueryClient();

function App() {
    return (
        <QueryClientProvider client={queryClient}>
            <BrowserRouter>
                <Routes>
                    <Route element={<MainLayout />}>
                        <Route path="/" element={<DashboardPage />} />
                        <Route path="/employees" element={<EmployeesPage />} />
                        <Route
                            path="/employees/:employeeId"
                            element={<EmployeePage />}
                        />
                        <Route path="/contracts" element={<ContractsPage />} />
                        <Route
                            path="/contracts/:contractId"
                            element={<ContractPage />}
                        />
                    </Route>
                </Routes>
            </BrowserRouter>
        </QueryClientProvider>
    );
}

export default App;
