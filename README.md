# API REST — Análise de Modalidades de Empréstimo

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
- CPF obrigatório e validado somente pelo formato: 11 dígitos (00000000000) ou formato pontuado (000.000.000-00). Não há verificação dos dígitos verificadores.

Requisições com dados inválidos retornam HTTP 400 e mensagens por campo, sem reproduzir os valores recebidos.

## Tecnologias

- Java 21
- Spring Boot 3.4.3
- Spring Web
- Spring Validation
- Spring Boot Actuator
- Springdoc OpenAPI
- H2 Database
- Lombok
- JUnit 5
- Mockito
- Maven
- Docker

## Requisitos

- Java 21+
- Maven
- Docker (opcional)

## Executando o projeto

Clone o repositório:

    git clone https://github.com/bispobr/spring-app-emprestimo.git
    cd spring-app-emprestimo

Execute a aplicação com Maven:

    ./mvnw spring-boot:run

No Windows, utilize mvnw.cmd spring-boot:run.

A API estará disponível em:

    http://localhost:8080

## Swagger / OpenAPI

Com a aplicação em execução, a documentação interativa pode ser acessada em:

    http://localhost:8080/swagger-ui/index.html

## Actuator

Somente o endpoint de saúde é exposto. O servidor de gerenciamento utiliza a porta 8081 e fica vinculado ao endereço de loopback (127.0.0.1), sem exposição pela interface de rede do container.

Para consultar a saúde em uma execução local, utilize:

    curl http://127.0.0.1:8081/actuator/health

Os detalhes e componentes internos de saúde não são retornados.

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

### Respostas de erro

- HTTP 400: dados inválidos ou JSON malformado.
- HTTP 500: mensagem genérica acompanhada de identificador de correlação. O identificador permite localizar o registro técnico correspondente nos logs; a mensagem interna da exceção não é enviada ao cliente.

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
    Regras de elegibilidade
       |
       +-- Empréstimo pessoal
       +-- Empréstimo consignado
       +-- Empréstimo com garantia
              |
              v
         Resposta da API

## Testes

Execute os testes automatizados com:

    ./mvnw test

No Windows, utilize mvnw.cmd test.

O projeto utiliza JUnit 5, Mockito e a infraestrutura de testes do Spring Boot.

## Docker

Gere o pacote da aplicação:

    ./mvnw clean package

Gere a imagem Docker:

    docker build -t emprestimo .

Execute o container:

    docker run --rm -p 8080:8080 emprestimo

A imagem utiliza runtime estável Java 21 e executa a aplicação com usuário não privilegiado.

## Status

API de análise de elegibilidade de empréstimos com validação de entrada, regras de negócio, tratamento de exceções, documentação OpenAPI, monitoramento restrito e testes automatizados.
