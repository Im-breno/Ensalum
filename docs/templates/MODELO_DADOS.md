# Modelo de dados — {{nome do sistema}}

## Visão geral

Explique quais informações precisam ser armazenadas e como elas se relacionam com o domínio do projeto.

## Entidades e tabelas

| Entidade/tabela | Finalidade |
|---|---|
| `{{tabela_1}}` | {{o que representa}} |
| `{{tabela_2}}` | {{o que representa}} |

## Campos de `{{tabela_principal}}`

| Campo | Tipo | Chave | Nulo? | Descrição |
|---|---|---|---|---|
| `id` | {{tipo}} | PK | Não | {{identificador}} |
| `{{campo_1}}` | {{tipo}} | {{PK/FK/nenhuma}} | {{sim/não}} | {{significado}} |
| `{{campo_2}}` | {{tipo}} | {{PK/FK/nenhuma}} | {{sim/não}} | {{significado}} |

## Relacionamentos

- `{{tabela_1}}` {{cardinalidade}} `{{tabela_2}}`: {{explicação}}.
- {{outro relacionamento, se existir}}.

## Regras de integridade

- {{restrição de obrigatoriedade, unicidade ou domínio}}.
- {{regra de chave estrangeira e exclusão}}.
- {{índice ou regra de consulta relevante}}.

## Diagrama

Inclua o link para o arquivo PlantUML ou para a imagem correspondente:

- [Diagrama de classes: {{nome do arquivo}}]({{caminho do arquivo}})
- [Diagrama de dados: {{nome do arquivo}}]({{caminho do arquivo}})

Os nomes do diagrama, do `schema.sql` e do código devem ser iguais.
