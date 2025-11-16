import { createFileRoute, redirect } from '@tanstack/react-router';
import {
  BellIcon,
  CheckIcon,
  MoreVerticalIcon,
  PencilIcon,
  XIcon,
} from 'lucide-react';
import { useEffect } from 'react';
import { twMerge } from 'tailwind-merge';
import type { Reservation } from '@/schema/Reservation';
import { Button } from '@/components/ui/button';
import { Card, CardContent } from '@/components/ui/card';
import {
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Item,
  ItemContent,
  ItemDescription,
  ItemTitle,
} from '@/components/ui/item';
import { Separator } from '@/components/ui/separator';
import { Spinner } from '@/components/ui/spinner';
import {
  Tooltip,
  TooltipContent,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import { useReservationDetailVM } from '@/hooks/useReservationDetailVM';
import { BadResponseError, apiClient } from '@/lib/api-client';
import { useAppState } from '@/lib/app-state';
import { Logger } from '@/lib/logging';
import { removeCookie } from '@/lib/utils';
import { FEATURE_FLAG_WEB_NOTIFICATIONS } from '@/lib/feature-flag';

const TAG = 'ReservationDetail';

export const Route = createFileRoute('/_app-layout/reservation-detail')({
  component: ReservationDetail,
  head: () => ({
    meta: [{ title: 'Reservation Detail | MyRestaurant' }],
  }),
  beforeLoad: async ({ context }) => {
    // TODO: Add a debug flag to skip checking for reservation data

    const appStateReservation = context.reservation;
    const setAppStateReservation = context.setReservation;

    if (appStateReservation !== null) {
      return;
    }

    const hasReservation = await cookieStore.get('reservation-exists');
    if (!hasReservation) {
      throw redirect({ to: '/create-reservation', replace: true });
    }

    let reservation: Reservation;
    try {
      reservation = await apiClient.getReservation();
    } catch (e) {
      if (e instanceof BadResponseError) {
        Logger.error(`${TAG}.beforeLoad`, `BadResponseError: ${e}`);
      } else if (e instanceof Error) {
        Logger.error(`${TAG}.beforeLod`, `Unknown Error: ${e}`);
      }

      await removeCookie('reservation-exists');
      await removeCookie('reservation-id');

      throw redirect({ to: '/create-reservation', replace: true });
    }

    setAppStateReservation(reservation);
  },
});

function ReservationDetail() {
  const vm = useReservationDetailVM();
  const setOpenDialog = useAppState((state) => state.setOpenDialog);
  const setDialogContent = useAppState((state) => state.setDialogContent);
  const reservation = useAppState((state) => state.reservation);

  useEffect(() => {
    if (vm.setupSseListenerStatus.loading) {
      return;
    }

    Logger.debug(TAG, 'Initial request for notification permissions...');
    if (!('Notification' in window)) {
      Logger.debug(TAG, 'Notifications not supported by browser.');
      return;
    } else if (!FEATURE_FLAG_WEB_NOTIFICATIONS) {
      Logger.debug(TAG, 'Notifications are disabled.');
      return;
    }

    const notificationStatus = Notification.permission;
    if (notificationStatus === 'denied' || notificationStatus === 'granted') {
      Logger.debug(
        TAG,
        `Notifications permissions already set by user: ${notificationStatus}`,
      );
      return;
    }

    const openRequestPermissionDialogId = setTimeout(() => {
      setDialogContent(<RequestNotificationRationaleDialog />);
      setOpenDialog(true);
    }, 500);

    return () => {
      clearTimeout(openRequestPermissionDialogId);
    };
  }, [vm.setupSseListenerStatus.loading]);

  return (
    <Card className="card">
      <CardContent className="h-full flex flex-col relative">
        <div className="h-full flex flex-col justify-center items-center py-8 relative">
          <Toolbar className="absolute top-0 right-0" />
          <Header />
        </div>
        <Separator className="border my-4" />
        <div className="flex justify-between items-center">
          <h3>Reservation Detail</h3>
          <Button size="icon" variant="ghost">
            <PencilIcon />
          </Button>
        </div>
        <Item className="px-0">
          <ItemContent>
            <ItemTitle>Name</ItemTitle>
            <ItemDescription>{reservation?.name ?? '-'}</ItemDescription>
          </ItemContent>
        </Item>
        <Item className="px-0">
          <ItemContent>
            <ItemTitle>Number of People</ItemTitle>
            <ItemDescription>
              {reservation?.numberOfPeople ?? '-'}
            </ItemDescription>
          </ItemContent>
        </Item>
      </CardContent>
    </Card>
  );
}

function Toolbar(props: { className?: string }) {
  return (
    <DropdownMenu>
      <div
        className={twMerge('w-full flex justify-end gap-2', props.className)}
      >
        {FEATURE_FLAG_WEB_NOTIFICATIONS && <NotificationBadge />}
        <DropdownMenuTrigger asChild>
          <Button variant="outline" size="icon-sm">
            <MoreVerticalIcon />
          </Button>
        </DropdownMenuTrigger>
      </div>

      <DropdownMenuContent className="w-40" align="end">
        <DropdownMenuItem className="text-destructive">
          Cancel Reservation
        </DropdownMenuItem>
      </DropdownMenuContent>
    </DropdownMenu>
  );
}

function NotificationBadge() {
  const setDialogContent = useAppState((state) => state.setDialogContent);

  const isNotificationsSupported = 'Notification' in window;

  const NotificationIcon = () => {
    if (!isNotificationsSupported) {
      return;
    }

    switch (Notification.permission) {
      case 'default':
        return;
      case 'denied':
        return <XIcon className="stroke-red-600" />;
      case 'granted':
        return <CheckIcon className="stroke-green-600" />;
    }
  };

  const TooltipText = () => {
    let text: string | null = null;
    if (!isNotificationsSupported) {
      text = 'Notifications are not supported on your browser';
    }

    if (text === null) {
      switch (Notification.permission) {
        case 'granted':
          text = 'Notifications are enabled';
          break;
        case 'denied':
          text = 'Notifications are disabled';
          break;
        case 'default':
        default:
          text = 'Press to enable notifications';
          break;
      }
    }

    return <p>{text}</p>;
  };

  return (
    <Tooltip>
      <DialogTrigger asChild>
        <TooltipTrigger asChild>
          <Button
            disabled={!isNotificationsSupported}
            variant="outline"
            size="sm"
            onClick={() => {
              if (Notification.permission === 'default')
                setDialogContent(<RequestNotificationRationaleDialog />);
            }}
          >
            <BellIcon />
            <NotificationIcon />
          </Button>
        </TooltipTrigger>
      </DialogTrigger>
      <TooltipContent align="center" side="bottom">
        <TooltipText />
      </TooltipContent>
    </Tooltip>
  );
}

function Header() {
  const vm = useReservationDetailVM();
  const reservation = useAppState((state) => state.reservation);

  if (vm.setupSseListenerStatus.loading) {
    return <Spinner />;
  }

  if (reservation?.status.type === vm.EVENT_TYPE_FRONT_OF_QUEUE) {
    return (
      <>
        <h2 className="text-center">Next In Line</h2>
        <span className="text-sm text-muted-foreground whitespace-break-spaces text-center">
          Please wait for a staff to call your reservation.
        </span>
      </>
    );
  }

  if (reservation?.status.type === vm.EVENT_TYPE_CALLED) {
    return (
      <>
        <h2 className="text-center">Calling...</h2>
        <span className="text-sm text-muted-foreground whitespace-break-spaces text-center">
          Please approach our staff to be guided to your table.
        </span>
      </>
    );
  }

  if (reservation?.position === undefined) {
    return (
      <>
        <h3 className="text-destructive text-center">
          Unable to get the reservation's queue position
        </h3>
      </>
    );
  }

  return (
    <>
      <span className="text-muted-foreground">Your queue position is:</span>
      <h2>{reservation.position}</h2>
    </>
  );
}

function RequestNotificationRationaleDialog() {
  const setOpenDialog = useAppState((state) => state.setOpenDialog);
  const setDialogContent = useAppState((state) => state.setDialogContent);
  const {
    requestNotificationPermissionMutation,
    requestNotificationPermissionStatus,
  } = useReservationDetailVM();

  const isRequestingNotification = requestNotificationPermissionStatus.pending;

  const onClose = (e: Event) => {
    if (isRequestingNotification) {
      e.preventDefault();
    }
  };

  return (
    <DialogContent
      onInteractOutside={onClose}
      onEscapeKeyDown={onClose}
      onPointerDownOutside={onClose}
      showCloseButton={false}
    >
      <DialogHeader>
        <DialogTitle>Enable Notifications</DialogTitle>
        <DialogDescription>
          Enable notifications to receive alerts for when your reservation has
          been called by a staff.
        </DialogDescription>
      </DialogHeader>
      <DialogFooter>
        <DialogClose asChild>
          <Button variant="outline" disabled={isRequestingNotification}>
            Cancel
          </Button>
        </DialogClose>
        <Button
          disabled={isRequestingNotification}
          onClick={async () => {
            try {
              await requestNotificationPermissionMutation.mutateAsync();
            } finally {
              setOpenDialog(false);
              setDialogContent(null);
            }
          }}
        >
          {isRequestingNotification ? <Spinner /> : 'Proceed'}
        </Button>
      </DialogFooter>
    </DialogContent>
  );
}

function ConfirmCancelReservationDialog() {}

function EditReservationInfoDialog() {}
