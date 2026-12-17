--liquibase formatted sql

--changeset Jhonatan Arones:1
--comment: Creacion de tablas "clients, accounts y external_accounts"
create table clients(
	id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	doc_number VARCHAR(20) NOT NULL,
	full_name  VARCHAR(100) NOT NULL,
	email	   VARCHAR(100) NOT NULL,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
create table accounts(
	id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	cli_id     BIGINT NOT NULL,
	number     VARCHAR(20) NOT NULL UNIQUE,
	cci		   VARCHAR(20) NOT NULL UNIQUE,
	currency   VARCHAR(3) NOT NULL CHECK (currency IN ('USD', 'PEN')),
	balance    NUMERIC(12, 2) NOT NULL CHECK (balance >= 0),
	status     VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'BLOCKED')),
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

create table external_accounts(
	id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	cli_id         BIGINT NOT NULL,
	bank_code      VARCHAR(3) NOT NULL CHECK (bank_code IN ('002', '011', '009', '018')),
	cci            VARCHAR(20) NOT NULL UNIQUE,
	currency       VARCHAR(3) NOT NULL CHECK (currency IN ('USD', 'PEN')),
	status         VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'BLOCKED')),-------
	created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

alter table accounts add FOREIGN KEY(cli_id) references clients(id);
alter table external_accounts add FOREIGN KEY(cli_id) references clients(id);


--rollback drop table if exists accounts cascade;
--rollback drop table if exists external_accounts cascade;
--rollback drop table if exists clients cascade;