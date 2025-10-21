import {
    ReservationInputData,
    type ReservationInputDataSchema,
} from "@/schema/ReservationInputData";
import type { Errors, Validator } from "./Validator";

class ReservationInputValidator
    implements Validator<ReservationInputDataSchema>
{
    validate(data: ReservationInputDataSchema) {
        const errors: Errors<ReservationInputDataSchema> = {};

        const result = ReservationInputData.safeParse(data, {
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

const validator = new ReservationInputValidator();
export default validator as ReservationInputValidator;
