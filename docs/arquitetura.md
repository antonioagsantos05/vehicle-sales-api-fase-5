# Desenho e justificativa da arquitetura

Esta documentação apresenta a arquitetura proposta para a entrega do projeto. O
objetivo é priorizar serviços **serverless e gerenciados**, mantendo a solução simples,
segura e adequada ao escopo acadêmico: uma única API, organizada como um monólito
modular, sem a complexidade operacional de microsserviços.

> A API entregue neste repositório foi desenvolvida em **Java 21 com Spring Boot** e
> utiliza **PostgreSQL**. Localmente, a aplicação pode ser executada com Docker Compose.
> A arquitetura abaixo representa como essa mesma solução seria implantada na
> **Amazon Web Services (AWS)** em um ambiente de produção.

Na nuvem, a aplicação é empacotada como contêiner e executada no ECS Fargate. Os
demais componentes de entrada, banco de dados, identidade, segurança, monitoramento
e auditoria utilizam serviços gerenciados da AWS para reduzir manutenção manual,
aumentar a disponibilidade e permitir crescimento de acordo com a demanda.

```mermaid
flowchart TB
    U[Cliente / Frontend] -->|HTTPS| CF[Amazon CloudFront]
    CF --> WAF[AWS WAF]
    WAF --> APIGW[Amazon API Gateway]
    COGNITO[Amazon Cognito] -->|JWT| APIGW
    subgraph VPC[VPC]
        APIGW --> ALB[Application Load Balancer]
        ALB --> ECS[ECS Fargate<br/>API Spring Boot]
        ECS -->|JDBC / TLS| AURORA[(Aurora PostgreSQL<br/>Serverless v2)]
    end
    ECS --> SECRETS[AWS Secrets Manager]
    KMS[AWS KMS] -. criptografia .-> SECRETS
    KMS -. criptografia .-> AURORA
    ECS --> CW[Amazon CloudWatch]
    APIGW --> CW
    CT[AWS CloudTrail] --> S3[(Amazon S3<br/>Auditoria)]
```

## Serviços escolhidos e justificativas

| Serviço | Categoria | Uso e justificativa |
|---|---|---|
| API Gateway | Serverless/gerenciado | Entrada da API, TLS, quotas e throttling sem administrar servidores. |
| ECS Fargate | Serverless para contêineres | Executa Spring Boot sem gerenciar máquinas e preserva o pool JDBC. |
| Aurora PostgreSQL Serverless v2 | Banco gerenciado | Oferece transações, locks, backups e capacidade ajustável. |
| CloudFront | CDN gerenciada | Reduz latência e absorve tráfego na borda. |
| Cognito | Identidade gerenciada | Emite identidades sem armazenar senhas na aplicação. |
| Secrets Manager | Segurança gerenciada | Armazena e rotaciona credenciais. |
| KMS | Segurança gerenciada | Gerencia chaves de criptografia do banco, backups e segredos. |
| WAF | Segurança gerenciada | Bloqueia ataques comuns, bots e abuso. |
| CloudWatch | Observabilidade gerenciada | Centraliza logs, métricas e alarmes. |
| CloudTrail + S3 | Auditoria gerenciada | Mantém trilha de ações administrativas. |

Fargate foi preferido a Lambda porque a entrega é um contêiner Spring Boot com
conexões JDBC e execução contínua. A solução ainda prioriza serviços gerenciados e
serverless, sem manutenção de servidores.

## Fluxo SAGA dentro da arquitetura

A aplicação utiliza **SAGA orquestrada**. O `SaleService`, executado no ECS Fargate,
atua como coordenador central: conhece a sequência da venda, valida as transições e
executa as compensações. O PostgreSQL persiste o estado de cada etapa.

```mermaid
stateDiagram-v2
    direction TB

    [*] --> RESERVED: reservar veículo

    RESERVED --> PAYMENT_PENDING: gerar pagamento
    PAYMENT_PENDING --> PAID: confirmar pagamento
    PAID --> COMPLETED: retirar / baixar estoque

    RESERVED --> CANCELED: desistência
    PAYMENT_PENDING --> CANCELED: desistência
    PAID --> CANCELED: desistência antes da retirada

    RESERVED --> EXPIRED: prazo vencido
    PAYMENT_PENDING --> EXPIRED: pagamento não confirmado

    CANCELED --> [*]: liberar veículo
    EXPIRED --> [*]: liberar veículo
    COMPLETED --> [*]: veículo vendido
```

As transições de cancelamento e expiração são as ações compensatórias: elas removem
a venda ativa e devolvem o veículo ao estoque. A conclusão é o estado final bem-
sucedido e realiza a baixa definitiva do veículo.

## Documentos complementares

- [Relatório de segurança de dados](relatorio-seguranca.md)
- [Relatório de orquestração SAGA](relatorio-saga.md)
