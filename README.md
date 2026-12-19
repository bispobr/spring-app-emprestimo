# API REST — Análise de Modalidades de Empréstimo

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white) ![Spring Boot 3.4.3](https://img.shields.io/badge/Spring_Boot-3.4.3-6DB33F?logo=springboot&logoColor=white) ![Maven Wrapper](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-Supported-2496ED?logo=docker&logoColor=white) ![OpenAPI](https://img.shields.io/badge/API-OpenAPI%2FSwagger-85EA2D?logo=swagger&logoColor=black)

API REST desenvolvida com Java e Spring Boot para analisar as modalidades de empréstimo disponíveis para um cliente de acordo com sua idade, renda e localização.

A aplicação aplica regras de negócio para determinar quais modalidades podem ser oferecidas e retorna as respectivas taxas de juros.

## Funcionalidades

- Análise de elegibilidade para diferentes modalidades de empréstimo
- Empréstimo pessoal
- Empréstimo consignado
- Empréstimo com garantia
- Validação dos dados recebidos
- Tratamento global de exceções
- Documentação da API com Swagger/OpenAPI
- Monitoramento com Spring Boot Actuator
- Testes automatizados
- Execução em container Docker

## Regras de elegibilidade

As regras são aplicadas sem sobreposição entre as faixas:

| Condição | Modalidades |
|---|---|
| Renda maior que R$ 0 e menor ou igual a R$ 3.000 | Pessoal (4%) e com garantia (3%) |
| Renda maior que R$ 3.000 e menor que R$ 5.000, idade inferior a 30 anos e residência em SP | Pessoal (4%) e com garantia (3%) |
| Renda igual ou superior a R$ 5.000 | Consignado (2%) |
| Demais situações | Nenhuma modalidade |

A renda de R$ 3.000 pertence exclusivamente à primeira faixa. A renda de R$ 5.000 pertence exclusivamente à modalidade consignada.

## Validação dos dados

- Idade obrigatória e igual ou superior a 18 anos.
- Renda obrigatória e estritamente maior que zero.
- Nome e localização obrigatórios.
- CPF obrigatório e validado somente pelo formato: 11 dígitos (`00000000000`) ou formato pontuado (`000.000.000-00`). Não há verificação dos dígitos verificadores.

Requisições com dados inválidos retornam HTTP 400 e mensagens por campo, sem reproduzir os valores recebidos.

## Tecnologias

- Java 21
- Spring Boot 3.4.3
- Spring Web
- Spring Validation
- Spring Boot Actuator
- Springdoc OpenAPI
- H2 Database (dependência declarada; não foi identificado fluxo de persistência de clientes ou propostas)
- Lombok
- JUnit 5
- Mockito
- Maven Wrapper
- Docker

## Arquitetura e responsabilidades

A aplicação utiliza uma estrutura em camadas, com responsabilidades separadas:

| Componente | Responsabilidade |
|---|---|
| `EmprestimoController` | Recebe a requisição HTTP em `POST /customer-loans`, aciona a validação e encaminha os dados ao serviço. |
| `ClienteRequisicaoDTO` | Define o contrato de entrada e as restrições de validação dos campos. |
| `EmprestimoService` | Aplica as regras de elegibilidade e monta o resultado das modalidades disponíveis. |
| `CustomerMapper` | Converte o DTO de entrada para o objeto de domínio `Customer`. |
| `Customer` | Representa os dados do cliente utilizados na análise. |
| `DTO` | Representa cada modalidade retornada, com o tipo e a taxa de juros. |
| `ControleDeExcecao` | Padroniza respostas para dados inválidos, JSON malformado, recursos inexistentes e erros internos. |

O fluxo principal é: requisição HTTP → validação do DTO → conversão para o modelo de domínio → aplicação das regras no serviço → resposta JSON.

## Requisitos

- Java 21 ou superior.
- Docker, opcional, para execução em container.

O repositório inclui o Maven Wrapper (`mvnw` e `mvnw.cmd`), portanto não é necessário instalar o Maven globalmente.

## Executando o projeto

Clone o repositório:

    git clone https://github.com/bispobr/spring-app-emprestimo.git
    cd spring-app-emprestimo

Execute a aplicação com Maven Wrapper:

    ./mvnw spring-boot:run

No Windows, utilize:

    mvnw.cmd spring-boot:run

A API estará disponível em:

    http://localhost:8080

## Swagger / OpenAPI

Com a aplicação em execução, a documentação interativa pode ser acessada em:

    http://localhost:8080/swagger-ui/index.html

## Actuator

Somente o endpoint de saúde é exposto. O servidor de gerenciamento utiliza a porta 8081 e fica vinculado ao endereço de loopback (127.0.0.1), sem exposição pela interface de rede do container.

Para consultar a saúde em uma execução local, utilize:

    curl http://127.0.0.1:8081/actuator/health

Os detalhes e componentes internos de saúde não são retornados. Os endpoints de gerenciamento não expostos, como `env`, `metrics` e `beans`, respondem HTTP 404.

## API Endpoint

### Analisar modalidades de empréstimo

    POST /customer-loans
    Content-Type: application/json

Exemplo de requisição:

    {
      "age": 28,
      "income": 4000.00,
      "location": "SP",
      "name": "João da Silva",
      "cpf": "000.000.000-00"
    }

| Campo | Tipo | Descrição |
|---|---|---|
| age | Integer | Idade mínima de 18 anos. |
| income | Double | Renda mensal maior que zero. |
| location | String | Localização/residência do cliente. |
| name | String | Nome do cliente. |
| cpf | String | CPF com 11 dígitos, com ou sem pontuação. A validação não verifica dígitos verificadores. |

### Resposta de sucesso

Para a requisição de exemplo acima, a renda está entre R$ 3.000 e R$ 5.000, a idade é inferior a 30 anos e a localização é SP. A resposta é HTTP 200:

    {
      "loans": [
        {
          "type": "PERSONAL",
          "interesRate": 4
        },
        {
          "type": "GUARANTEED",
          "interesRate": 3
        }
      ],
      "customer": "João da Silva"
    }

O nome do campo de taxa de juros na resposta é `interesRate`, conforme o contrato atualmente implementado.

### Respostas de erro

- **HTTP 400 — dados inválidos:** retorna `error` e um objeto `fields` com mensagens associadas aos campos rejeitados.
- **HTTP 400 — JSON malformado:** retorna `{"error":"Requisição JSON inválida"}`.
- **HTTP 404 — recurso inexistente:** retorna `{"error":"Recurso não encontrado"}`.
- **HTTP 500 — erro interno:** retorna uma mensagem genérica e um `correlationId`. A mensagem interna da exceção não é enviada ao cliente.

Exemplo de resposta para dados inválidos:

    {
      "error": "Dados inválidos",
      "fields": {
        "age": "A idade mínima permitida é 18 anos",
        "income": "A renda deve ser maior que zero"
      }
    }

As mensagens efetivas dependem dos campos que não atenderem às restrições de validação.

## Fluxo da aplicação

    Cliente
       |
       v
    POST /customer-loans
       |
       v
    Validação dos dados
       |
       v
    Conversão para Customer
       |
       v
    Regras de elegibilidade
       |
       +-- Empréstimo pessoal
       +-- Empréstimo consignado
       +-- Empréstimo com garantia
       +-- Nenhuma modalidade
              |
              v
         Resposta da API

## Testes

Execute os testes automatizados com:

    ./mvnw test

No Windows, utilize:

    mvnw.cmd test

O projeto utiliza JUnit 5, Mockito e a infraestrutura de testes do Spring Boot.

## Docker

Gere o pacote da aplicação:

    ./mvnw clean package

Gere a imagem Docker:

    docker build -t emprestimo .

Execute o container:

    docker run --rm -p 8080:8080 emprestimo

A imagem utiliza runtime estável Java 21 e executa a aplicação com usuário não privilegiado. O endpoint Actuator permanece vinculado ao loopback do container e não é publicado pela configuração de portas acima.

## Roteiro rápido de demonstração

1. Inicie a aplicação com `./mvnw spring-boot:run`.
2. Abra o Swagger UI em `http://localhost:8080/swagger-ui/index.html`.
3. Execute `POST /customer-loans` com o exemplo de requisição desta documentação.
4. Confira as modalidades retornadas e suas taxas.
5. Altere idade, renda ou localização para explorar as diferentes faixas de elegibilidade.
6. Envie uma idade inferior a 18 anos ou renda igual a zero para observar a resposta HTTP 400.

## Status

API de análise de elegibilidade de empréstimos com validação de entrada, regras de negócio, tratamento de exceções, documentação OpenAPI, monitoramento restrito e testes automatizados.
