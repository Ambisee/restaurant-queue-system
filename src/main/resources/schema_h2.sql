-- Reservation
create table reservation(
    id long auto_increment primary key,
    created_at timestamp not null,
    name varchar(255) not null,
    number_of_people int not null
);

-- ReservationStatus
create table reservation_status(
    reservation long not null unique,
    type varchar(255) not null,
    `table` long unique,

    constraint fk_reservation_status_to_reservation
        foreign key (reservation)
        references reservation (id)
        on delete cascade
);

-- Table
create table `table`(
    id long auto_increment primary key,
    reservation long unique,
    table_number int unique not null,
    number_of_seats int not null,
    status varchar(255) not null,

    constraint fk_table_to_reservation
        foreign key (reservation)
        references reservation_status (reservation)
        on delete set null
);
