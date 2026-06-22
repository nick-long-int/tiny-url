CREATE TABLE IF NOT EXISTS urls(
  id serial primary key,
  surce_url varchar(255) unique not null,
  short_url varchar(255) unique not null,
  alias varchar(255) unique not null,
  ttl timestamp
);