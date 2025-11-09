import { z } from 'zod';

const REGEX_NAME = /^[A-Za-z]+$/;
const MIN_LENGTH_NAME = 3;

const ERROR_NUMBER_OF_PEOPLE_REQUIRED =
  'Please enter the number of people to reserve for.';

export const ReservationInputDataSchema = z.object({
  name: z
    .string({
      error: 'Please enter a valid name',
    })
    .min(MIN_LENGTH_NAME, {
      error: (issue) => `Please enter at least ${issue.minimum} characters`,
    })
    .regex(REGEX_NAME, {
      error: 'Please only include alphabets (A-Z and a-z)',
    })
    .describe('Name the reservation will be under.'),
  numberOfPeople: z
    .number({ error: ERROR_NUMBER_OF_PEOPLE_REQUIRED })
    .int({ error: ERROR_NUMBER_OF_PEOPLE_REQUIRED })
    .positive({
      error: 'Reservations must include at least 1 person.',
    })
    .describe('Number of people included in the reservation.'),
});

export type ReservationInputData = z.infer<typeof ReservationInputDataSchema>;
