# Banco de dados

Esta pasta deve conter o arquivo `schema.sql` criado pela equipe. O script deve preparar o banco de dados necessário para o sistema escolhido.

## O que a equipe deve fazer

1. Substituir todos os placeholders do `schema.sql`, como `nome_do_banco`, `nome_da_tabela`, `campo_1` e `valor_campo_1`.
2. Definir as tabelas e os campos necessários para o tema do projeto.
3. Criar chaves primárias, relacionamentos e restrições coerentes com o modelo de dados.
4. Inserir registros iniciais fictícios para facilitar os testes.
5. Salvar todos os comandos de criação e inserção no arquivo `database/schema.sql`.
6. Testar o arquivo em uma instalação limpa do banco escolhido.

## Compatibilidade com o projeto

Os nomes das tabelas e dos campos usados pelo backend devem ser exatamente os mesmos definidos no `schema.sql`, no modelo de dados e nos requisitos. Se um nome for alterado no banco, atualize também o código que consulta esse dado.

Não inclua senhas, tokens ou credenciais reais no script. Use variáveis de ambiente para as configurações que não devem ser versionadas.

## Estrutura mínima esperada

O arquivo deve conter, nesta ordem:

1. Criação do banco de dados, quando aplicável.
2. Seleção do banco com `USE`, quando aplicável.
3. Criação das tabelas e restrições.
4. Inserção de dados fictícios para teste.

Exemplo de estrutura:

```sql
CREATE DATABASE IF NOT EXISTS nome_do_banco
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE nome_do_banco;

CREATE TABLE nome_da_tabela (
  id INT AUTO_INCREMENT PRIMARY KEY,
  campo_1 VARCHAR(180) NOT NULL,
  campo_2 VARCHAR(180) NOT NULL
);

INSERT INTO nome_da_tabela (campo_1, campo_2)
VALUES ('valor_campo_1', 'valor_campo_2');
```

Substitua todos os nomes, tipos e valores ilustrativos pelo conteúdo real do projeto.

## Checklist antes da entrega

- [ ] O arquivo se chama `schema.sql`.
- [ ] O banco é criado e selecionado corretamente, quando necessário.
- [ ] As tabelas representam as entidades do tema.
- [ ] As chaves e relacionamentos estão definidos corretamente.
- [ ] Os nomes correspondem ao código e à documentação.
- [ ] Existem registros fictícios para teste.
- [ ] O script foi executado sem erros em um banco limpo.
- [ ] Não há credenciais reais no arquivo.
