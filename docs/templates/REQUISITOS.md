# Requisitos — Ensalum (nome temporário)

## Visão e escopo

O Sistema resolve o problema de organizar, gerir e distribuir, de forma eficiente e sem conflitos, turmas, professores, disciplinas e horários em uma instituição de ensino.

## Atores

| Ator | Descrição e permissões |
|---|---|
| Professor | Consultar salas com filtros de busca, realizar e cancelar reservas de salas e organizar a própria agenda de horários |
| Aluno | Consultar salas com filtros de busca |
| Admin | Poderá inserir novos professores e salas no sistema (por enquanto) |

## Requisitos funcionais

- RF01 — O sistema deve permitir a autenticação de usuários.
- RF02 — O sistema deve permitir o cadastro e login de professores.
- RF03 — O sistema deve permitir o cadastro e login de alunos.
- RF04 — O sistema deve permitir o cadastro e login de administrador.
- RF05 — O sistema deve permitir ao professor reservar salas em horários livres.
- RF06 — O sistema deve permitir ao professor cancelar reservas já feitas.
- RF07 — O sistema deve permitir a consulta de salas com filtro de busca.
- RF08 — O sistema deve permitir ao professor consultar sua própria agenda.
- RF09 — O sistema deve permitir ao professor a visualização de sua própria agenda.
- (mais?)


## Dados principais

| Campo | Tipo/formato | Obrigatório? | Validação |
|---|---|---|---|
| `{{campo_1}}` | {{tipo}} | {{sim/não}} | {{regra}} |
| `{{campo_2}}` | {{tipo}} | {{sim/não}} | {{regra}} |

## Requisitos não funcionais

- RNF01 — O sistema deverá ser desenvolvido utilizando a linguagem Java.
- RNF02 — O sistema deverá utilizar o framework Spring Boot.
- RNF03 — O sistema deverá utilizar o banco de dados MySQL para armazenamento (a confirmar).
- RNF04 — O sistema deverá ser arquitetado no padrão MVC.
- RNF05 — O sistema deverá seguir os princípios e boas práticas da Orientação à Objetos, respeitando os princípios SOLID.
- RNF06 — O sistema deverá possuir um conjunto de testes.
- RNF07 — O sistema deverá apresentar um layout organizado através de um sistema de abas para navegação.
- (mais?)

## Regras de negócio

- RN01 — Um usuário não deverá acessar o sistema sem devida autenticação e login.
- RN02 — Um professor não poderá reservar uma sala já ocupada no respectivo horário.
- RN03 — Um visitante não poderá fazer reservas de salas.
- RN04 — Um usuário não poderá ter acesso às informações de login de outro usuário.
- RN05 — Um visitante não poderá alterar a agenda de um professor.
- RN06 — Um professor não poderá alterar a agenda de outro professor.
- RN07 — Um professor não poderá reservar mais de uma sala para o mesmo horário.
- RN08 — Um professor não poderá ultrapassar o limite de reservas para um mesmo dia.
- RN09 — Um professor não poderá reservar uma sala com um tempo de antecedência maior que o limite.
- (mais?)

## Critérios de aceite

Para cada funcionalidade, descreva uma condição inicial, uma ação e o resultado esperado. Os critérios devem ser verificáveis por testes.
