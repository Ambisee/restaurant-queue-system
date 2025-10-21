import type { ReservationSchema } from "@/schema/Reservation";
import { create } from "zustand";

interface AppState {
    reservation: ReservationSchema | null;
    setReservation: (value: ReservationSchema | null) => void;
}

export const useAppState = create<AppState>()((set) => ({
    reservation: null,
    setReservation: (value) => set(() => ({ reservation: value })),
}));
