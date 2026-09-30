# Estrutura do código

A pasta `src` deve conter somente o código da aplicação. Organizem o projeto separando a interface que o usuário acessa (`frontend`) das regras e do acesso aos dados (`backend`).

O tema pode ser escolhido por cada equipe, mas a organização abaixo deve ser mantida para que o projeto fique fácil de entender e avaliar.

## Estrutura esperada

```text
src/
  README.md
  frontend/
    public/
      index.html
      assets/
        css/
        js/
        img/
    views/
      layout/
      {{telas ou componentes}}/
  backend/
    config/
      {{configuração sem credenciais}}
    controllers/
      {{controladores}}
    models/
      {{modelos ou entidades}}
    repositories/
      {{consultas e acesso ao banco}}
    routes/
      {{rotas, se o projeto utilizar}}
    services/
      {{regras de negócio reutilizáveis}}
```

As pastas e arquivos podem ser adaptados ao framework escolhido, mas a separação entre apresentação, regras de negócio e persistência deve continuar clara.

## Frontend

O `frontend` contém tudo que o usuário vê e utiliza.

### `frontend/public/`

É o ponto de entrada público da aplicação. Coloque aqui o arquivo que será acessado pelo servidor web, como `index.html`, além dos recursos públicos.

Não coloque regras de negócio ou consultas SQL diretamente nessa pasta.

### `frontend/public/assets/`

Guarde os arquivos estáticos:

- `css/`: estilos e arquivos de apresentação.
- `js/`: interações, validações no navegador e chamadas AJAX/fetch.
- `img/`: imagens usadas pela interface.

### `frontend/views/`

Contém as telas, formulários, tabelas e componentes visuais. As views devem exibir dados recebidos do backend, sem concentrar consultas ao banco ou regras complexas.

## Backend

O `backend` contém o processamento da aplicação e não deve depender da estrutura visual das telas.

### `backend/config/`

Contém configurações da aplicação, como conexão com o banco e carregamento de variáveis de ambiente.

- Nunca versionem senhas, tokens ou credenciais reais.
- Usem um arquivo de exemplo, como `.env.example`, quando necessário.
- A conexão deve utilizar as configurações definidas para o banco em `database/schema.sql`.

### `backend/controllers/`

Recebe as requisições, valida a entrada básica, chama os serviços ou repositórios e decide qual resposta será enviada.

O controller não deve conter toda a regra de negócio nem SQL espalhado.

### `backend/models/`

Representa as entidades do domínio do projeto e seus dados principais. Os nomes devem ser compatíveis com os requisitos e com as tabelas do banco.

Exemplo: para um sistema de eventos, pode existir um modelo `Evento`.

### `backend/repositories/`

Concentra as consultas e operações de persistência. Use consultas parametrizadas e mantenha neste local o código que acessa o MySQL ou outro banco escolhido.

### `backend/routes/`

Use esta pasta quando o projeto possuir rotas organizadas separadamente. Cada rota deve indicar qual controller atende a requisição.

### `backend/services/`

Use para regras de negócio que não pertencem exclusivamente a uma tela, controller ou consulta. Exemplos: cálculo de valores, mudança de status e validações de domínio.

## Fluxo recomendado

```text
Usuário
  -> frontend/public
  -> frontend/views ou JavaScript
  -> backend/routes
  -> backend/controllers
  -> backend/services
  -> backend/repositories
  -> database
```

A resposta deve retornar pelo caminho inverso, sem expor detalhes internos, senhas ou mensagens de erro do banco.

## Integração com o banco

O arquivo SQL fica fora de `src`, em `database/schema.sql`. Os nomes das tabelas e campos usados no backend devem ser exatamente os mesmos definidos no SQL.

A documentação do banco está em [database/readme.md](../database/readme.md).

## Regras de organização

- Use nomes de arquivos e classes que indiquem sua responsabilidade.
- Mantenha uma responsabilidade principal por arquivo.
- Não misture HTML, SQL e regras complexas no mesmo arquivo.
- Valide dados no backend mesmo que também exista validação no frontend.
- Escape dados exibidos na interface para evitar XSS.
- Use consultas parametrizadas para evitar SQL Injection.
- Não salve arquivos temporários, senhas ou credenciais no repositório.
- Atualize a documentação em `docs/` quando alterar o fluxo, os requisitos ou o banco.

## Checklist da equipe

- [ ] Existe uma separação visível entre `frontend` e `backend`.
- [ ] O ponto de entrada público está em `frontend/public/`.
- [ ] As telas estão em `frontend/views/`.
- [ ] Controllers, modelos, repositórios e serviços estão no backend.
- [ ] O código não contém credenciais reais.
- [ ] Os nomes usados no código correspondem ao `database/schema.sql`.
- [ ] A aplicação pode ser executada seguindo o [guia técnico](../docs/templates/GUIA_TECNICO.md).
- [ ] Os requisitos, casos de uso e testes estão documentados em `docs/`.
