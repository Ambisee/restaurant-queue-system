import { Logger } from './logging';
import type { Reservation } from '@/schema/Reservation';
import type { ReservationInputData } from '@/schema/ReservationInputData';
import type { ZodSafeParseError } from 'zod';
import { ReservationSchema } from '@/schema/Reservation';

class ApiAccessClient {
  public async createNewReservation(
    inputData: ReservationInputData,
  ): Promise<Reservation> {
    const funcName = `${ApiAccessClient.CLASS_NAME}.createNewReservation`;

    const requestUrl = new URL(
      ApiAccessClient.RESERVATION_RESOURCE_PATH,
      ApiAccessClient.BASE_URL,
    );
    requestUrl.searchParams.set('name', inputData.name);
    requestUrl.searchParams.set(
      'numberOfPeople',
      String(inputData.numberOfPeople),
    );

    const response = await fetch(requestUrl, { method: 'POST' });
    const responseData = await response.json();

    if (!response.ok) {
      const errorData = responseData as ErrorResponse;
      throw new BadResponseError(errorData.message, errorData);
    }

    const reservationData = ReservationSchema.safeParse(responseData);
    if (!reservationData.success) {
      Logger.error(funcName, reservationData.error.issues.toString());
      throw this.getParsingErrorResponse(reservationData);
    }

    return reservationData.data;
  }

  public async getReservation(): Promise<Reservation> {
    const funcName = `${ApiAccessClient.CLASS_NAME}.getReservation`;

    const requestUrl = new URL(
      ApiAccessClient.RESERVATION_RESOURCE_PATH,
      ApiAccessClient.BASE_URL,
    );

    const response = await fetch(requestUrl, { credentials: 'same-origin' });
    const responseData = await response.json();

    if (!response.ok) {
      const errorData = responseData as ErrorResponse;
      throw new BadResponseError(errorData.message, errorData);
    }

    const reservationData = ReservationSchema.safeParse(responseData);
    if (!reservationData.success) {
      Logger.error(funcName, reservationData.error.issues.toString());
      throw this.getParsingErrorResponse(reservationData);
    }

    return reservationData.data;
  }

  async getReservationEventStream(): Promise<EventSource> {
    const funcName = `${ApiAccessClient.CLASS_NAME}.getReservationEventStream`;

    const requestUrl = new URL(
      ApiAccessClient.RESERVATION_EVENT_RESOURCE_PATH,
      ApiAccessClient.BASE_URL,
    );

    const eventSource = new Promise<EventSource>((resolve, reject) => {
      const evSource = new EventSource(requestUrl, { withCredentials: true });

      evSource.onopen = (e) => {
        Logger.info(funcName, `Connection open for 2: ${e} `);
        resolve(evSource);
      };
      evSource.onerror = () => {
        reject(new EventSourceError(evSource));
      };
    });

    return await eventSource;
  }

  private getParsingErrorResponse<T>(
    errorResult: ZodSafeParseError<T>,
  ): BadResponseError {
    const errorResponse: ErrorResponse = {
      message: 'Failed to parse response data.',
      errors: {},
    };

    for (const issue of errorResult.error.issues) {
      errorResponse.errors[issue.path.join('.')] = {
        rejectedValue: issue.input as never,
        message: issue.message,
      };
    }

    return new BadResponseError(errorResponse.message, errorResponse);
  }

  // TODO: Replace hardcoded value with environment variables
  private static BASE_URL =
    import.meta.env.VITE_SERVER_HOST && import.meta.env.VITE_SERVER_PORT
      ? `${import.meta.env.VITE_SERVER_HOST}:${import.meta.env.VITE_SERVER_PORT}`
      : 'http://localhost:8080';

  private static RESOURCE_PATH = '/api/public';
  private static RESERVATION_RESOURCE_PATH = `${this.RESOURCE_PATH}/reservation`;
  private static RESERVATION_EVENT_RESOURCE_PATH = `${this.RESOURCE_PATH}/reservation/stream`;

  private static CLASS_NAME = 'ApiAccessClient';
}

class BadResponseError extends Error {
  public errorResponse: ErrorResponse;

  constructor(message: string, errorResponse: ErrorResponse) {
    super(message);
    this.errorResponse = errorResponse;
  }
}

class EventSourceError extends Error {
  constructor(eventSource: EventSource) {
    super(`Failed to open an EventSource: ${eventSource.url}`);
  }
}

type ResponseValue =
  | string
  | Array<string>
  | number
  | Array<number>
  | null
  | undefined;

type ErrorResponse =
  | {
      message: string;
      errors: {
        [key: string]: {
          rejectedValue: ResponseValue;
          message: string;
        };
      };
    }
  | { message: string };

const apiClient = new ApiAccessClient();

export { ApiAccessClient, apiClient, BadResponseError, EventSourceError };
export type { ErrorResponse };
