import { z } from "zod";

const REGEX_NAME = /^[A-Za-z]+/;
const MIN_LENGTH_NAME = 3;

const ERROR_NAME_REQUIRED = "Please enter a name.";
const ERROR_NAME_MIN_LENGTH = `Please enter at least ${MIN_LENGTH_NAME} characters.`;
const ERROR_NAME_ONLY_ALPHABETS =
    "Please only include alphabets (A-Z and a-z).";
const ERROR_NUMBER_OF_PEOPLE_REQUIRED =
    "Please enter the number of people to reserve for.";
const ERROR_NUMBER_OF_PEOPLE_MIN_VALUE = "Must have at least 1 person.";

export const ReservationInputData = z.object({
    name: z
        .string({ error: ERROR_NAME_REQUIRED })
        .min(MIN_LENGTH_NAME, {
            error: ERROR_NAME_MIN_LENGTH,
        })
        .regex(REGEX_NAME, {
            error: ERROR_NAME_ONLY_ALPHABETS,
        })
        .describe("Name the reservation will be under."),
    numberOfPeople: z
        .number({ error: ERROR_NUMBER_OF_PEOPLE_REQUIRED })
        .int({ error: ERROR_NUMBER_OF_PEOPLE_REQUIRED })
        .positive({ error: ERROR_NUMBER_OF_PEOPLE_MIN_VALUE })
        .describe("Number of people included in the reservation."),
});

export type ReservationInputDataSchema = z.infer<typeof ReservationInputData>;
