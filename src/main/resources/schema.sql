create table if not exists requests (
    id bigint generated always as identity,
    title varchar not null,
    status varchar not null,
    description varchar,
    primary key (id)
);
