import type { Errors, Validator } from './Validator';
import type { ReservationInputData } from '@/schema/ReservationInputData';
import { ReservationInputDataSchema } from '@/schema/ReservationInputData';

class ReservationInputValidator implements Validator<ReservationInputData> {
  validate(data: ReservationInputData) {
    const errors: Errors<ReservationInputData> = {};

    const result = ReservationInputDataSchema.safeParse(data, {
      reportInput: true,
    });
    if (result.success) {
      return null;
    }

    for (const error of result.error.issues) {
      // Assuming `ReservationInputDataSchema` doesn't have nested objects
      const fieldName = error.path[0] as keyof typeof errors;

      errors[fieldName] = {
        code: error.code,
        message: error.message,
        value: error.input as never,
      };
    }

    return errors;
  }
}

const reservationInputValidator = new ReservationInputValidator();
export { reservationInputValidator, ReservationInputValidator };
