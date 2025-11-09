import { zodResolver } from '@hookform/resolvers/zod';
import { createFileRoute, redirect, useNavigate } from '@tanstack/react-router';
import { Controller, useForm } from 'react-hook-form';
import { toast } from 'sonner';
import type { Reservation } from '@/schema/Reservation';
import type { ReservationInputData } from '@/schema/ReservationInputData';
import type {
  ControllerFieldState,
  ControllerRenderProps,
} from 'react-hook-form';
import { Button } from '@/components/ui/button';
import {
  Card,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Field, FieldError, FieldLabel, FieldSet } from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import { Spinner } from '@/components/ui/spinner';
import { useCreateReservationVM } from '@/hooks/useCreateReservationVM';
import { BadResponseError } from '@/lib/api-client';
import { ValidatorError } from '@/lib/validators/Validator';
import { ReservationInputDataSchema } from '@/schema/ReservationInputData';
import { useAppState } from '@/lib/app-state';

export const Route = createFileRoute('/_app-layout/create-reservation')({
  component: CreateReservation,
  beforeLoad: async ({ context }) => {
    const reservation = context.reservation;

    if (reservation !== null) {
      throw redirect({ to: '/reservation-detail', replace: true });
    }

    const hasReservation = await cookieStore.get('reservation-exists');
    if (hasReservation?.value === 'true') {
      throw redirect({ to: '/reservation-detail', replace: true });
    }
  },
  head: () => ({
    meta: [{ title: 'Create Reservation | MyRestaurant' }],
  }),
});

function CreateReservation() {
  const vm = useCreateReservationVM();
  const navigate = useNavigate();
  const setReservation = useAppState((state) => state.setReservation);

  const form = useForm<ReservationInputData>({
    mode: 'onChange',
    resolver: zodResolver(ReservationInputDataSchema),
    defaultValues: {
      name: '',
      numberOfPeople: NaN,
    },
  });

  const showButtonLoading =
    vm.createReservationStatus.pending || vm.createReservationStatus.success;

  const handleFormSubmit = (ev: React.FormEvent<HTMLFormElement>) => {
    ev.preventDefault();
    form.handleSubmit(async (formData) => {
      let reservation: Reservation | undefined;

      try {
        reservation = await vm.createReservation(formData);
        toast.info('Success. Redirecting now...');
      } catch (e) {
        if (e instanceof ValidatorError) {
          toast.error('Validator error', {
            description: e.message,
            position: 'top-center',
          });
        } else if (e instanceof BadResponseError) {
          toast.error('Bad response error', { description: e.message });
        } else if (e instanceof Error) {
          toast.error('Unknown error', { description: String(e) });
        }
        return;
      }

      // TODO: Redirect to /reservation-detail page
      setReservation(reservation);
      await navigate({
        from: '/create-reservation',
        to: '/reservation-detail',
      });
    })();
  };

  return (
    <Card className="card">
      <CardHeader>
        <CardTitle>Make a Reservation</CardTitle>
        <CardDescription>
          Enter the required information to make a reservation.
        </CardDescription>
      </CardHeader>
      <form id="create-reservation-form" onSubmit={handleFormSubmit}>
        <FieldSet className="px-6">
          <Controller name="name" control={form.control} render={NameField} />
          <Controller
            name="numberOfPeople"
            control={form.control}
            render={NumberOfPeopleField}
          />
          <Field orientation="horizontal">
            <Button
              type="submit"
              form="create-reservation-form"
              disabled={showButtonLoading}
            >
              Submit
              {showButtonLoading && <Spinner />}
            </Button>
          </Field>
        </FieldSet>
      </form>
    </Card>
  );
}

function NameField(props: {
  field: ControllerRenderProps<ReservationInputData>;
  fieldState: ControllerFieldState;
}) {
  const { field, fieldState } = props;

  return (
    <Field>
      <FieldLabel htmlFor="name">Name</FieldLabel>
      <Input
        id="name"
        type="text"
        aria-invalid={fieldState.invalid}
        {...field}
      />
      {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
    </Field>
  );
}

function NumberOfPeopleField(props: {
  field: ControllerRenderProps<ReservationInputData>;
  fieldState: ControllerFieldState;
}) {
  const {
    field: { value, onChange, ...restField },
    fieldState,
  } = props;

  return (
    <Field>
      <FieldLabel htmlFor="number-of-people">Number of people</FieldLabel>
      <Input
        {...restField}
        value={isNaN(Number(value)) ? '' : value.toString()}
        onChange={(e) => {
          onChange(Number.parseInt(e.target.value));
        }}
        id="number-of-people"
        type="number"
        aria-invalid={fieldState.invalid}
      />
      {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
    </Field>
  );
}
