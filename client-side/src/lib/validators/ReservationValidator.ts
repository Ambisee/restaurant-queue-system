import type { Reservation } from '@/schema/Reservation';
import type { Errors, Validator } from './Validator';
import { ReservationSchema } from '@/schema/Reservation';

class ReservationValidator implements Validator<Reservation> {
  validate(data: Reservation) {
    const errors: Errors<Reservation> = {};

    const result = ReservationSchema.safeParse(data, {
      reportInput: true,
    });

    if (result.success) {
      return null;
    }

    for (const issue of result.error.issues) {
      if (issue.path[0] !== 'status') {
        const key = issue.path[0] as keyof typeof errors;
        errors[key] = {
          code: issue.code,
          message: issue.message,
          value: issue.input as never,
        };
        continue;
      }

      const statusKey = issue.path[1] as keyof StatusErrorDetail;
      if (errors.status === undefined) {
        errors.status = {};
      }

      errors.status[statusKey] = {
        code: issue.code,
        message: issue.message,
        value: issue.input as never,
      };
    }

    return errors;
  }
}

type StatusErrorDetail = NonNullable<Errors<Reservation>['status']>;

const reservationValidator = new ReservationValidator();
export { reservationValidator, ReservationValidator };
