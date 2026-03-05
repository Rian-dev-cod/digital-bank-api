#  Digital Bank API

API REST de um **Banco Digital** desenvolvida com **Java + Spring Boot +
Oracle Database**, com autenticação **JWT**, controle de usuários,
contas bancárias e operações financeiras como **depósito, saque e
transferência**.

Este projeto foi desenvolvido com o objetivo de **aprofundar
conhecimentos em backend Java**, arquitetura de APIs REST e segurança
com Spring Security.

------------------------------------------------------------------------

#  Ideia do Projeto

A ideia do projeto surgiu da vontade de **simular o funcionamento básico
de um banco digital**, semelhante a sistemas utilizados por fintechs.

O sistema permite:

-   Cadastro de usuários
-   Criação automática de conta bancária
-   Autenticação com **JWT**
-   Depósitos
-   Saques
-   Transferências entre contas
-   Histórico de transações
-   Controle de permissões de usuários

Toda a API foi construída seguindo princípios de **arquitetura em
camadas**, separando responsabilidades entre **controller, service,
repository e model**.

------------------------------------------------------------------------

# Tecnologias Utilizadas

-   Java 21
-   Spring Boot
-   Spring Security
-   JWT (JSON Web Token)
-   Spring Data JPA
-   Oracle Database
-   Maven
-   Swagger / OpenAPI
-   Docker
-   Lombok

------------------------------------------------------------------------

#  Segurança

A autenticação da aplicação é feita utilizando **JWT (JSON Web Token)**.

Fluxo de autenticação:

1.  Usuário realiza login
2.  A API gera um **Access Token** e **Refresh Token**
3.  O Access Token é utilizado para acessar endpoints protegidos
4.  Caso expire, é possível gerar um novo token usando o Refresh Token

A segurança é implementada utilizando:

-   `JwtTokenFilter`
-   `JwtTokenProvider`
-   `SecurityConfig`

------------------------------------------------------------------------

#  Funcionalidades

##  Usuários

-   Cadastro de usuário
-   Atualização de dados
-   Autenticação com JWT
-   Controle de permissões

##  Conta Bancária

-   Conta criada automaticamente ao cadastrar usuário
-   Número da conta gerado automaticamente
-   Controle de saldo

##  Transações

O sistema permite:

-   **Depósito**
-   **Saque**
-   **Transferência entre contas**
-   **Consulta de histórico de transações**

------------------------------------------------------------------------

#  Dificuldades Durante o Desenvolvimento

Durante o desenvolvimento deste projeto enfrentei alguns desafios
importantes que contribuíram muito para meu aprendizado:

###  Implementação de autenticação JWT

Configurar corretamente geração de tokens, refresh token, filtros de
segurança e integração com Spring Security foi um dos maiores desafios.

###  Organização da arquitetura

Estruturar o projeto separando corretamente **Controller, Service,
Repository e Model** foi essencial para manter o código organizado e
escalável.

###  Controle de transações financeiras

Garantir que operações como **transferências entre contas** fossem
executadas corretamente exigiu atenção para evitar inconsistências de
saldo.

###  Integração com Oracle Database

Configurar corretamente o Oracle com Spring Boot e JPA também exigiu
ajustes na configuração de conexão e dependências.

Esses desafios foram muito importantes para evoluir minha compreensão
sobre **desenvolvimento backend profissional**.

------------------------------------------------------------------------

#  Estrutura do Projeto

    digital-bank-api
    │
    ├── config
    │   ├── SecurityConfig
    │   └── OpenApiConfig
    │
    ├── controller
    │   ├── AuthController
    │   └── TransactionController
    │
    ├── dto
    │   └── Objetos de transferência de dados
    │
    ├── exception
    │   └── Tratamento global de exceções
    │
    ├── model
    │   ├── User
    │   ├── Account
    │   ├── Transaction
    │   └── Permission
    │
    ├── repository
    │   └── Interfaces de acesso ao banco
    │
    ├── security
    │   └── Implementação JWT
    │
    ├── service
    │   ├── AuthService
    │   ├── TransactionService
    │   └── UserDetailsServiceImpl
    │
    └── utils

Essa estrutura ajuda a manter o código **organizado, escalável e fácil
de manter**.

------------------------------------------------------------------------

#  Documentação da API

A documentação da API é gerada automaticamente com **Swagger /
OpenAPI**.

Após iniciar a aplicação:

    http://localhost:8080/swagger-ui/index.html

------------------------------------------------------------------------

#  Executando com Docker

Para subir a aplicação com Docker:

    docker compose up --build

------------------------------------------------------------------------

#  Executando o Projeto

###  Clonar o repositório

    git clone https://github.com/Rian-dev-cod/digital-bank-api.git

###  Compilar o projeto

    mvn clean package

###  Executar

    mvn spring-boot:run

------------------------------------------------------------------------

#  Melhorias Futuras

-   Implementação de **PIX**
-   Sistema de **limite de saque**
-   Extrato bancário completo
-   Testes automatizados
-   Monitoramento com **Spring Actuator**
-   Logs estruturados

------------------------------------------------------------------------

#  Autor

**Rian Arruda Costa**

Desenvolvedor Java Backend em formação.

Este projeto faz parte do meu processo de aprendizado em **Java, Spring
Boot e desenvolvimento de APIs REST**, buscando evoluir na criação de
sistemas robustos e escaláveis.
