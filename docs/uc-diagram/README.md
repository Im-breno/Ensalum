# Diagrama de casos de uso

Este diagrama é obrigatório na entrega. Ele deve representar as principais interações entre os atores e o sistema, de acordo com `REQUISITOS.md` e `CASOS_DE_USO.md`.

## O que entregar

1. Crie o arquivo-fonte `DIAGRAMA_CASOS_DE_USO.puml` nesta pasta.
2. Escreva o diagrama usando PlantUML.
3. Exporte uma imagem, preferencialmente `DIAGRAMA_CASOS_DE_USO.png`.
4. Confira se todos os casos de uso importantes aparecem na documentação.

## Orientações

- Identifique os atores externos ao sistema.
- Inclua os casos de uso principais do tema da equipe.
- Use relacionamentos coerentes, como associação, `include` e `extend` quando forem necessários.
- Não crie casos de uso que não estejam descritos nos requisitos ou casos de uso.
- Mantenha os nomes iguais aos usados nos demais documentos.

Exemplo de estrutura PlantUML para adaptar:

```plantuml
@startuml
left to right direction

actor "{{ator principal}}" as ator
rectangle "{{nome do sistema}}" {
  usecase "{{caso de uso 1}}" as caso1
  usecase "{{caso de uso 2}}" as caso2
}

ator --> caso1
ator --> caso2
@enduml
```

Substitua todos os placeholders pelo conteúdo do projeto.
