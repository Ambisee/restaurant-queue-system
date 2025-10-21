import { Button } from "@/components/ui/button";
import {
    Card,
    CardDescription,
    CardHeader,
    CardTitle,
} from "@/components/ui/card";
import { Field, FieldError, FieldLabel, FieldSet } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Spinner } from "@/components/ui/spinner";
import {
    ReservationInputData,
    type ReservationInputDataSchema,
} from "@/schema/ReservationInputData";
import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect } from "react";
import {
    Controller,
    useForm,
    type ControllerFieldState,
    type ControllerRenderProps,
} from "react-hook-form";
import { toast } from "sonner";
import { useCreateReservationApi } from "./useCreateReservationApi";
import { useNavigate } from "react-router";

export default function CreateReservationPage() {
    const navigate = useNavigate();
    const api = useCreateReservationApi();

    useEffect(() => {
        document.title = "Create Reservation | MyRestaurant";

        return () => {
            document.title = "MyRestaurant";
        };
    }, []);

    const form = useForm({
        mode: "onChange",
        resolver: zodResolver(ReservationInputData),
        defaultValues: {
            name: "",
            numberOfPeople: NaN,
        },
    });

    const handleCreateReservationSubmission = form.handleSubmit(
        (inputData: ReservationInputDataSchema) =>
            api.requestCreateReservation(inputData)
    );

    useEffect(() => {
        const { data, error } = api.reservationResponseData;
        if (error) {
            toast.error(error.message, { duration: 1500 });
            return;
        }

        if (data) {
            navigate("/detail");
            return;
        }
    }, [navigate, api.reservationResponseData]);

    return (
        <Card className="aspect-[3/4] h-full max-w-[90vw] my-8">
            <CardHeader>
                <CardTitle>Make a Reservation</CardTitle>
                <CardDescription>
                    Enter the required information to make a reservation.
                </CardDescription>
            </CardHeader>
            <form
                id="create-reservation-form"
                onSubmit={handleCreateReservationSubmission}
            >
                <FieldSet className="px-6">
                    <Controller
                        name="name"
                        control={form.control}
                        render={CreateReservationPage.NameField}
                    />
                    <Controller
                        name="numberOfPeople"
                        control={form.control}
                        render={CreateReservationPage.NumberOfPeopleField}
                    />
                    <Field orientation="horizontal">
                        <Button type="submit" form="create-reservation-form">
                            {api.reservationResponseData.isLoading && (
                                <Spinner />
                            )}
                            Submit
                        </Button>
                    </Field>
                </FieldSet>
            </form>
        </Card>
    );
}

CreateReservationPage.NameField = (props: {
    field: ControllerRenderProps<ReservationInputDataSchema>;
    fieldState: ControllerFieldState;
}) => {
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
};

CreateReservationPage.NumberOfPeopleField = (props: {
    field: ControllerRenderProps<ReservationInputDataSchema>;
    fieldState: ControllerFieldState;
}) => {
    const {
        field: { value, onChange, ...restField },
        fieldState,
    } = props;

    return (
        <Field>
            <FieldLabel htmlFor="number-of-people">Number of people</FieldLabel>
            <Input
                {...restField}
                value={value?.toString()}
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
};
