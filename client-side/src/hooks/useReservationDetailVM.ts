import { useMutation, useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/api-client';
import { useAppState } from '@/lib/app-state';
import { Logger } from '@/lib/logging';
import { FEATURE_FLAG_WEB_NOTIFICATIONS } from '@/lib/feature-flag';

export const SETUP_SSE_LISTENER_QKEY = ['setup-sse-listener'];
export const REQUEST_NOTIFICATION_PERMISSION_MKEY = ['request-notification'];

const EVENT_TYPE_CREATED = 'Created';
const EVENT_TYPE_POSITION_CHANGE = 'PositionChange';
const EVENT_TYPE_FRONT_OF_QUEUE = 'FrontOfQueue';
const EVENT_TYPE_CALLED = 'Called';
const EVENT_TYPE_CANCELLED = 'Cancelled';

export function useReservationDetailVM() {
  const setReservation = useAppState((state) => state.setReservation);

  const setupSseListenerQuery = useQuery({
    queryKey: SETUP_SSE_LISTENER_QKEY,
    queryFn: async () => {
      const TAG = 'SseListener';
      const eventSource = await apiClient.getReservationEventStream();

      /** Events */
      eventSource.addEventListener(EVENT_TYPE_CREATED, (ev) => {
        const data = JSON.parse(ev.data);
        Logger.debug(TAG, `EventType: ${EVENT_TYPE_CREATED}, Data: ${ev.data}`);
        if (
          data?.position === 0 ||
          data?.reservation?.status?.type === 'FrontOfQueue'
        ) {
          Logger.debug(
            TAG,
            `EventType: ${EVENT_TYPE_POSITION_CHANGE}, Position value is 0`,
          );
          return;
        }

        setReservation((current) => {
          if (current === null) {
            // TODO: Verify that the incoming data format is as expected
            return {
              ...data.reservation,
              position: data.position,
            };
          }

          return { ...current, position: data.position };
        });
      });
      eventSource.addEventListener(EVENT_TYPE_POSITION_CHANGE, (ev) => {
        const data = JSON.parse(ev.data);
        Logger.debug(
          TAG,
          `EventType: ${EVENT_TYPE_POSITION_CHANGE}, Data: ${ev.data}`,
        );

        if (data.position === 0) {
          Logger.debug(
            TAG,
            `EventType: ${EVENT_TYPE_POSITION_CHANGE}, Position value is 0`,
          );
          return;
        }

        setReservation((current) => {
          if (current === null) {
            // TODO: Verify that the incoming data format is as expected
            return {
              ...data.reservation,
              position: data.position,
            };
          }

          return { ...current, position: data.position };
        });
      });
      eventSource.addEventListener(EVENT_TYPE_FRONT_OF_QUEUE, (ev) => {
        const data = JSON.parse(ev.data);
        Logger.debug(
          TAG,
          `EventType: ${EVENT_TYPE_FRONT_OF_QUEUE}, Data: ${ev.data}`,
        );

        setReservation((current) => {
          if (current === null) {
            // TODO: Verify that the incoming data format is as expected
            return {
              ...data.reservation,
              position: data.position,
            };
          }

          const newValue = { ...current };
          newValue.position = data.position;
          newValue.status.type = EVENT_TYPE_FRONT_OF_QUEUE;

          return newValue;
        });
      });
      eventSource.addEventListener(EVENT_TYPE_CALLED, (ev) => {
        const data = JSON.parse(ev.data);
        Logger.debug(TAG, `EventType: ${EVENT_TYPE_CALLED}, Data: ${ev.data}`);

        setReservation((current) => {
          if (current === null) {
            // TODO: Verify that the incoming data format is as expected
            return {
              ...data.reservation,
              position: data.position,
            };
          }

          const newValue = { ...current };
          newValue.status.type = EVENT_TYPE_CALLED;
          newValue.position = data.position;

          return newValue;
        });
      });
      eventSource.addEventListener(EVENT_TYPE_CANCELLED, (ev) => {
        // TODO: Notify the application to update the UI.
      });

      return eventSource;
    },
    staleTime: Infinity,
  });

  const requestNotificationPermissionMutation = useMutation({
    mutationKey: REQUEST_NOTIFICATION_PERMISSION_MKEY,
    mutationFn: async () => {
      const TAG = 'requestNotificationPermission';

      if (!FEATURE_FLAG_WEB_NOTIFICATIONS) {
        Logger.debug(TAG, 'Notifications are disabled');
        throw new NotificationErrors.DisabledException();
      }

      if (!('Notification' in window)) {
        Logger.debug(TAG, 'Notification is not supported');
        throw new NotificationErrors.NotSupportedException();
      }
      if (Notification.permission == 'granted') {
        Logger.debug(TAG, `User has already granted notification permissions`);
        throw new NotificationErrors.AlreadyGrantedException();
      }

      const permission = await Notification.requestPermission();
      if (permission === 'default') {
        Logger.debug(TAG, "User didn't select any options");
        throw new NotificationErrors.NoResultException();
      }

      Logger.debug(TAG, `Notification permission state changed: ${permission}`);
      return permission === 'granted';
    },
  });

  const setupSseListenerStatus = {
    error: setupSseListenerQuery.error,
    loading: setupSseListenerQuery.isLoading,
    pending: setupSseListenerQuery.isPending,
    success: setupSseListenerQuery.isSuccess,
  };

  const requestNotificationPermissionStatus = {
    idle: requestNotificationPermissionMutation.isIdle,
    error: requestNotificationPermissionMutation.error,
    pending: requestNotificationPermissionMutation.isPending,
    success: requestNotificationPermissionMutation.isSuccess,
  };

  return {
    EVENT_TYPE_FRONT_OF_QUEUE,
    EVENT_TYPE_POSITION_CHANGE,
    EVENT_TYPE_CALLED,

    setupSseListenerQuery,
    requestNotificationPermissionMutation,
    setupSseListenerStatus,
    requestNotificationPermissionStatus,
  };
}

class NotSupportedException extends Error {
  constructor() {
    super('Notifications are not supported.');
  }
}

class AlreadyGrantedException extends Error {
  constructor() {
    super('User has already granted notification permissions.');
  }
}

class NoResultException extends Error {
  constructor() {
    super('Permission request yields no result.');
  }
}

class DisabledException extends Error {
  constructor() {
    super('Notifications are disabled.');
  }
}

export const NotificationErrors = {
  NotSupportedException,
  NoResultException,
  AlreadyGrantedException,
  DisabledException,
};
