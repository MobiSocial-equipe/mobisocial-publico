-- Criação da tabela de pagamentos no schema dedicado do Serviço de Pagamentos (ADR 03)
-- Sem chaves estrangeiras para schemas de outros serviços (isolamento SOA - ADR 01)

CREATE TABLE IF NOT EXISTS payments.payments (
    id UUID PRIMARY KEY,
    ride_id UUID NOT NULL UNIQUE,
    passenger_id UUID NOT NULL,
    event_id UUID UNIQUE,
    final_amount NUMERIC(10, 2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_payments_passenger_id ON payments.payments (passenger_id);
