import { useMutation } from '@tanstack/react-query';
import type { Reservation } from '@/schema/Reservation';
import type { ReservationInputData } from '@/schema/ReservationInputData';
import { BadResponseError, apiClient } from '@/lib/api-client';
import { Logger } from '@/lib/logging';
import { reservationInputValidator } from '@/lib/validators/ReservationInputValidator';
import { reservationValidator } from '@/lib/validators/ReservationValidator';
import { ValidatorError } from '@/lib/validators/Validator';

export const CREATE_RESERVATION_MKEY = ['create-reservation'];

export function useCreateReservationVM() {
  const hookName = useCreateReservationVM.name;

  const createReservationMutation = useMutation({
    mutationKey: CREATE_RESERVATION_MKEY,
    mutationFn: async (inputData: ReservationInputData) => {
      const funcName = `${hookName}.createReservation`;

      let errors = reservationInputValidator.validate(inputData);
      if (errors !== null) {
        // TODO: Process the validation error
        throw new ValidatorError('Validation error', errors);
      }

      let reservation: Reservation;

      try {
        reservation = await apiClient.createNewReservation(inputData);
        errors = reservationValidator.validate(reservation);

        if (errors !== null) {
          Logger.error(funcName, `Unexpected data format for Reservation`);
          throw new ValidatorError('Unexpected data format.', errors);
        }
      } catch (e) {
        if (e instanceof BadResponseError) {
          // TODO: Process the response error
          Logger.error(funcName, `Error response received: ${e}`);
          throw e;
        }

        if (e instanceof Error) {
          Logger.error(funcName, `Unexpected error: ${e}`);
          throw e;
        }

        throw Error(`Unexpected error object thrown: ${e}`);
      }

      return reservation;
    },
  });

  const createReservation = (inputData: ReservationInputData) =>
    createReservationMutation.mutateAsync(inputData);
  const createReservationStatus = {
    idle: createReservationMutation.isIdle,
    error: createReservationMutation.error,
    pending: createReservationMutation.isPending,
    success: createReservationMutation.isSuccess,
  };

  return {
    createReservation,
    createReservationStatus,
  };
}
