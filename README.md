# API Revenda de Veículos

API REST em Java 21 e Spring Boot para cadastro de compradores, estoque de veículos e fluxo completo de venda.

**Aluno:** Antonio Augusto Gomes dos Santos  
**RM:** 364965  
**GitHub:** [github.com/antonioagsantos05/vehicle-sales-api-fase-5](https://github.com/antonioagsantos05/vehicle-sales-api-fase-5)

## Tecnologias

- Java 21, Spring Boot 3, Spring Web e Bean Validation
- Spring Data JPA e PostgreSQL 16
- Flyway para migrations
- Springdoc OpenAPI/Swagger
- JUnit 5, MockMvc e Testcontainers
- Docker e Docker Compose

## Execução com Docker Compose

Com Docker e Docker Compose instalados, execute:

```bash
docker compose up --build
```

A API fica em `http://localhost:8080`. O Swagger fica em
`http://localhost:8080/swagger-ui.html` e o OpenAPI JSON em
`http://localhost:8080/v3/api-docs`.

Esse comando já cria e inicia o PostgreSQL, configura a conexão da API, aguarda o
banco ficar saudável e inicia a aplicação. Não é necessário instalar ou iniciar um
PostgreSQL separadamente.

Para encerrar os serviços:

```bash
docker compose down
```

## Execução sem Docker

Somente se quiser executar a aplicação diretamente pelo Maven, fora dos containers,
é necessário ter Java 21, Maven e PostgreSQL instalados. Nesse caso, inicie o banco,
defina `DATABASE_URL`, `DATABASE_USER` e `DATABASE_PASSWORD` e execute:

```bash
mvn spring-boot:run
```

Testes de integração (requerem Docker para o Testcontainers):

```bash
mvn verify
```

## Endpoints

| Método | Rota | Função |
|---|---|---|
| POST | `/buyers` | Cadastra comprador |
| GET | `/buyers/{id}` | Consulta comprador |
| POST | `/vehicles` | Cadastra veículo |
| PATCH | `/vehicles/{id}` | Edita veículo |
| GET | `/vehicles/available` | Disponíveis por preço crescente |
| GET | `/vehicles/sold` | Vendidos por preço crescente |
| POST | `/sales/reserve` | Reserva veículo |
| POST | `/sales/{id}/generate-payment` | Gera código de pagamento |
| POST | `/sales/{id}/confirm-payment` | Confirma pagamento |
| POST | `/sales/{id}/complete` | Confirma retirada e baixa o estoque |
| POST | `/sales/{id}/cancel` | Cancela e libera o veículo |
| GET | `/sales/{id}` | Consulta venda |

## Garantias do fluxo

- Reserva executada em transação com lock pessimista no veículo.
- Restrição única `sales.active_vehicle_id` como segunda proteção contra duas vendas ativas.
- Reserva e pagamento pendente expiram após 30 minutos por padrão.
- Um job verifica expirações a cada minuto; a listagem de disponíveis também força a verificação.
- Cancelamento e expiração liberam o veículo; retirada concluída marca o veículo como vendido.
- CPF é validado, normalizado no banco e mascarado nas respostas.

O prazo e a frequência podem ser configurados por `RESERVATION_DURATION` (ISO-8601,
por exemplo `PT30M`) e `RESERVATION_EXPIRATION_DELAY` (milissegundos).

Documentação dos entregáveis:

- [`docs/documentacao-consolidada.pdf`](docs/documentacao-consolidada.pdf): PDF consolidado para entrega;
- [`docs/arquitetura.md`](docs/arquitetura.md): desenho Mermaid e justificativa da arquitetura;
- [`docs/relatorio-seguranca.md`](docs/relatorio-seguranca.md): relatório de segurança de dados;
- [`docs/relatorio-saga.md`](docs/relatorio-saga.md): escolha, fluxo e justificativa da SAGA;
- [`docs/passo-a-passo-testes-swagger.md`](docs/passo-a-passo-testes-swagger.md): roteiro de testes manuais no Swagger.
