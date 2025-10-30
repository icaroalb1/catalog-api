-- Provisionamento de banco e permissões para execução da aplicação e do Flyway
-- Ajuste valores entre <...> conforme o ambiente (nuvem ou local).

-- 1) Criar banco (executar como superuser/administrador)
-- CREATE DATABASE catalog;

-- 2) Criar usuário de aplicação (executar como superuser/administrador)
-- CREATE USER app WITH PASSWORD 'app';

-- 3) Conceder privilégios básicos no banco
GRANT CONNECT, TEMP ON DATABASE catalog TO app;
GRANT ALL PRIVILEGES ON DATABASE catalog TO app;

-- 4) Garantir acesso ao schema public e capacidade de criar objetos (Flyway)
GRANT USAGE, CREATE ON SCHEMA public TO app;

-- 5) (Opcional, mas recomendado) Transferir ownership do schema public para o usuário da aplicação
-- ALTER SCHEMA public OWNER TO app;

-- 6) Permissões padrão para objetos futuros criados no schema public
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO app;

-- Observações para Azure Database for PostgreSQL (Flexible Server):
-- - Use um usuário administrador (ex.: admin@servidor) para executar passos 1-6.
-- - A conexão da aplicação geralmente requer SSL: acrescente ?sslmode=require na URL.
--   Ex.: jdbc:postgresql://<host>:5432/catalog?sslmode=require
-- - Libere o firewall/rede para o Azure App Service acessar o banco.


