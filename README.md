# Ensalum

O sistema de ensalamento busca otimizar a gestão das salas de uma instituição de ensino, facilitando a consulta de espaços disponíveis e evitando conflitos de horários e reservas. Destinado a professores, alunos e administradores, o sistema permite consultar salas por filtros, realizar e cancelar reservas e gerenciar salas, professores e recursos, contribuindo para uma utilização mais eficiente e organizada dos espaços físicos.

Projeto final das disciplinas **Linguagens de Programação** e **Aplicações para Web**.

## Integrantes da equipe

- BRENO LESSA MALACHIAS
- EDUARDO DAVI CANDIDO OLIVEIRA
- FELIPE CRISPIM GOMES
- LEANDRO LUCAS GOMES DE SALES
- MATHEUS HENRIQUE BERNARDINO DA SILVA

## Professores responsáveis

- William Geraldo Salum
- Danilo Boechat Seufitelli

## Tecnologias utilizadas

- Java 17
- Spring Boot 4.1.2
- Spring Web, Spring Data JPA e Spring Security
- MySQL
- Maven
- Hibernate
- JWT com `java-jwt`
- Lombok
- HTML, CSS e JavaScript
- SpringDoc OpenAPI

## Funcionalidades principais

- Login de administrador, professor e visitante.
- Consulta da agenda e das reservas existentes.
- Busca de salas por data, horário, capacidade mínima e recursos.
- Criação e cancelamento de reservas.
- Cadastro e gerenciamento de salas.
- Cadastro e gerenciamento de professores.
- Cadastro e gerenciamento de recursos associados às salas.
- Controle de acesso por perfis com autenticação JWT.

## Pré-requisitos

- JDK 17 ou superior.
- Maven 3.8 ou superior.
- MySQL 8 ou versão compatível.
- Navegador web moderno.

## Instalação e configuração

1. Clone o repositório e acesse a pasta do projeto:

```bash
cd lpi-2026-tp-final-wlp-group-2-main
```

2. Configure as variáveis de ambiente no arquivo `src/app/.env`. Não versionar senhas ou tokens reais:

```properties
DATABASE_USERNAME=root
DATABASE_PASSWORD=sua_senha_do_mysql
JWT_SECRET=uma_chave_secreta_local
ADMIN_EMAIL=admin@ensalum.com
ADMIN_SENHA=uma_senha_local
```

Se o arquivo `.env` não existir, copie `.env.example` como ponto de partida:

```bash
cp .env.example src/app/.env
```

A configuração do projeto usa o banco em `localhost:3306/ensalum`. Caso necessário, ajuste `src/app/src/main/resources/application.yaml` para o ambiente local.

## Execução

Na pasta da aplicação Spring Boot:

```bash
cd src/app
./mvnw spring-boot:run
```

Se o projeto estiver sem o Maven Wrapper, utilize:

```bash
cd src/app
mvn spring-boot:run
```

A aplicação será iniciada na porta `8081`. Acesse:

- Interface: [http://localhost:8081](http://localhost:8081)
- Swagger/OpenAPI: [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)

## Estrutura da aplicação

- `src/app/src/main/java/com/ensalum`: código backend em Spring Boot.
- `src/app/src/main/resources/static`: telas, estilos e scripts do frontend.
- `src/app/src/main/resources/application.yaml`: configurações da aplicação e banco.
- `docs`: requisitos, casos de uso, modelo de dados, testes e diagramas.
- `docs/templates`: modelos usados como referência para a documentação.

## Organização do repositório

- [`database/`](database/readme.md): script SQL e orientações para preparar o banco.
- [`docs/`](docs/README.md): requisitos, casos de uso, modelo de dados, guia técnico, testes e orientações dos diagramas.
- [`docs/templates/`](docs/templates/README.md): templates que devem ser preenchidos pela equipe.
- [`docs/material-auxiliar/`](docs/material-auxiliar/README.md): PDFs de apoio para o desenvolvimento do projeto.
- [`docs/uc-diagram/`](docs/uc-diagram/README.md): diagrama de casos de uso em PlantUML e imagem exportada.
- [`docs/class-diagram/`](docs/class-diagram/README.md): diagrama de classes em PlantUML e imagem exportada.
- [`src/`](src/README.md): código da aplicação e explicação da organização.