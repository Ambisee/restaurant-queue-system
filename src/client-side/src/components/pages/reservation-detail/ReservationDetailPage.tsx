import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import {
    Item,
    ItemContent,
    ItemDescription,
    ItemTitle,
} from "@/components/ui/item";
import {
    DropdownMenu,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Separator } from "@/components/ui/separator";
import {
    BellIcon,
    CheckIcon,
    MoreVerticalIcon,
    PencilIcon,
} from "lucide-react";
import { twMerge } from "tailwind-merge";
import {
    Tooltip,
    TooltipContent,
    TooltipTrigger,
} from "@/components/ui/tooltip";
import { useEffect } from "react";
import { useReservationDetailApi } from "./useReservationDetailApi";

export default function ReservationDetailPage() {
    const api = useReservationDetailApi();

    useEffect(() => {
        document.title = "Reservation Detail | MyRestaurant";

        return () => {
            document.title = "MyRestaurant";
        };
    }, []);

    return (
        <Card className="aspect-[3/4] h-full max-w-[90vw] my-8">
            <CardContent className="h-full flex flex-col relative">
                <div className="h-full flex flex-col justify-center items-center py-8 relative">
                    <ReservationDetailPage.Toolbar className="absolute top-0 right-0" />
                    <span className="text-muted-foreground">
                        Your queue position is:
                    </span>
                    <h1>14</h1>
                </div>
                <Separator className="border-[1px] my-4" />
                <div className="flex justify-between items-center">
                    <h3>Reservation Detail</h3>
                    <Button size="icon" variant="ghost">
                        <PencilIcon />
                    </Button>
                </div>
                <Item className="px-0">
                    <ItemContent>
                        <ItemTitle>Name</ItemTitle>
                        <ItemDescription>Lorem mispu</ItemDescription>
                    </ItemContent>
                </Item>
                <Item className="px-0">
                    <ItemContent>
                        <ItemTitle>Number of People</ItemTitle>
                        <ItemDescription>0</ItemDescription>
                    </ItemContent>
                </Item>
            </CardContent>
        </Card>
    );
}

ReservationDetailPage.Toolbar = (props: { className?: string }) => {
    return (
        <DropdownMenu>
            <div
                className={twMerge(
                    "w-full flex justify-end gap-2",
                    props.className
                )}
            >
                <Tooltip>
                    <TooltipTrigger asChild>
                        <Button variant="outline" size="sm">
                            <BellIcon />
                            <CheckIcon className="stroke-green-600" />
                        </Button>
                    </TooltipTrigger>
                    <TooltipContent align="center" side="bottom">
                        <p>Notifications are enabled</p>
                    </TooltipContent>
                </Tooltip>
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
};
