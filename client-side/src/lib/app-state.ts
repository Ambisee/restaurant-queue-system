import { create } from 'zustand';
import type { Reservation } from '@/schema/Reservation';
import type { Nullable } from './utils';
import type { Dispatch, ReactNode, SetStateAction } from 'react';

export interface AppState {
  reservation: Nullable<Reservation>;
  setReservation: Dispatch<SetStateAction<AppState['reservation']>>;

  openDialog: boolean;
  setOpenDialog: Dispatch<SetStateAction<AppState['openDialog']>>;

  dialogContent: Nullable<ReactNode>;
  setDialogContent: Dispatch<SetStateAction<AppState['dialogContent']>>;
}

function isFunction<T>(value: any): value is Exclude<SetStateAction<T>, T> {
  return typeof value === 'function';
}

export const useAppState = create<AppState>()((set) => ({
  reservation: null,
  setReservation: (value) =>
    set((state) => ({
      reservation: isFunction<AppState['reservation']>(value)
        ? value(state.reservation)
        : value,
    })),

  openDialog: false,
  setOpenDialog: (value) =>
    set((state) => ({
      openDialog: isFunction<AppState['openDialog']>(value)
        ? value(state.openDialog)
        : value,
    })),

  dialogContent: null,
  setDialogContent: (value) =>
    set((state) => ({
      dialogContent: isFunction<AppState['dialogContent']>(value)
        ? value(state.dialogContent)
        : value,
    })),
}));
