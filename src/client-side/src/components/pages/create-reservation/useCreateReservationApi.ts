import { Logger } from "@/lib/logging";
import {
    ApiAccessClient,
    BadResponseException,
    type ErrorResponse,
} from "@/model/ApiAccessClient";
import ReservationInputValidator from "@/model/ReservationInputValidator";
import type { ReservationSchema } from "@/schema/Reservation";
import type { ReservationInputDataSchema } from "@/schema/ReservationInputData";
import { useState } from "react";

export type RequestData<T> = {
    isLoading: boolean;
    data?: T;
    error?: ErrorResponse;
};

export function useCreateReservationApi() {
    const [reservationResponseData, setReservationResponseData] = useState<
        RequestData<ReservationSchema>
    >({
        isLoading: false,
        data: undefined,
        error: undefined,
    });

    async function requestCreateReservation(
        inputData: ReservationInputDataSchema
    ) {
        setReservationResponseData({
            isLoading: true,
            data: undefined,
            error: undefined,
        });
        const validationResult = ReservationInputValidator.validate(inputData);

        if (validationResult !== null) {
            const errorResponse: ErrorResponse = {
                message: "Invalid input data.",
                errors: {},
            };

            for (const key in validationResult) {
                const k = key as keyof typeof validationResult;
                const detail = validationResult[k];

                if (detail === undefined) continue;
                errorResponse.errors[k] = {
                    rejectedValue: detail.value,
                    message: detail.message,
                };
            }

            setReservationResponseData({
                isLoading: false,
                error: errorResponse,
                data: undefined,
            });
            return;
        }

        try {
            const response = await ApiAccessClient.createNewReservation(
                inputData
            );

            setReservationResponseData({
                isLoading: false,
                data: response,
                error: undefined,
            });
        } catch (e) {
            Logger.error(e);
            if (e instanceof BadResponseException) {
                setReservationResponseData({
                    isLoading: false,
                    data: undefined,
                    error: e.errorResponse,
                });

                return;
            }

            setReservationResponseData({
                isLoading: false,
                data: undefined,
                error: { message: "An unknown error occured." },
            });
        }
    }

    return {
        reservationResponseData,
        requestCreateReservation,
    };
}
