# Documentação do Ensalum

Esta pasta reúne os documentos e artefatos usados para planejar, desenvolver e avaliar o sistema Ensalum.

## Documentos disponíveis

| Documento/artefato | Conteúdo |
|---|---|
| [Requisitos](templates/REQUISITOS.md) | Visão, atores, requisitos funcionais e não funcionais e regras de negócio |
| [Casos de uso](templates/CASOS_DE_USO.md) | Interações esperadas entre os atores e o sistema |
| [Modelo de dados](templates/MODELO_DADOS.md) | Estrutura conceitual das entidades e relacionamentos |
| [Guia técnico](templates/GUIA_TECNICO.md) | Tecnologias, configuração, execução e arquitetura |
| [Plano de testes](templates/TESTES.md) | Cenários, resultados, evidências e pendências |
| [Diagrama de casos de uso](uc-diagram/DIAGRAMA_CASOS_DE_USO.puml) | Fonte PlantUML das funcionalidades por ator |
| [Diagrama de relacionamentos](class-diagram/DIAGRAMA_RELACIONAMENTOS.png) | Representação visual das principais entidades |
| [Material auxiliar](material-auxiliar/README.md) | PDFs usados como referência para análise e documentação |

## Funcionalidades documentadas

- Consulta pública de salas e agenda.
- Busca por data, período, capacidade mínima e recursos.
- Autenticação de administrador e professor.
- Reserva de sala por professor autenticado.
- Cancelamento das próprias reservas pelo professor.
- Cadastro e alteração de salas e recursos pelo administrador.
- Cadastro de professores pelo administrador.
- Controle de conflitos de horários e sobreposição de reservas.

## Diagramas

Os atores definidos para o sistema são Visitante, Professor e Administrador. O diagrama de casos de uso contém autenticação, consulta da agenda, busca, reserva, cancelamento, gerenciamento de reservas e administração.

Os documentos e nomes utilizados devem permanecer compatíveis com:

- Classes e endpoints da implementação em `src/app`.
- Entidades JPA em `src/app/src/main/java/com/ensalum/database/model`.
- Estrutura planejada do banco MySQL.
- Requisitos e casos de uso desta pasta.

## Organização sugerida

```text
docs/
  README.md
  templates/       # requisitos, casos de uso, dados, guia técnico e testes
  uc-diagram/      # PlantUML e imagem do diagrama de casos de uso
  class-diagram/   # imagem e arquivos do diagrama de classes
  material-auxiliar/ # referências de apoio
```

## Pendências de documentação

Antes da entrega final, a equipe deve completar os templates com informações específicas do projeto, remover instruções ou placeholders, registrar os testes executados e anexar evidências. Caso o banco seja representado por um script SQL, o arquivo deverá ser criado em `database/schema.sql` e referenciado no README principal e no guia técnico.

## Regras gerais

- Não incluir senhas, tokens ou credenciais reais.
- Usar os mesmos nomes de entidades, atributos e requisitos em todos os documentos.
- Cada requisito principal deve possuir pelo menos um caso de teste verificável.
- Atualizar requisitos, casos de uso e diagramas sempre que o comportamento do sistema mudar.


