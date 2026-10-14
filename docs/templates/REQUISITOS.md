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

- RF01 — O sistema deve permitir que usuários com contas cadastradas e habilitadas realizem login mediante credenciais válidas.
- RF02 — O sistema deve permitir que o administrador cadastre professores, associando a cada cadastro as informações necessárias para identificação e acesso ao sistema.
- RF03 — O sistema deve permitir que o administrador cadastre salas, incluindo identificação, tipo, capacidade máxima e recursos disponíveis.
- RF04 — O sistema deve permitir a consulta pública das salas cadastradas, sem exigir autenticação.
- RF05 — O sistema deve permitir a filtragem de salas por critérios como identificação, tipo, capacidade, recursos disponíveis e disponibilidade em determinado horário.
- RF06 — O sistema deve permitir a visualização dos detalhes de uma sala, incluindo suas características e disponibilidade nos horários consultados.
- RF07 — O sistema deve permitir que professores autenticados reservem salas selecionando um horário dentre os períodos predefinidos pelo sistema.
- RF08 — O sistema deve permitir que professores cancelem suas próprias reservas, respeitando as regras de cancelamento estabelecidas.
- RF09 — O sistema deve permitir que professores consultem suas próprias agendas, organizadas por data e horário.
- RF10 — O sistema deve permitir que o administrador consulte e gerencie as reservas registradas, de acordo com suas permissões.
- RF11 — O sistema deve impedir a confirmação de uma reserva quando ela violar as regras de disponibilidade da sala ou de conflito de horários do professor.
- RF12 — O sistema deve disponibilizar as operações de acordo com o perfil e as permissões do usuário autenticado.

## Dados principais

| Campo | Tipo/formato | Obrigatório? | Validação |
|---|---|---|---|
| `{{campo_1}}` | {{tipo}} | {{sim/não}} | {{regra}} |
| `{{campo_2}}` | {{tipo}} | {{sim/não}} | {{regra}} |

## Requisitos não funcionais

- RNF01 — O sistema deverá ser desenvolvido utilizando a linguagem Java.
- RNF02 — O sistema deverá utilizar o framework Spring Boot.
- RNF03 — O sistema deverá utilizar o banco de dados MySQL para armazenamento.
- RNF04 — O sistema deverá ser arquitetado no padrão MVC.
- RNF05 — O sistema deverá seguir os princípios e boas práticas da Orientação à Objetos, respeitando os princípios SOLID.
- RNF06 — O projeto deve possuir testes automatizados para verificar as principais funcionalidades e regras de negócio.
- RNF07 — A interface deve oferecer navegação organizada por abas, seções, e pop-ups, apresentando as funcionalidades pertinentes a cada perfil.
- RNF08 — As senhas devem ser armazenadas utilizando um algoritmo apropriado de hash para senhas, nunca em texto puro.
- RNF09 — O sistema deve impedir o acesso não autorizado a operações e informações restritas, aplicando os controles de autenticação e autorização necessários.

## Regras de negócio

- RN01 — Somente usuários autenticados e autorizados poderão realizar operações restritas ao seu perfil.
- RN02 — Uma sala não poderá possuir duas reservas confirmadas cujos períodos se sobreponham.
- RN03 — Visitantes e alunos não poderão realizar reservas de salas.
- RN04 — As credenciais de autenticação de um usuário não poderão ser acessadas por outros usuários.
- RN05 — Professores não poderão alterar a agenda pessoal de outros professores.
- RN06 — Um professor somente poderá cancelar suas próprias reservas. O administrador poderá gerenciar reservas de terceiros conforme as permissões administrativas definidas.
- RN07 — Um professor não poderá possuir duas reservas com períodos sobrepostos, mesmo que sejam para salas diferentes.
- RN08 — As reservas deverão respeitar o limite máximo de antecedência permitido pela instituição. Exemplo: 1 mês.
- RN09 — Uma reserva somente poderá ser confirmada se a sala estiver disponível durante o período selecionado.
- RN10 — Toda reserva deverá estar associada a uma sala, a um professor responsável, a uma data e a um horário predefinido válido.
- RN11 — O horário de uma reserva deverá pertencer aos períodos disponibilizados pelo sistema.
- RN12 — Uma reserva cancelada não deverá continuar bloqueando o horário da sala para novas reservas.
- RN13 — O sistema deve impedir a confirmação de reservas conflitantes mesmo diante de solicitações simultâneas.

## Critérios de aceite

Para cada funcionalidade, descreva uma condição inicial, uma ação e o resultado esperado. Os critérios devem ser verificáveis por testes.
