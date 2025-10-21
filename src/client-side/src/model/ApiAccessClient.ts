import { Logger } from "@/lib/logging";
import { Reservation, type ReservationSchema } from "@/schema/Reservation";
import type { ReservationInputDataSchema } from "@/schema/ReservationInputData";

type ErrorResponse =
    | {
          message: string;
          errors: {
              [key: string]: {
                  rejectedValue:
                      | string
                      | string[]
                      | number
                      | number[]
                      | null
                      | undefined;
                  message: string;
              };
          };
      }
    | {
          message: string;
      };

class BadResponseException extends Error {
    public errorResponse: ErrorResponse;

    constructor(message: string, errorResponse: ErrorResponse) {
        super(message);
        this.errorResponse = errorResponse;
    }
}

class ApiAccessClient {
    async createNewReservation(
        inputData: ReservationInputDataSchema
    ): Promise<ReservationSchema> {
        const requestUrl = new URL(
            ApiAccessClient.CREATE_RESERVATION_PATH,
            ApiAccessClient.BASE_URL
        );
        requestUrl.searchParams.set("name", inputData.name);
        requestUrl.searchParams.set(
            "numberOfPeople",
            String(inputData.numberOfPeople)
        );

        const response = await fetch(requestUrl, { method: "POST" });
        const responseData = await response.json();

        if (!response.ok) {
            const errorData = responseData as ErrorResponse;
            throw new BadResponseException(errorData.message, errorData);
        }

        const reservationData = Reservation.safeParse(responseData);
        if (reservationData.success) {
            return reservationData.data;
        }

        Logger.error(reservationData.error.issues);

        return responseData;
    }

    // async getReservationEventStream(id: number) {
    //     // TODO: Implement method
    // }

    private static BASE_URL = "http://localhost:8000";
    private static CREATE_RESERVATION_PATH = "/reservation";
}

const client = new ApiAccessClient();

export type { ErrorResponse };
export { client as ApiAccessClient, BadResponseException };
