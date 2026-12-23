-- Run once on the original PostgreSQL schema before starting the updated service.
BEGIN;

ALTER TABLE venue
    ALTER COLUMN city SET NOT NULL,
    ALTER COLUMN state SET NOT NULL,
    ADD CONSTRAINT ck_venue_text CHECK (name ~ '[^[:space:]]' AND description ~ '[^[:space:]]' AND city ~ '[^[:space:]]' AND state ~ '[^[:space:]]' AND address_line1 ~ '[^[:space:]]'),
    ADD CONSTRAINT ck_venue_phone CHECK (contact_number ~ '^([+][1-9][0-9]{7,14}|[0-9]{8,15})$'),
    ADD CONSTRAINT ck_venue_pin CHECK (pin_code ~ '^[1-9][0-9]{5}$'),
    ADD CONSTRAINT ck_venue_email CHECK (email ~ '^[^[:space:]@]+@[^[:space:]@]+$');

ALTER TABLE seat
    ADD CONSTRAINT uk_seat_location UNIQUE (auditorium_id, row_label, seat_number),
    ADD CONSTRAINT ck_seat_row CHECK (row_label ~ '^[A-Z]{1,5}$'),
    ADD CONSTRAINT ck_seat_number CHECK (seat_number > 0);

ALTER TABLE auditorium
    ADD CONSTRAINT uk_auditorium_location UNIQUE (venue_id, name),
    ADD CONSTRAINT ck_auditorium_name CHECK (name ~ '[^[:space:]]');

ALTER TABLE venue ALTER COLUMN pin_code TYPE varchar(6);
COMMIT;
