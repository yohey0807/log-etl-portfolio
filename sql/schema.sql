create table event_logs (
    id bigserial primary key,
    event_time timestamp not null,
    level varchar(20) not null,
    message text not null,
    source varchar(100)
);
