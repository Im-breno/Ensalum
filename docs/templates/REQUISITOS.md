# Requisitos — Ensalum (Sistema de Gestão de Ensalamento)

> Remova as instruções após o preenchimento. Escreva os requisitos com base no tema da equipe.

## Visão e escopo

O Sistema resolve o problema de organizar, gerir e distribuir, de forma eficiente e sem conflitos, turmas, professores, disciplinas e horários em uma instituição de ensino.

## Atores

| Ator | Descrição e permissões |
|---|---|
| Professor | Consultar salas com filtros de busca, realizar e cancelar reservas de salas e organizar a própria agenda de horários |
| Aluno | Consultar salas com filtros de busca |
| Admin | Poderá inserir novos professores e salas no sistema (por enquanto) |

## Requisitos funcionais

Use identificadores únicos (`RF01`, `RF02`...) e frases que possam ser verificadas.

- RF01 — O sistema deve permitir a autenticação de usuários.
- RF02 — O sistema deve permitir o cadastro e login de professores.
- RF03 — O sistema deve permitir o cadastro e login de alunos.
- RF04 — O sistema deve permitir o cadastro e login de administrador.
- RF05 — O sistema deve permitir a reserva de salas em horários disponíveis
- RF06 — O sistema deve permitir o cancelamento de uma reserva anterior
- RF07 — O sistema deve permitir a consulta de salas com filtro de busca
- RF08 — O sistema deve permitir a consulta da agenda do usuário
- RF09 — O sistema deve permitir cadastrar os recursos disponíveis em cada sala
- RF10 — O sistema deve permitir alterar e excluir salas cadastradas.
- CONTINUAR DEPOIS


## Dados principais

| Campo | Tipo/formato | Obrigatório? | Validação |
|---|---|---|---|
| `{{campo_1}}` | {{tipo}} | {{sim/não}} | {{regra}} |
| `{{campo_2}}` | {{tipo}} | {{sim/não}} | {{regra}} |

## Requisitos não funcionais

- RNF01 — {{restrição de segurança, desempenho, acessibilidade ou tecnologia}}.
- RNF02 — {{restrição}}.
- RNF03 — {{restrição}}.

## Regras de negócio

- RN01 — {{regra específica do domínio}}.
- RN02 — {{regra específica do domínio}}.

## Critérios de aceite

Para cada funcionalidade, descreva uma condição inicial, uma ação e o resultado esperado. Os critérios devem ser verificáveis por testes.
