-- Executado pelo Spring Boot (spring.sql.init) ANTES do Liquibase.
-- Cria o schema onde TODAS as tabelas do app (e as próprias tabelas
-- de controle do Liquibase) vão viver. O schema `demodash` não é
-- exposto pelo PostgREST do Supabase, garantindo que as tabelas
-- sejam inalcançáveis pela anon_key.
CREATE SCHEMA IF NOT EXISTS demodash;
