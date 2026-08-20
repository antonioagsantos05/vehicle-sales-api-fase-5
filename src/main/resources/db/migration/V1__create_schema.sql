CREATE TABLE buyers (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    email VARCHAR(254) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    birth_date DATE NOT NULL,
    address_street VARCHAR(150) NOT NULL,
    address_number VARCHAR(20) NOT NULL,
    address_city VARCHAR(100) NOT NULL,
    address_state CHAR(2) NOT NULL,
    address_zip_code VARCHAR(8) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE vehicles (
    id BIGSERIAL PRIMARY KEY,
    brand VARCHAR(80) NOT NULL,
    model VARCHAR(100) NOT NULL,
    manufacture_year INTEGER NOT NULL CHECK (manufacture_year BETWEEN 1900 AND 2100),
    color VARCHAR(50) NOT NULL,
    price NUMERIC(14,2) NOT NULL CHECK (price > 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('AVAILABLE','RESERVED','SOLD')),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE sales (
    id BIGSERIAL PRIMARY KEY,
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id),
    buyer_id BIGINT NOT NULL REFERENCES buyers(id),
    active_vehicle_id BIGINT UNIQUE,
    status VARCHAR(30) NOT NULL CHECK (status IN ('RESERVED','PAYMENT_PENDING','PAID','COMPLETED','CANCELED','EXPIRED')),
    reservation_code VARCHAR(40) NOT NULL UNIQUE,
    payment_code VARCHAR(40) UNIQUE,
    reserved_at TIMESTAMPTZ NOT NULL,
    reservation_expires_at TIMESTAMPTZ NOT NULL,
    paid_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    canceled_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT active_vehicle_consistency CHECK (
      (status IN ('RESERVED','PAYMENT_PENDING','PAID') AND active_vehicle_id = vehicle_id)
      OR (status IN ('COMPLETED','CANCELED','EXPIRED') AND active_vehicle_id IS NULL)
    )
);
CREATE INDEX idx_vehicles_status_price ON vehicles(status, price);
CREATE INDEX idx_sales_expiration ON sales(status, reservation_expires_at);
