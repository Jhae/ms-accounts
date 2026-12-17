--liquibase formatted sql

--changeset Jhonatan Arones:2
--comment: Se insertan 2 usuarios de prueba
insert into clients(doc_number, full_name, email) values('75487789','Jhonatan Arones', 'jhae@dominio.com'); --1
insert into clients(doc_number, full_name, email) values('87654321','Maria Gomez', 'mga@dominio.com'); --2
insert into clients(doc_number, full_name, email) values('87684989','Lucas Fuentes', 'lucas@dominio.com'); --3

insert into accounts(cli_id, number, cci, currency, balance, status) values(1, '1234567890', '00212345678901234567', 'PEN', 1000.00, 'ACTIVE');
insert into accounts(cli_id, number, cci, currency, balance, status) values(1, '1684688798', '00285776549898879759', 'PEN', 2000.00, 'ACTIVE');
insert into accounts(cli_id, number, cci, currency, balance, status) values(2, '4968798799', '00265659488488487888', 'PEN', 4000.00, 'ACTIVE');
insert into accounts(cli_id, number, cci, currency, balance, status) values(3, '8765432109', '00287654321098765432', 'PEN', 5000.00, 'ACTIVE');

insert into external_accounts(cli_id, bank_code, cci, currency, status) values(1, '011', '01168432165498478659', 'PEN', 'ACTIVE');
insert into external_accounts(cli_id, bank_code, cci, currency, status) values(1, '018', '01868432165498478659', 'PEN', 'ACTIVE');
insert into external_accounts(cli_id, bank_code, cci, currency, status) values(2, '009', '00968432165498478659', 'PEN', 'ACTIVE');
insert into external_accounts(cli_id, bank_code, cci, currency, status) values(3, '009', '00916889819819819898', 'PEN', 'ACTIVE');

--rollback DELETE FROM external_accounts;
--rollback DELETE FROM accounts;
--rollback DELETE FROM clients;
