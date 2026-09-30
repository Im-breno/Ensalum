# Diagrama de classes

Este diagrama é obrigatório na entrega. Ele deve representar as principais classes do sistema, seus atributos, métodos e relacionamentos, de acordo com o modelo de dados e a implementação.

## O que entregar

1. Crie o arquivo-fonte `DIAGRAMA_CLASSES.puml` nesta pasta.
2. Escreva o diagrama usando PlantUML.
3. Exporte uma imagem, preferencialmente `DIAGRAMA_CLASSES.png`.
4. Confira se as classes e relacionamentos correspondem ao tema e ao código da equipe.

## Orientações

- Inclua as classes centrais do domínio.
- Registre atributos relevantes e operações principais.
- Indique associações, herança, composição ou agregação somente quando existirem no projeto.
- Mantenha os nomes compatíveis com o modelo de dados, os requisitos e o código.
- Não transforme cada arquivo técnico em uma classe sem justificar sua responsabilidade.

Exemplo de estrutura PlantUML para adaptar:

```plantuml
@startuml
class {{EntidadePrincipal}} {
  - id: {{tipo}}
  - {{atributo}}: {{tipo}}
  + {{operacao}}(): {{retorno}}
}

class {{OutraEntidade}} {
  - id: {{tipo}}
}

{{EntidadePrincipal}} "1" --> "*" {{OutraEntidade}}
@enduml
```

Substitua todos os placeholders pelo conteúdo do projeto.
