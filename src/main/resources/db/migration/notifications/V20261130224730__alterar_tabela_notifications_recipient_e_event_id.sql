-- Migration: V20261130224730__alterar_tabela_notifications_recipient_e_event_id.sql
-- Ajusta notifications.notifications para usar recipient_id e garantir idempotencia por event_id (ADR 02, ADR 03)

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'notifications'
          AND table_name = 'notifications'
          AND column_name = 'passenger_id'
    ) AND NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'notifications'
          AND table_name = 'notifications'
          AND column_name = 'recipient_id'
    ) THEN
        ALTER TABLE notifications.notifications
            RENAME COLUMN passenger_id TO recipient_id;
    END IF;
END $$;

ALTER TABLE notifications.notifications
    ADD COLUMN IF NOT EXISTS event_id UUID;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uq_notifications_event_id'
          AND connamespace = 'notifications'::regnamespace
    ) THEN
        ALTER TABLE notifications.notifications
            ADD CONSTRAINT uq_notifications_event_id UNIQUE (event_id);
    END IF;
END $$;

DROP INDEX IF EXISTS notifications.idx_notifications_passenger_id;

CREATE INDEX IF NOT EXISTS idx_notifications_recipient_id
    ON notifications.notifications (recipient_id);
