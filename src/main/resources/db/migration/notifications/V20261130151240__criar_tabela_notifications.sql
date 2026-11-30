-- Migration: V20261130151240__criar_tabela_notifications.sql
-- Module: notifications

-- Histórico de envios no schema dedicado do Serviço de Notificações (ADR 03)
-- Sem chaves estrangeiras para schemas de outros serviços (isolamento SOA - ADR 01)

CREATE TABLE IF NOT EXISTS notifications.notifications (
    id UUID PRIMARY KEY,
    passenger_id UUID NOT NULL,
    ride_id UUID NOT NULL,
    message VARCHAR(500) NOT NULL,
    sent_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_notifications_passenger_id ON notifications.notifications (passenger_id);
CREATE INDEX IF NOT EXISTS idx_notifications_ride_id ON notifications.notifications (ride_id);
