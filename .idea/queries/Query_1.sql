set search_path to metadata;

create table datasets
(
    id          serial primary key,
    name        text not null,
    owner       text not null,
    description text,
    schema      jsonb,
    created_at  timestamp default now()
)