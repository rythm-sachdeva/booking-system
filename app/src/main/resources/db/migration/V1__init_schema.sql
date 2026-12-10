CREATE SCHEMA IF NOT EXISTS flightpricing;
SET search_path TO flightpricing;

CREATE TABLE flightpricing.airport (
    iata_code char(3) PRIMARY KEY CHECK (iata_code ~ '^[A-Z]{3}$'),
    name      text NOT NULL,
    city      text NOT NULL,
    time_zone text NOT NULL
);

CREATE TABLE flightpricing.airline (
    iata_code char(2) PRIMARY KEY CHECK (iata_code ~ '^[A-Z]{2}$'),
    name      text NOT NULL
);

CREATE TABLE flightpricing.provider (
    id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                text NOT NULL UNIQUE,
    display_name        text NOT NULL,
    adapter_type        text NOT NULL,
    base_url            text NOT NULL,
    config              jsonb NOT NULL DEFAULT '{}'::jsonb,
    secret_ref          text,
    access_basis        text NOT NULL,
    timeout_ms          int NOT NULL DEFAULT 5000 CHECK (timeout_ms > 0),
    max_concurrency     int NOT NULL DEFAULT 4 CHECK (max_concurrency > 0),
    requests_per_minute int NOT NULL DEFAULT 30 CHECK (requests_per_minute > 0),
    enabled             boolean NOT NULL DEFAULT true
);

CREATE TABLE flightpricing.flight_search (
    id                       bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    origin                   char(3) NOT NULL REFERENCES flightpricing.airport(iata_code),
    destination              char(3) NOT NULL REFERENCES flightpricing.airport(iata_code),
    departure_date           date NOT NULL,
    cabin                    text NOT NULL DEFAULT 'ECONOMY',
    refresh_interval_minutes int CHECK (refresh_interval_minutes >= 5),
    next_run_at              timestamptz,
    CHECK (origin <> destination),
    UNIQUE (origin, destination, departure_date, cabin)
);

CREATE INDEX ix_search_due
    ON flightpricing.flight_search (next_run_at)
    WHERE next_run_at IS NOT NULL;

CREATE TABLE flightpricing.search_run (
    id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id        uuid NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    flight_search_id bigint NOT NULL REFERENCES flightpricing.flight_search(id),
    status           text NOT NULL DEFAULT 'PENDING'
                     CHECK (status IN ('PENDING', 'RUNNING', 'COMPLETED', 'PARTIAL', 'FAILED')),
    requested_at     timestamptz NOT NULL DEFAULT now(),
    finished_at      timestamptz,
    version          int NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX ux_run_one_active
    ON flightpricing.search_run (flight_search_id)
    WHERE status IN ('PENDING', 'RUNNING');

CREATE INDEX ix_run_history
    ON flightpricing.search_run (flight_search_id, requested_at DESC);

CREATE TABLE flightpricing.provider_call (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    search_run_id   bigint NOT NULL REFERENCES flightpricing.search_run(id),
    provider_id     bigint NOT NULL REFERENCES flightpricing.provider(id),
    attempt_no      int NOT NULL DEFAULT 1 CHECK (attempt_no > 0),
    outcome         text NOT NULL
                    CHECK (outcome IN ('SUCCESS', 'HTTP_ERROR', 'TIMEOUT', 'PARSE_ERROR', 'RATE_LIMITED', 'CIRCUIT_OPEN')),
    http_status     int,
    latency_ms      int CHECK (latency_ms >= 0),
    error_detail    text,
    raw_payload_ref text,
    started_at      timestamptz NOT NULL,
    UNIQUE (search_run_id, provider_id, attempt_no),
    UNIQUE (id, provider_id)
);

CREATE TABLE flightpricing.itinerary (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    origin      char(3) NOT NULL REFERENCES flightpricing.airport(iata_code),
    destination char(3) NOT NULL REFERENCES flightpricing.airport(iata_code),
    departs_at  timestamptz NOT NULL,
    arrives_at  timestamptz NOT NULL,
    stops       smallint NOT NULL DEFAULT 0 CHECK (stops >= 0),
    CHECK (arrives_at > departs_at)
);

CREATE INDEX ix_itinerary_market
    ON flightpricing.itinerary (origin, destination, departs_at);

CREATE TABLE flightpricing.itinerary_segment (
    itinerary_id  bigint NOT NULL REFERENCES flightpricing.itinerary(id) ON DELETE CASCADE,
    segment_no    smallint NOT NULL CHECK (segment_no > 0),
    airline_code  char(2) NOT NULL REFERENCES flightpricing.airline(iata_code),
    flight_number text NOT NULL,
    origin        char(3) NOT NULL REFERENCES flightpricing.airport(iata_code),
    destination   char(3) NOT NULL REFERENCES flightpricing.airport(iata_code),
    departs_at    timestamptz NOT NULL,
    arrives_at    timestamptz NOT NULL,
    PRIMARY KEY (itinerary_id, segment_no),
    CHECK (arrives_at > departs_at)
);

CREATE TABLE flightpricing.fare_observation (
    id               bigint GENERATED ALWAYS AS IDENTITY,
    provider_call_id bigint NOT NULL,
    provider_id      bigint NOT NULL,
    itinerary_id     bigint NOT NULL REFERENCES flightpricing.itinerary(id),
    cabin            text NOT NULL,
    fare_brand       text NOT NULL DEFAULT 'STANDARD',
    currency         char(3) NOT NULL,
    base_amount      numeric(12,3) CHECK (base_amount >= 0),
    total_amount     numeric(12,3) NOT NULL CHECK (total_amount > 0),
    checked_bag_kg   smallint,
    refundable       boolean,
    seats_left       smallint CHECK (seats_left >= 0),
    observed_at      timestamptz NOT NULL,
    PRIMARY KEY (id, observed_at),
    UNIQUE (provider_call_id, itinerary_id, cabin, fare_brand, observed_at),
    FOREIGN KEY (provider_call_id, provider_id)
        REFERENCES flightpricing.provider_call (id, provider_id)
) PARTITION BY RANGE (observed_at);

-- Prevents INSERT failures before monthly/daily range partitions are attached
CREATE TABLE flightpricing.fare_observation_default
    PARTITION OF flightpricing.fare_observation DEFAULT;

CREATE INDEX ix_fare_history
    ON flightpricing.fare_observation (itinerary_id, observed_at DESC);

CREATE TABLE flightpricing.own_flight (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    airline_code  char(2) NOT NULL REFERENCES flightpricing.airline(iata_code),
    flight_number text NOT NULL,
    origin        char(3) NOT NULL REFERENCES flightpricing.airport(iata_code),
    destination   char(3) NOT NULL REFERENCES flightpricing.airport(iata_code),
    departs_at    timestamptz NOT NULL,
    cabin         text NOT NULL DEFAULT 'ECONOMY',
    capacity      int NOT NULL CHECK (capacity > 0),
    seats_sold    int NOT NULL DEFAULT 0 CHECK (seats_sold >= 0),
    currency      char(3) NOT NULL,
    floor_price   numeric(12,3) NOT NULL CHECK (floor_price > 0),
    ceiling_price numeric(12,3) NOT NULL,
    current_price numeric(12,3),
    version       int NOT NULL DEFAULT 0,
    CHECK (origin <> destination),
    CHECK (seats_sold <= capacity),
    CHECK (ceiling_price >= floor_price),
    UNIQUE (airline_code, flight_number, departs_at, cabin)
);

CREATE TABLE flightpricing.pricing_policy (
    id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           text NOT NULL,
    policy_version int NOT NULL,
    strategy_code  text NOT NULL,
    params         jsonb NOT NULL DEFAULT '{}'::jsonb,
    active         boolean NOT NULL DEFAULT false,
    UNIQUE (name, policy_version)
);

CREATE TABLE flightpricing.price_recommendation (
    id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    own_flight_id     bigint NOT NULL REFERENCES flightpricing.own_flight(id),
    pricing_policy_id bigint NOT NULL REFERENCES flightpricing.pricing_policy(id),
    search_run_id     bigint NOT NULL REFERENCES flightpricing.search_run(id),
    currency          char(3) NOT NULL,
    recommended_price numeric(12,3) NOT NULL CHECK (recommended_price > 0),
    inputs            jsonb NOT NULL,
    explanation       text NOT NULL,
    created_at        timestamptz NOT NULL DEFAULT now(),
    UNIQUE (own_flight_id, pricing_policy_id, search_run_id)
);