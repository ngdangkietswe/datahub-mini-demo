create table datasets
(
    id          serial primary key,
    name        text unique,
    owner       text,
    description text,
    created_at  timestamptz default now()
);

create table dataset_schema
(
    id         serial primary key,
    dataset_id serial references datasets (id) on delete cascade,
    field_name text,
    field_type text
);

create table dataset_linage
(
    id               serial primary key,
    dataset_id       serial references datasets (id) on delete cascade,
    upstream_dataset text
);