import z from 'zod';

const MIN_VALUE_NUMBER_OF_PEOPLE = 1;

export const ReservationSchema = z.object({
  id: z.number().int().optional(),
  name: z.string(),
  numberOfPeople: z.coerce.number().int().min(MIN_VALUE_NUMBER_OF_PEOPLE),
  status: z.object({
    type: z.string(),
    table: z.coerce.number().nullable(),
  }),
  position: z.coerce.number().int().optional(),
});

export type Reservation = z.infer<typeof ReservationSchema>;
