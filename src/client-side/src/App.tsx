import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import type { ReactNode } from "react";
import { BrowserRouter, Route, Routes } from "react-router";
import AppLayout from "./components/layouts/AppLayout";
import CreateReservationPage from "./components/pages/create-reservation/CreateReservationPage";
import { ThemeProvider } from "./components/theme-provider";
import { Toaster } from "./components/ui/sonner";
import ReservationDetailPage from "./components/pages/reservation-detail/ReservationDetailPage";

const queryClient = new QueryClient();
const dependencies = [
    (children: ReactNode) => (
        <ThemeProvider defaultTheme="dark" storageKey="vite-ui-theme">
            {children}
        </ThemeProvider>
    ),
    (children: ReactNode) => (
        <QueryClientProvider client={queryClient}>
            {children}
        </QueryClientProvider>
    ),
];

function DependencyInjector(props: {
    children: ReactNode;
    dependencies: ((children: ReactNode) => ReactNode)[];
}) {
    let wrappedComponent = props.children;
    for (const dependency of dependencies) {
        wrappedComponent = dependency(wrappedComponent);
    }

    return wrappedComponent;
}

export default function App() {
    return (
        <DependencyInjector dependencies={dependencies}>
            <BrowserRouter>
                <Routes>
                    <Route element={<AppLayout />}>
                        <Route
                            path="/"
                            index
                            element={<CreateReservationPage />}
                        />
                        <Route
                            path="/detail"
                            element={<ReservationDetailPage />}
                        />
                    </Route>
                </Routes>
            </BrowserRouter>
            <Toaster />
        </DependencyInjector>
    );
}
