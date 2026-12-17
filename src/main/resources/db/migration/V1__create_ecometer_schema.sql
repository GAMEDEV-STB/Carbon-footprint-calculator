CREATE TABLE app_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(32) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_app_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE emission_record (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    report_year SMALLINT UNSIGNED NOT NULL,
    report_month TINYINT UNSIGNED NOT NULL,
    car_km_month DECIMAL(12, 2) NOT NULL,
    electricity_kwh_month DECIMAL(12, 2) NOT NULL,
    meat_meals_month SMALLINT UNSIGNED NOT NULL,
    flights_per_year SMALLINT UNSIGNED NOT NULL,
    total_emission_kg DECIMAL(14, 3) NOT NULL,
    factor_version TINYINT UNSIGNED NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_emission_user_period (user_id, report_year, report_month),
    KEY ix_emission_user_year (user_id, report_year),
    CONSTRAINT fk_emission_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE CASCADE,
    CONSTRAINT ck_emission_month CHECK (report_month BETWEEN 1 AND 12),
    CONSTRAINT ck_emission_year CHECK (report_year BETWEEN 1900 AND 2200),
    CONSTRAINT ck_emission_car CHECK (car_km_month >= 0),
    CONSTRAINT ck_emission_electricity CHECK (electricity_kwh_month >= 0),
    CONSTRAINT ck_emission_total CHECK (total_emission_kg >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
