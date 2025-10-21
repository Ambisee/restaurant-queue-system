import { Outlet } from "react-router";

export default function AppLayout() {
    return (
        <div className="h-0 min-h-screen w-screen">
            <div className="size-full px-4 flex flex-col justify-center items-center">
                <Outlet />
            </div>
        </div>
    );
}
