# Código da aplicação

A aplicação Ensalum está implementada em `src/app` com uma arquitetura Spring Boot. O backend fornece API REST e também serve os arquivos estáticos do frontend.

## Estrutura atual

```text
src/
  README.md
  app/
    pom.xml
    src/main/
      java/com/ensalum/
        IdkbApplication.java
        config/       # segurança e criação do administrador inicial
        controller/   # endpoints REST
        database/
          model/      # entidades JPA
          repository/ # consultas e persistência
        dto/          # objetos de entrada e resposta
        exception/    # exceções da aplicação
        handler/      # tratamento global de erros
        service/      # regras de negócio
      resources/
        application.yaml
        static/       # frontend: HTML, CSS, JavaScript e imagens
    target/         # arquivos gerados pelo Maven
  public/           # arquivos públicos antigos
```

## Frontend

Os arquivos usados pela aplicação estão em `src/app/src/main/resources/static/`:

- `index.html`: página inicial.
- `login/`: autenticação.
- `menu/`: navegação principal.
- `busca/` e `agenda/`: consulta de salas e reservas.
- `reserva/`: criação de reservas.
- `cadastro_sala/`, `editar_sala/` e `cadastro_recursos/`: administração de salas e recursos.
- `cadastro_professores/`: administração de professores.
- `admin/`: área administrativa.
- `js/auth.js`: utilidades compartilhadas de autenticação.

Os arquivos em `src/public/` são protótipos antigos e não são os recursos principais utilizados pelo Spring Boot.

## Backend

O backend segue separação por responsabilidade:

- `config`: Spring Security, filtro JWT, CORS e inicialização do administrador.
- `controller`: valida requisições HTTP e seleciona a resposta.
- `database/model`: entidades persistidas pelo JPA.
- `database/repository`: consultas em banco com Spring Data JPA.
- `service`: regras de negócio, disponibilidade e reservas.
- `dto`: objetos usados na comunicação da API.
- `exception` e `handler`: respostas padronizadas para erros.

## Fluxo das requisições

```text
Usuário
  -> arquivos estáticos em resources/static
  -> JavaScript e chamadas fetch
  -> Controller REST
  -> Service
  -> Repository JPA
  -> MySQL
```

A autenticação usa JWT e roles `VISITANTE`, `PROFESSOR` e `ADMIN` configuradas em `SegurancaConfig`.

## Configuração

A configuração principal está em `app/src/main/resources/application.yaml`. As credenciais podem ser informadas por variáveis ou pelo arquivo `src/app/.env`:

```properties
DATABASE_USERNAME=root
DATABASE_PASSWORD=sua_senha
JWT_SECRET=sua_chave_secreta
ADMIN_EMAIL=admin@ensalum.com
ADMIN_SENHA=sua_senha
```

## Execução

```bash
cd src/app
mvn spring-boot:run
```

A aplicação ficará disponível em `http://localhost:8081`.

## Banco de dados

O projeto usa o banco MySQL `ensalum` e JPA/Hibernate. A propriedade `spring.jpa.hibernate.ddl-auto=update` permite criar ou atualizar tabelas durante o desenvolvimento.
