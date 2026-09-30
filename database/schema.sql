CREATE DATABASE IF NOT EXISTS nome_do_banco CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE nome_do_banco;

CREATE TABLE nome_da_tabela (
  id INT AUTO_INCREMENT PRIMARY KEY,
  campo_1 VARCHAR(180) NOT NULL,
  campo_2 VARCHAR(180) NOT NULL,
  campo_3 VARCHAR(180) NOT NULL,
  campo_4 DECIMAL(10,2) NOT NULL,
  campo_5 VARCHAR(180) NOT NULL,
  campo_data TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO nome_da_tabela (campo_1, campo_2, campo_3, campo_4, campo_5) VALUES
  ('valor_campo_1', 'valor_campo_2', 'valor_campo_3', 0, 'valor_campo_5'),
  ('valor_campo_1', 'valor_campo_2', 'valor_campo_3', 0, 'valor_campo_5'),
  ('valor_campo_1', 'valor_campo_2', 'valor_campo_3', 0, 'valor_campo_5');
