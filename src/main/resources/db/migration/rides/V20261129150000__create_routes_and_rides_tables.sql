-- Migration: V20261129150000__create_routes_and_rides_tables.sql
-- Module: rides
-- ADR 03: Persistência relacional no schema 'rides' para rotas urbanas e agendamentos de corrida

CREATE TABLE IF NOT EXISTS rides.routes (
    id UUID PRIMARY KEY,
    driver_id UUID NOT NULL,
    vehicle_id UUID NOT NULL,
    origin VARCHAR(255) NOT NULL,
    intermediate_stops VARCHAR(255),
    destination VARCHAR(255) NOT NULL,
    departure_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    max_seats INT NOT NULL,
    occupied_seats INT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS rides.rides (
    id UUID PRIMARY KEY,
    passenger_id UUID NOT NULL,
    route_id UUID NOT NULL,
    shared_ride BOOLEAN NOT NULL DEFAULT TRUE,
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
