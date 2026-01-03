-- Пользователь №1
-- логин: alex
-- пароль: 123456
INSERT INTO users (id, username, password, role, created_at)
VALUES (
           1,
           'alex_admin',
           '$2a$10$gmzaYXKctbDPNv417/anLumGhBL4e903Av0jEDEGsxZ4HQUtjvv3a',
           'ADMIN',
           CURRENT_TIMESTAMP
       );

-- Пользователь №2
-- логин: alex2
-- пароль: 1234567
INSERT INTO users (id, username, password, role, created_at)
VALUES (
           2,
           'alex_user',
           '$2a$10$QmwI/QmZtGlm19sc62hts.Y0JCVAQhFwAIe0d4M2v/wfr/msoES62',
           'USER',
           CURRENT_TIMESTAMP
       );

-- IMPORTANT (H2 + IDENTITY): when seeding explicit IDs, bump the identity counter,
-- otherwise the next INSERT with default/auto id can try to reuse 1 and fail.
ALTER TABLE users ALTER COLUMN id RESTART WITH 3;
