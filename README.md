### Try datahub mini demo

```bash
# 1. Docker compose
docker-compose up -d
```

```bash
# 2. Create kafka topic
kafka-topics --create --topic metadata-events --bootstrap-server localhost:9092
```

```bash
# 3. Postgres Schema
create table datasets
(
    id          serial primary key,
    name        text not null,
    owner       text not null,
    description text,
    schema      jsonb,
    created_at  timestamp default now()
)
```