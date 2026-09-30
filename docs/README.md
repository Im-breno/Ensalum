# Documentação do projeto

Esta pasta reúne os documentos necessários para planejar, desenvolver e testar o projeto. Cada equipe deve escolher um tema próprio e preencher os templates com informações do seu sistema.

## Por onde começar

1. Leia os [requisitos da atividade](../README.md) e defina o tema do grupo.
2. Copie os arquivos da [pasta de templates](templates/README.md) para a raiz de `docs` ou para uma pasta de trabalho da equipe.
3. Substitua os placeholders pelo conteúdo do tema escolhido.
4. Leia os [materiais auxiliares](material-auxiliar/README.md) quando precisar revisar conceitos.
5. Crie obrigatoriamente os diagramas de casos de uso e de classes usando PlantUML.
6. Revise os links e execute os testes antes de entregar.

## Documentos para preencher

| Documento | Objetivo | Template |
|---|---|---|
| Requisitos | Definir o que o sistema deve fazer e suas regras | [REQUISITOS.md](templates/REQUISITOS.md) |
| Casos de uso | Descrever as interações entre atores e sistema | [CASOS_DE_USO.md](templates/CASOS_DE_USO.md) |
| Modelo de dados | Registrar entidades, campos, relacionamentos e restrições | [MODELO_DADOS.md](templates/MODELO_DADOS.md) |
| Guia técnico | Explicar instalação, configuração e arquitetura | [GUIA_TECNICO.md](templates/GUIA_TECNICO.md) |
| Testes | Planejar cenários, resultados e evidências | [TESTES.md](templates/TESTES.md) |

## Diagramas

Cada equipe deve criar obrigatoriamente os dois diagramas abaixo usando a linguagem PlantUML:

- [Orientações para o diagrama de casos de uso](uc-diagram/README.md)
- [Orientações para o diagrama de classes](class-diagram/README.md)

Para cada diagrama, entregue o arquivo-fonte `.puml` e uma imagem exportada (`.png` ou equivalente). Os nomes, atores, classes e relacionamentos devem permanecer compatíveis com os requisitos, o código e o banco de dados.

## Organização sugerida para a entrega

```text
docs/
  README.md
  REQUISITOS.md
  CASOS_DE_USO.md
  MODELO_DADOS.md
  GUIA_TECNICO.md
  TESTES.md
  uc-diagram/                  (README e arquivos da equipe)
  class-diagram/               (README e arquivos da equipe)
  material-auxiliar/           (PDFs de apoio)
```

Os arquivos em `templates/` são a base da documentação. A documentação final de cada equipe deve ficar na raiz de `docs` e refletir o tema escolhido.

## Critérios gerais

- Todos os placeholders devem ser substituídos.
- Os nomes usados nos requisitos, código, banco e diagramas devem ser consistentes.
- Cada requisito deve poder ser verificado por um ou mais testes.
- Os documentos devem registrar decisões reais do grupo, de acordo com o tema escolhido.
- Não inclua senhas, tokens ou outras credenciais nos arquivos versionados.


